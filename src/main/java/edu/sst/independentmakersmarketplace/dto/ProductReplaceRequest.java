package edu.sst.independentmakersmarketplace.dto;

import java.util.Set;

public record ProductReplaceRequest(
        String name,
        String description,
        Set<String> tags,
        Long ownerId
) {
}
