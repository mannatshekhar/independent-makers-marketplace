package edu.sst.independentmakersmarketplace.dto;

import edu.sst.independentmakersmarketplace.validation.TrimmedSize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record ProductReplaceRequest(
        @NotBlank @TrimmedSize(min = 2, max = 100) String name,
        @NotBlank @TrimmedSize(min = 5, max = 1000) String description,
        @NotNull @Size(max = 10) Set<@NotBlank @TrimmedSize(min = 1, max = 40) String> tags,
        @NotNull @Positive Long ownerId) {
}