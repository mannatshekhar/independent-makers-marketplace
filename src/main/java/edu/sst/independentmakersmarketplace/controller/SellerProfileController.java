package edu.sst.independentmakersmarketplace.controller;

import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePageResponse;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.service.SellerProfileService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import edu.sst.independentmakersmarketplace.validation.TrimmedSize;

@RestController
@RequestMapping("/api/profiles")
public class SellerProfileController {

    private final SellerProfileService service;

    public SellerProfileController(SellerProfileService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SellerProfileResponse create(@Valid @RequestBody SellerProfileCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public SellerProfilePageResponse findAll(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return service.findAll(page, size);
    }

    @GetMapping("/{id}")
    public SellerProfileResponse findById(@PathVariable @Positive Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public SellerProfileResponse replace(@PathVariable @Positive Long id,
                                         @Valid @RequestBody SellerProfileReplaceRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public SellerProfileResponse patch(@PathVariable @Positive Long id,
                                       @Valid @RequestBody SellerProfilePatchRequest request) {
        return service.patch(id, request);
    }

    @GetMapping("/search")
    public SellerProfilePageResponse searchByTag(
            @RequestParam @NotBlank @TrimmedSize(min = 1, max = 40) String tag,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return service.searchByTag(tag, page, size);
    }
}