package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.Set;

public record SellerProfilePatchRequest(
        @Pattern(regexp = ".*\\S.*", message = "must not be blank") String shopName,
        @Pattern(regexp = ".*\\S.*", message = "must not be blank") @Email String email,
        String description,
        Set<@NotBlank String> categories) {
}