package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePageResponse;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.DuplicateSellerProfileEmailException;
import edu.sst.independentmakersmarketplace.exception.InvalidRequestException;
import edu.sst.independentmakersmarketplace.exception.SellerProfileNotFoundException;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;

@Service
public class SellerProfileService {

    private final SellerProfileRepository profileRepository;

    public SellerProfileService(SellerProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional
    public SellerProfileResponse create(SellerProfileCreateRequest request) {
        String email = request.email().trim();
        checkEmailAvailable(email, null);
        SellerProfile profile = new SellerProfile();
        profile.setShopName(request.shopName().trim());
        profile.setEmail(email);
        profile.setDescription(request.description().trim());
        profile.setCategories(TagUtils.clean(request.categories()));
        return toResponse(saveOrConflict(profile, email));
    }

    @Transactional(readOnly = true)
    public SellerProfilePageResponse findAll(int page, int size) {
        return toPage(profileRepository.findAll(PageRequests.byIdAscending(page, size)));
    }

    @Transactional(readOnly = true)
    public SellerProfileResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public SellerProfileResponse replace(Long id, SellerProfileReplaceRequest request) {
        SellerProfile profile = getOrThrow(id);
        String email = request.email().trim();
        checkEmailAvailable(email, id);
        profile.setShopName(request.shopName().trim());
        profile.setEmail(email);
        profile.setDescription(request.description().trim());
        profile.setCategories(TagUtils.clean(request.categories()));
        return toResponse(saveOrConflict(profile, email));
    }

    /** PATCH: omitted fields stay unchanged. Explicit null is rejected earlier, at JSON binding. */
    @Transactional
    public SellerProfileResponse patch(Long id, SellerProfilePatchRequest request) {
        SellerProfile profile = getOrThrow(id);
        String email = profile.getEmail();
        if (request.shopName() != null) {
            profile.setShopName(requireText(request.shopName(), "shopName"));
        }
        if (request.email() != null) {
            email = requireText(request.email(), "email");
            checkEmailAvailable(email, id);
            profile.setEmail(email);
        }
        if (request.description() != null) {
            profile.setDescription(requireText(request.description(), "description"));
        }
        if (request.categories() != null) {
            profile.setCategories(TagUtils.clean(request.categories()));
        }
        return toResponse(saveOrConflict(profile, email));
    }

    @Transactional(readOnly = true)
    public SellerProfilePageResponse searchByTag(String tag, int page, int size) {
        String cleanTag = TagUtils.requireTag(tag);
        return toPage(profileRepository.findDistinctByTag(cleanTag, PageRequests.byIdAscending(page, size)));
    }

    private SellerProfile getOrThrow(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new SellerProfileNotFoundException(id));
    }

    private void checkEmailAvailable(String email, Long currentId) {
        profileRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) {
                throw new DuplicateSellerProfileEmailException(email);
            }
        });
    }

    /** The unique constraint is the safety net; a violation becomes the 409 error. */
    private SellerProfile saveOrConflict(SellerProfile profile, String email) {
        try {
            return profileRepository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateSellerProfileEmailException(email);
        }
    }

    private static String requireText(String value, String field) {
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new InvalidRequestException(field + " must not be blank");
        }
        return trimmed;
    }

    private SellerProfilePageResponse toPage(Page<SellerProfile> page) {
        return new SellerProfilePageResponse(
                page.getContent().stream().map(this::toResponse).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages(), page.isFirst(), page.isLast());
    }

    private SellerProfileResponse toResponse(SellerProfile p) {
        return new SellerProfileResponse(p.getId(), p.getShopName(), p.getEmail(),
                p.getDescription(), new LinkedHashSet<>(p.getCategories()));
    }
}