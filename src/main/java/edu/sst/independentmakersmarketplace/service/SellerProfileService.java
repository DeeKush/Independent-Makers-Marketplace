package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.*;

import java.util.List;

public interface SellerProfileService {
    SellerProfileResponse create(SellerProfileCreateRequest request);

    List<SellerProfileResponse> findAll();

    SellerProfileResponse findById(Long id);

    SellerProfileResponse replace(Long id, SellerProfileReplaceRequest request);

    SellerProfileResponse patch(Long id, SellerProfilePatchRequest request);

    List<SellerProfileResponse> searchByTag(String tag);
}
