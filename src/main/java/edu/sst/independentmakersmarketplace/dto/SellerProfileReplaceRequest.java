package edu.sst.independentmakersmarketplace.dto;

import java.util.Set;

public record SellerProfileReplaceRequest(
        String shopName,
        String email,
        String description,
        Set<String> tags
) {
}
