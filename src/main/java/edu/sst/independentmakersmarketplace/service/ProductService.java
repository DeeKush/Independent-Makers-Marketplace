package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.*;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

import static org.springframework.http.HttpStatus.*;

@Service
@Transactional(readOnly = true)
public class ProductService {
    private final ProductRepository products;
    private final SellerProfileRepository profiles;

    public ProductService(ProductRepository products, SellerProfileRepository profiles) {
        this.products = products;
        this.profiles = profiles;
    }

    @Transactional
    public ProductResponse create(ProductCreateRequest request) {
        Product product = new Product(
                Validation.text(request.name(), "name", 255),
                Validation.text(request.description(), "description", 2000),
                Validation.tags(request.tags()),
                owner(request.ownerId()));
        return response(products.save(product));
    }

    public List<ProductResponse> findAll() {
        return products.findAll().stream().map(this::response).toList();
    }

    public ProductResponse findById(Long id) {
        return response(load(id));
    }

    @Transactional
    public ProductResponse replace(Long id, ProductReplaceRequest request) {
        return update(load(id), request);
    }

    private ProductResponse update(Product product, ProductReplaceRequest request) {
        product.update(
                Validation.text(request.name(), "name", 255),
                Validation.text(request.description(), "description", 2000),
                Validation.tags(request.tags()),
                owner(request.ownerId()));
        return response(product);
    }

    @Transactional
    public ProductResponse patch(Long id, ProductPatchRequest request) {
        Product product = load(id);
        return update(product, new ProductReplaceRequest(
                request.name() == null ? product.getName() : request.name(),
                request.description() == null ? product.getDescription() : request.description(),
                request.tags() == null ? product.getTags() : request.tags(),
                request.ownerId() == null ? product.getOwner().getId() : request.ownerId()));
    }

    public List<ProductResponse> searchByTag(String tag) {
        String query = Validation.text(tag, "tag", 255);
        return products.findAll().stream()
                .filter(product -> product.getTags().stream().anyMatch(query::equalsIgnoreCase))
                .map(this::response)
                .toList();
    }

    public List<ProductResponse> findByOwnerId(Long ownerId) {
        SellerProfile seller = owner(ownerId);
        return products.findAll().stream()
                .filter(product -> product.getOwner().getId().equals(seller.getId()))
                .map(this::response)
                .toList();
    }

    private SellerProfile owner(Long ownerId) {
        return profiles.findById(Validation.id(ownerId))
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Seller not found"));
    }

    private Product load(Long id) {
        return products.findById(Validation.id(id))
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Product not found"));
    }

    private ProductResponse response(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(),
                Set.copyOf(product.getTags()), product.getOwner().getId());
    }
}
