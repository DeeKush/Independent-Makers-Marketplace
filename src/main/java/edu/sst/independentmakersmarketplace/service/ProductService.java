package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.*;

import java.util.List;

public interface ProductService {
    ProductResponse create(ProductCreateRequest request);

    List<ProductResponse> findAll();

    ProductResponse findById(Long id);

    ProductResponse replace(Long id, ProductReplaceRequest request);

    ProductResponse patch(Long id, ProductPatchRequest request);

    List<ProductResponse> searchByTag(String tag);

    List<ProductResponse> findByOwnerId(Long ownerId);
}
