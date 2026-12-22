package edu.sst.independentmakersmarketplace.dto;

import java.util.Set;

public record ProductCreateRequest(
        String name,
        String description,
        Set<String> tags,
        Long ownerId
) {
}
