package com.aas;

import com.aas.dto.FullExperimentRequest;
import com.aas.dto.FullExperimentResponse;
import com.aas.dto.ExperimentHistoryItemDto;
import com.aas.service.experiment.ExperimentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class SupabaseIntegrationTest {

    @Autowired
    private ExperimentService experimentService;

    @Test
    void testSupabaseDatabaseEndToEnd() {
        // 1. Run an experiment and save to Supabase
        FullExperimentRequest request = FullExperimentRequest.builder()
                .rawData("45, 12, 89, 3, 27, 64, 10, 5, 78, 33")
                .datasetPattern("RANDOM")
                .saveToDatabase(true)
                .build();

        FullExperimentResponse response = experimentService.runExperiment(request);

        assertNotNull(response);
        assertTrue(response.isSavedToDatabase(), "Experiment should be persisted to Supabase");
        assertNotNull(response.getExperimentId(), "Persisted experiment should receive a Supabase ID");
        Long expId = response.getExperimentId();

        // 2. Fetch history and verify our experiment is present
        List<ExperimentHistoryItemDto> history = experimentService.getAllExperiments();
        assertNotNull(history);
        assertFalse(history.isEmpty());
        assertTrue(history.stream().anyMatch(e -> e.getId().equals(expId)), "Created experiment should be in history");

        // 3. Fetch experiment details and verify comparisons are present
        var detailOpt = experimentService.getExperimentDetail(expId);
        assertTrue(detailOpt.isPresent());
        var detail = detailOpt.get();
        assertEquals(expId, detail.getId());
        assertNotNull(detail.getComparisons());
        assertEquals(4, detail.getComparisons().size(), "All 4 algorithms should have comparison entries in Supabase");

        // 4. Test deleting the experiment
        boolean deleted = experimentService.deleteExperiment(expId);
        assertTrue(deleted, "Experiment should be deleted from Supabase");

        // 5. Verify deletion
        assertTrue(experimentService.getExperimentDetail(expId).isEmpty(), "Deleted experiment should no longer exist");
    }
}
