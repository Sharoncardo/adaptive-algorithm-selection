package com.aas.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DatasetGenerateRequest {

    @NotBlank(message = "Dataset pattern is required")
    private String pattern; // RANDOM, SORTED, REVERSE_SORTED, DUPLICATE_HEAVY

    @Min(value = 5, message = "Dataset size must be at least 5")
    @Max(value = 10000, message = "Dataset size cannot exceed 10,000 for safe execution")
    private int size;

    private Double minValue;
    private Double maxValue;
}
