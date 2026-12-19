package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.Set;

public record ProductPatchRequest(
        @Pattern(regexp = ".*\\S.*", message = "must not be blank") String name,
        String description,
        Set<@NotBlank String> tags,
        Long ownerId) {
}