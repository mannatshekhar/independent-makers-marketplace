package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.DuplicateEmailException;
import edu.sst.independentmakersmarketplace.exception.ResourceNotFoundException;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;

@Service
public class SellerProfileService {

    private final SellerProfileRepository profileRepository;

    public SellerProfileService(SellerProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional
    public SellerProfileResponse create(SellerProfileCreateRequest request) {
        checkEmailAvailable(request.email(), null);
        SellerProfile profile = new SellerProfile();
        profile.setShopName(request.shopName().trim());
        profile.setEmail(request.email().trim());
        profile.setDescription(request.description());
        profile.setCategories(TagUtils.clean(request.categories()));
        return toResponse(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<SellerProfileResponse> findAll() {
        return profileRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public SellerProfileResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public SellerProfileResponse replace(Long id, SellerProfileReplaceRequest request) {
        SellerProfile profile = getOrThrow(id);
        checkEmailAvailable(request.email(), id);
        profile.setShopName(request.shopName().trim());
        profile.setEmail(request.email().trim());
        profile.setDescription(request.description());
        profile.setCategories(TagUtils.clean(request.categories()));
        return toResponse(profileRepository.save(profile));
    }

    /** PATCH: a field that is missing or null is left unchanged. */
    @Transactional
    public SellerProfileResponse patch(Long id, SellerProfilePatchRequest request) {
        SellerProfile profile = getOrThrow(id);
        if (request.shopName() != null) {
            profile.setShopName(request.shopName().trim());
        }
        if (request.email() != null) {
            checkEmailAvailable(request.email(), id);
            profile.setEmail(request.email().trim());
        }
        if (request.description() != null) {
            profile.setDescription(request.description());
        }
        if (request.categories() != null) {
            profile.setCategories(TagUtils.clean(request.categories()));
        }
        return toResponse(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<SellerProfileResponse> searchByTag(String tag) {
        return profileRepository.findDistinctByTag(TagUtils.requireTag(tag))
                .stream().map(this::toResponse).toList();
    }

    private SellerProfile getOrThrow(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seller profile " + id + " not found"));
    }

    private void checkEmailAvailable(String email, Long currentId) {
        profileRepository.findByEmailIgnoreCase(email.trim()).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) {
                throw new DuplicateEmailException(email);
            }
        });
    }

    private SellerProfileResponse toResponse(SellerProfile p) {
        return new SellerProfileResponse(p.getId(), p.getShopName(), p.getEmail(),
                p.getDescription(), new LinkedHashSet<>(p.getCategories()));
    }
}