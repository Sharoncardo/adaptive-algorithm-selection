package com.aas.service.experiment;

import com.aas.dto.*;
import com.aas.model.entity.AlgorithmComparison;
import com.aas.model.entity.Experiment;
import com.aas.repository.AlgorithmComparisonRepository;
import com.aas.repository.ExperimentRepository;
import com.aas.service.analyzer.MetaFeatureAnalyzer;
import com.aas.service.dataset.DatasetParser;
import com.aas.service.selector.AlgorithmSelectionEngine;
import com.aas.service.sorting.SortingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExperimentService {

    private final ExperimentRepository experimentRepository;
    private final AlgorithmComparisonRepository comparisonRepository;
    private final MetaFeatureAnalyzer metaFeatureAnalyzer;
    private final AlgorithmSelectionEngine selectionEngine;
    private final SortingService sortingService;
    private final DatasetParser datasetParser;

    /**
     * Executes the complete AAS pipeline:
     * 1. Parse/validate input
     * 2. Analyze meta-features
     * 3. Select algorithm using rule-based engine
     * 4. Run all 4 algorithms on independent copies with repeated median measurement
     * 5. Verify correctness
     * 6. Save experiment and comparisons to Supabase PostgreSQL
     */
    @Transactional
    public FullExperimentResponse runExperiment(FullExperimentRequest request) {
        double[] data;
        if (request.getNumbers() != null && !request.getNumbers().isEmpty()) {
            data = datasetParser.toArray(request.getNumbers());
        } else {
            data = datasetParser.parse(request.getRawData());
        }

        if (data.length == 0) {
            throw new IllegalArgumentException("Dataset cannot be empty.");
        }

        // 1. Meta-feature analysis
        MetaFeaturesDto metaFeatures = metaFeatureAnalyzer.analyze(data);

        // 2. Automated Algorithm Selection
        AlgorithmSelectionDto selection = selectionEngine.selectAlgorithm(metaFeatures);

        // 3. Run all four algorithms on independent copies with median repeated execution
        List<SortResultDto> comparisons = sortingService.compareAll(data, selection.getSelectedAlgorithm());

        // Locate the selected algorithm result
        SortResultDto selectedResult = comparisons.stream()
                .filter(r -> r.getAlgorithmName().equalsIgnoreCase(selection.getSelectedAlgorithm()))
                .findFirst()
                .orElse(comparisons.get(0));

        boolean saved = false;
        Long experimentId = null;
        OffsetDateTime createdAt = OffsetDateTime.now();

        if (request.isSaveToDatabase()) {
            try {
                String pattern = request.getDatasetPattern();
                if (pattern == null || pattern.isBlank()) {
                    pattern = determinePatternName(metaFeatures);
                }

                // Build Experiment entity
                Experiment experiment = Experiment.builder()
                        .originalDataset(datasetParser.format(data))
                        .datasetPattern(pattern)
                        .datasetSize(metaFeatures.getSize())
                        .sortednessPercentage(metaFeatures.getSortednessPercentage())
                        .duplicateFrequency(metaFeatures.getDuplicateFrequency())
                        .minimumValue(metaFeatures.getMinimumValue())
                        .maximumValue(metaFeatures.getMaximumValue())
                        .selectedAlgorithm(selection.getSelectedAlgorithm())
                        .selectionReason(selection.getSelectionReason())
                        .sortedOutput(datasetParser.format(datasetParser.toArray(selectedResult.getSortedData())))
                        .executionTime(selectedResult.getExecutionTimeNs())
                        .operationCount(selectedResult.getTotalOperations())
                        .correctnessStatus(selectedResult.isCorrect())
                        .createdAt(createdAt)
                        .build();

                // Build Comparison entities
                for (SortResultDto compDto : comparisons) {
                    AlgorithmComparison comparisonEntity = AlgorithmComparison.builder()
                            .algorithmName(compDto.getAlgorithmName())
                            .executionTime(compDto.getExecutionTimeNs())
                            .operationCount(compDto.getTotalOperations())
                            .correctnessStatus(compDto.isCorrect())
                            .build();
                    experiment.addComparison(comparisonEntity);
                }

                // Save to Supabase PostgreSQL
                Experiment savedExperiment = experimentRepository.save(experiment);
                experimentId = savedExperiment.getId();
                saved = true;
                log.info("Successfully persisted Experiment #{} to Supabase", experimentId);
            } catch (Exception e) {
                log.error("Failed to persist experiment to Supabase database: {}", e.getMessage(), e);
            }
        }

        return FullExperimentResponse.builder()
                .experimentId(experimentId)
                .datasetPattern(request.getDatasetPattern())
                .datasetSize(metaFeatures.getSize())
                .originalDataset(datasetParser.toList(data))
                .metaFeatures(metaFeatures)
                .selection(selection)
                .selectedSortResult(selectedResult)
                .comparisons(comparisons)
                .savedToDatabase(saved)
                .createdAt(createdAt)
                .build();
    }

    /**
     * Retrieves all past experiments from Supabase.
     */
    @Transactional(readOnly = true)
    public List<ExperimentHistoryItemDto> getAllExperiments() {
        List<Experiment> list = experimentRepository.findAllByOrderByCreatedAtDesc();
        return list.stream().map(e -> ExperimentHistoryItemDto.builder()
                .id(e.getId())
                .datasetPattern(e.getDatasetPattern())
                .datasetSize(e.getDatasetSize())
                .sortednessPercentage(e.getSortednessPercentage())
                .duplicateFrequency(e.getDuplicateFrequency())
                .selectedAlgorithm(e.getSelectedAlgorithm())
                .executionTimeNs(e.getExecutionTime())
                .executionTimeMs(e.getExecutionTime() != null ? e.getExecutionTime() / 1_000_000.0 : 0.0)
                .operationCount(e.getOperationCount())
                .correctnessStatus(e.getCorrectnessStatus())
                .createdAt(e.getCreatedAt())
                .build()
        ).collect(Collectors.toList());
    }

    /**
     * Retrieves individual experiment details with child comparisons from Supabase.
     */
    @Transactional(readOnly = true)
    public Optional<ExperimentDetailDto> getExperimentDetail(Long id) {
        return experimentRepository.findByIdWithComparisons(id).map(e -> {
            // Find minimum execution time among stored comparisons
            long minNs = Long.MAX_VALUE;
            for (AlgorithmComparison c : e.getComparisons()) {
                if (c.getExecutionTime() != null && c.getExecutionTime() < minNs) {
                    minNs = c.getExecutionTime();
                }
            }

            final long finalMinNs = minNs;
            List<SortResultDto> comparisons = e.getComparisons().stream().map(c -> SortResultDto.builder()
                    .algorithmName(c.getAlgorithmName())
                    .executionTimeNs(c.getExecutionTime() != null ? c.getExecutionTime() : 0)
                    .executionTimeMs(c.getExecutionTime() != null ? Math.round((c.getExecutionTime() / 1_000_000.0) * 10000.0) / 10000.0 : 0.0)
                    .totalOperations(c.getOperationCount() != null ? c.getOperationCount() : 0)
                    .isCorrect(Boolean.TRUE.equals(c.getCorrectnessStatus()))
                    .isSorted(Boolean.TRUE.equals(c.getCorrectnessStatus()))
                    .elementsPreserved(Boolean.TRUE.equals(c.getCorrectnessStatus()))
                    .isSelected(c.getAlgorithmName().equalsIgnoreCase(e.getSelectedAlgorithm()))
                    .isFastest(c.getExecutionTime() != null && c.getExecutionTime() == finalMinNs)
                    .build()
            ).collect(Collectors.toList());

            return ExperimentDetailDto.builder()
                    .id(e.getId())
                    .originalDataset(e.getOriginalDataset())
                    .datasetPattern(e.getDatasetPattern())
                    .datasetSize(e.getDatasetSize())
                    .sortednessPercentage(e.getSortednessPercentage())
                    .duplicateFrequency(e.getDuplicateFrequency())
                    .minimumValue(e.getMinimumValue())
                    .maximumValue(e.getMaximumValue())
                    .selectedAlgorithm(e.getSelectedAlgorithm())
                    .selectionReason(e.getSelectionReason())
                    .sortedOutput(e.getSortedOutput())
                    .executionTimeNs(e.getExecutionTime())
                    .executionTimeMs(e.getExecutionTime() != null ? Math.round((e.getExecutionTime() / 1_000_000.0) * 10000.0) / 10000.0 : 0.0)
                    .operationCount(e.getOperationCount())
                    .correctnessStatus(e.getCorrectnessStatus())
                    .createdAt(e.getCreatedAt())
                    .comparisons(comparisons)
                    .build();
        });
    }

    /**
     * Deletes an experiment and its associated comparison records.
     */
    @Transactional
    public boolean deleteExperiment(Long id) {
        if (!experimentRepository.existsById(id)) {
            return false;
        }
        experimentRepository.deleteById(id);
        log.info("Deleted Experiment #{} and associated comparison records from Supabase", id);
        return true;
    }

    /**
     * Generates a CSV formatted string of all experiment history from Supabase.
     */
    @Transactional(readOnly = true)
    public String exportAllToCsv() {
        List<Experiment> list = experimentRepository.findAllByOrderByCreatedAtDesc();
        StringBuilder sb = new StringBuilder();
        sb.append("Experiment ID,Timestamp,Pattern,Size,Sortedness (%),Duplicate Freq (%),Min Value,Max Value,Selected Algorithm,Execution Time (ms),Total Operations,Correctness\n");
        for (Experiment e : list) {
            double timeMs = e.getExecutionTime() != null ? e.getExecutionTime() / 1_000_000.0 : 0.0;
            sb.append(e.getId()).append(",");
            sb.append("\"").append(e.getCreatedAt()).append("\",");
            sb.append("\"").append(e.getDatasetPattern() != null ? e.getDatasetPattern() : "").append("\",");
            sb.append(e.getDatasetSize()).append(",");
            sb.append(e.getSortednessPercentage() != null ? e.getSortednessPercentage() : 0.0).append(",");
            sb.append(e.getDuplicateFrequency() != null ? e.getDuplicateFrequency() : 0.0).append(",");
            sb.append(e.getMinimumValue() != null ? e.getMinimumValue() : 0.0).append(",");
            sb.append(e.getMaximumValue() != null ? e.getMaximumValue() : 0.0).append(",");
            sb.append("\"").append(e.getSelectedAlgorithm() != null ? e.getSelectedAlgorithm() : "").append("\",");
            sb.append(String.format(java.util.Locale.US, "%.4f", timeMs)).append(",");
            sb.append(e.getOperationCount() != null ? e.getOperationCount() : 0).append(",");
            sb.append(Boolean.TRUE.equals(e.getCorrectnessStatus()) ? "Passed" : "Failed").append("\n");
        }
        return sb.toString();
    }

    private String determinePatternName(MetaFeaturesDto features) {
        if (features.getSortednessPercentage() >= 99.0) return "Sorted";
        if (features.getSortednessPercentage() <= 5.0) return "Reverse Sorted";
        if (features.getDuplicateFrequency() >= 50.0) return "Duplicate Heavy";
        return "Random / Mixed";
    }
}
