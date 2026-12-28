package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.ProductCreateRequest;
import edu.sst.independentmakersmarketplace.dto.ProductPageResponse;
import edu.sst.independentmakersmarketplace.dto.ProductPatchRequest;
import edu.sst.independentmakersmarketplace.dto.ProductReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.InvalidRequestException;
import edu.sst.independentmakersmarketplace.exception.ProductNotFoundException;
import edu.sst.independentmakersmarketplace.exception.SellerProfileNotFoundException;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final SellerProfileRepository profileRepository;

    public ProductService(ProductRepository productRepository,
                          SellerProfileRepository profileRepository) {
        this.productRepository = productRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public ProductResponse create(ProductCreateRequest request) {
        SellerProfile owner = getOwnerOrThrow(request.ownerId());
        Product product = new Product();
        product.setName(request.name().trim());
        product.setDescription(request.description().trim());
        product.setTags(TagUtils.clean(request.tags()));
        product.setOwner(owner);
        return toResponse(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public ProductPageResponse findAll(int page, int size) {
        return toPage(productRepository.findAll(PageRequests.byIdAscending(page, size)));
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public ProductResponse replace(Long id, ProductReplaceRequest request) {
        Product product = getOrThrow(id);
        SellerProfile owner = getOwnerOrThrow(request.ownerId());
        product.setName(request.name().trim());
        product.setDescription(request.description().trim());
        product.setTags(TagUtils.clean(request.tags()));
        product.setOwner(owner);
        return toResponse(productRepository.save(product));
    }

    /** PATCH: omitted fields stay unchanged. Explicit null is rejected earlier, at JSON binding. */
    @Transactional
    public ProductResponse patch(Long id, ProductPatchRequest request) {
        Product product = getOrThrow(id);
        if (request.name() != null) {
            product.setName(requireText(request.name(), "name"));
        }
        if (request.description() != null) {
            product.setDescription(requireText(request.description(), "description"));
        }
        if (request.tags() != null) {
            product.setTags(TagUtils.clean(request.tags()));
        }
        if (request.ownerId() != null) {
            product.setOwner(getOwnerOrThrow(request.ownerId()));
        }
        return toResponse(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public ProductPageResponse searchByTag(String tag, int page, int size) {
        String cleanTag = TagUtils.requireTag(tag);
        return toPage(productRepository.findDistinctByTag(cleanTag, PageRequests.byIdAscending(page, size)));
    }

    @Transactional(readOnly = true)
    public ProductPageResponse findByOwnerId(Long ownerId, int page, int size) {
        if (!profileRepository.existsById(ownerId)) {
            throw new SellerProfileNotFoundException(ownerId);
        }
        return toPage(productRepository.findByOwner_Id(ownerId, PageRequests.byIdAscending(page, size)));
    }

    private Product getOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private SellerProfile getOwnerOrThrow(Long ownerId) {
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new SellerProfileNotFoundException(ownerId));
    }

    private static String requireText(String value, String field) {
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new InvalidRequestException(field + " must not be blank");
        }
        return trimmed;
    }

    private ProductPageResponse toPage(Page<Product> page) {
        return new ProductPageResponse(
                page.getContent().stream().map(this::toResponse).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages(), page.isFirst(), page.isLast());
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getDescription(),
                new LinkedHashSet<>(p.getTags()), p.getOwner().getId());
    }
}