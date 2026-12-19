package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record ProductReplaceRequest(
        @NotBlank String name,
        String description,
        @NotNull Set<@NotBlank String> tags,
        @NotNull Long ownerId) {
}