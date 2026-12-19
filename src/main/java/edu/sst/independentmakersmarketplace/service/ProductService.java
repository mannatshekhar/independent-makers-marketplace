package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.ProductCreateRequest;
import edu.sst.independentmakersmarketplace.dto.ProductPatchRequest;
import edu.sst.independentmakersmarketplace.dto.ProductReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.ResourceNotFoundException;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;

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
        Product product = new Product();
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setTags(TagUtils.clean(request.tags()));
        product.setOwner(getOwnerOrThrow(request.ownerId()));
        return toResponse(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public ProductResponse replace(Long id, ProductReplaceRequest request) {
        Product product = getOrThrow(id);
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setTags(TagUtils.clean(request.tags()));
        product.setOwner(getOwnerOrThrow(request.ownerId()));
        return toResponse(productRepository.save(product));
    }

    /** PATCH: a field that is missing or null is left unchanged. */
    @Transactional
    public ProductResponse patch(Long id, ProductPatchRequest request) {
        Product product = getOrThrow(id);
        if (request.name() != null) {
            product.setName(request.name().trim());
        }
        if (request.description() != null) {
            product.setDescription(request.description());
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
    public List<ProductResponse> searchByTag(String tag) {
        return productRepository.findDistinctByTag(TagUtils.requireTag(tag))
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findByOwnerId(Long ownerId) {
        if (!profileRepository.existsById(ownerId)) {
            throw new ResourceNotFoundException("Seller profile " + ownerId + " not found");
        }
        return productRepository.findByOwner_Id(ownerId)
                .stream().map(this::toResponse).toList();
    }

    private Product getOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product " + id + " not found"));
    }

    private SellerProfile getOwnerOrThrow(Long ownerId) {
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller profile " + ownerId + " not found"));
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getDescription(),
                new LinkedHashSet<>(p.getTags()), p.getOwner().getId());
    }
}