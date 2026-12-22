package edu.sst.independentmakersmarketplace.dto;

import java.util.Set;

public record SellerProfileCreateRequest(
        String shopName,
        String email,
        String description,
        Set<String> tags
) {
}
