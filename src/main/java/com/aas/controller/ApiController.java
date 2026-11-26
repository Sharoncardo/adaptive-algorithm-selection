package com.aas.controller;

import com.aas.dto.*;
import com.aas.repository.ExperimentRepository;
import com.aas.service.analyzer.MetaFeatureAnalyzer;
import com.aas.service.dataset.DatasetGenerator;
import com.aas.service.dataset.DatasetParser;
import com.aas.service.experiment.ExperimentService;
import com.aas.service.selector.AlgorithmSelectionEngine;
import com.aas.service.sorting.SortingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class ApiController {

    private final DatasetGenerator datasetGenerator;
    private final DatasetParser datasetParser;
    private final MetaFeatureAnalyzer metaFeatureAnalyzer;
    private final AlgorithmSelectionEngine selectionEngine;
    private final SortingService sortingService;
    private final ExperimentService experimentService;
    private final ExperimentRepository experimentRepository;

    /**
     * Endpoint 1: Generate dataset based on pattern and size.
     */
    @PostMapping("/dataset/generate")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generateDataset(@Valid @RequestBody DatasetGenerateRequest request) {
        double[] generated = datasetGenerator.generate(
                request.getPattern(),
                request.getSize(),
                request.getMinValue(),
                request.getMaxValue()
        );

        String formatted = datasetParser.format(generated);
        List<Double> list = datasetParser.toList(generated);

        Map<String, Object> responseData = new LinkedHashMap<>();
        responseData.put("pattern", request.getPattern());
        responseData.put("size", generated.length);
        responseData.put("formatted", formatted);
        responseData.put("numbers", list);

        return ResponseEntity.ok(ApiResponse.success(responseData, "Dataset generated successfully"));
    }

    /**
     * Endpoint 2: Analyze dataset characteristics and compute meta-features.
     */
    @PostMapping("/dataset/analyze")
    public ResponseEntity<ApiResponse<MetaFeaturesDto>> analyzeDataset(@RequestBody DatasetAnalysisRequest request) {
        double[] data;
        if (request.getNumbers() != null && !request.getNumbers().isEmpty()) {
            data = datasetParser.toArray(request.getNumbers());
        } else {
            data = datasetParser.parse(request.getRawData());
        }

        MetaFeaturesDto features = metaFeatureAnalyzer.analyze(data);
        return ResponseEntity.ok(ApiResponse.success(features, "Meta-features calculated successfully"));
    }

    /**
     * Endpoint 3: Automatically select an algorithm using transparent rule-based logic.
     */
    @PostMapping("/algorithm/select")
    public ResponseEntity<ApiResponse<AlgorithmSelectionDto>> selectAlgorithm(@RequestBody DatasetAnalysisRequest request) {
        double[] data;
        if (request.getNumbers() != null && !request.getNumbers().isEmpty()) {
            data = datasetParser.toArray(request.getNumbers());
        } else {
            data = datasetParser.parse(request.getRawData());
        }

        MetaFeaturesDto features = metaFeatureAnalyzer.analyze(data);
        AlgorithmSelectionDto selection = selectionEngine.selectAlgorithm(features);
        return ResponseEntity.ok(ApiResponse.success(selection, "Algorithm selected automatically based on rules"));
    }

    /**
     * Endpoint 4: Execute a single sorting algorithm on the dataset.
     */
    @PostMapping("/sorting/execute")
    public ResponseEntity<ApiResponse<SortResultDto>> executeSort(
            @RequestBody DatasetAnalysisRequest request,
            @RequestParam(required = false) String algorithm) {
        double[] data;
        if (request.getNumbers() != null && !request.getNumbers().isEmpty()) {
            data = datasetParser.toArray(request.getNumbers());
        } else {
            data = datasetParser.parse(request.getRawData());
        }

        if (algorithm == null || algorithm.isBlank()) {
            MetaFeaturesDto features = metaFeatureAnalyzer.analyze(data);
            algorithm = selectionEngine.selectAlgorithm(features).getSelectedAlgorithm();
        }

        SortResultDto result = sortingService.executeSingle(data, algorithm);
        return ResponseEntity.ok(ApiResponse.success(result, "Sorting completed successfully"));
    }

    /**
     * Endpoint 5: Run all 4 algorithms on independent copies with repeated median execution.
     */
    @PostMapping("/sorting/compare")
    public ResponseEntity<ApiResponse<List<SortResultDto>>> compareAlgorithms(
            @RequestBody DatasetAnalysisRequest request,
            @RequestParam(required = false) String selectedAlgorithm) {
        double[] data;
        if (request.getNumbers() != null && !request.getNumbers().isEmpty()) {
            data = datasetParser.toArray(request.getNumbers());
        } else {
            data = datasetParser.parse(request.getRawData());
        }

        if (selectedAlgorithm == null || selectedAlgorithm.isBlank()) {
            MetaFeaturesDto features = metaFeatureAnalyzer.analyze(data);
            selectedAlgorithm = selectionEngine.selectAlgorithm(features).getSelectedAlgorithm();
        }

        List<SortResultDto> comparisons = sortingService.compareAll(data, selectedAlgorithm);
        return ResponseEntity.ok(ApiResponse.success(comparisons, "Algorithm comparison executed on independent copies"));
    }

    /**
     * Endpoint 6: Run full AAS experiment pipeline (analyze, select, compare, verify, and persist to Supabase).
     */
    @PostMapping("/experiments/run")
    public ResponseEntity<ApiResponse<FullExperimentResponse>> runFullExperiment(@RequestBody FullExperimentRequest request) {
        FullExperimentResponse response = experimentService.runExperiment(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Experiment executed and processed successfully"));
    }

    /**
     * Endpoint 7: Retrieve all experiments from Supabase.
     */
    @GetMapping("/experiments")
    public ResponseEntity<ApiResponse<List<ExperimentHistoryItemDto>>> getExperiments() {
        List<ExperimentHistoryItemDto> history = experimentService.getAllExperiments();
        return ResponseEntity.ok(ApiResponse.success(history, "History retrieved from Supabase"));
    }

    /**
     * Endpoint 8: Retrieve single experiment details from Supabase.
     */
    @GetMapping("/experiments/{id}")
    public ResponseEntity<ApiResponse<ExperimentDetailDto>> getExperimentDetail(@PathVariable Long id) {
        return experimentService.getExperimentDetail(id)
                .map(exp -> ResponseEntity.ok(ApiResponse.success(exp, "Experiment details retrieved")))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Endpoint 9: Delete experiment and associated comparisons from Supabase.
     */
    @DeleteMapping("/experiments/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteExperiment(@PathVariable Long id) {
        boolean deleted = experimentService.deleteExperiment(id);
        if (deleted) {
            return ResponseEntity.ok(ApiResponse.success(null, "Experiment deleted successfully from Supabase"));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Endpoint 10: Export all Supabase experiment history as a downloadable CSV.
     */
    @GetMapping(value = "/experiments/export/csv", produces = "text/csv")
    public ResponseEntity<String> exportHistoryCsv() {
        String csvData = experimentService.exportAllToCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"aas_experiments_history.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvData);
    }

    /**
     * Endpoint 11: Check Supabase database connectivity status.
     */
    @GetMapping("/db/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDatabaseStatus() {
        Map<String, Object> status = new LinkedHashMap<>();
        try {
            long count = experimentRepository.count();
            status.put("connected", true);
            status.put("databaseType", "Supabase PostgreSQL");
            status.put("experimentsCount", count);
            status.put("status", "ACTIVE_AND_PERSISTENT");
            return ResponseEntity.ok(ApiResponse.success(status, "Supabase PostgreSQL connected successfully"));
        } catch (Exception e) {
            status.put("connected", false);
            status.put("databaseType", "Supabase PostgreSQL");
            status.put("error", e.getMessage());
            status.put("status", "DISCONNECTED");
            return ResponseEntity.status(500).body(ApiResponse.error("Failed to connect to Supabase: " + e.getMessage()));
        }
    }
}
