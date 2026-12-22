package edu.sst.independentmakersmarketplace.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.Set;

final class Validation {
    private Validation() {
    }

    static String text(String value, String field, int maxLength) {
        if (value == null || value.isBlank() || value.strip().length() > maxLength) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid " + field);
        }
        return value.strip();
    }

    static Set<String> tags(Set<String> values) {
        if (values == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tags are required");
        }
        Set<String> cleaned = new HashSet<>();
        for (String tag : values) {
            cleaned.add(text(tag, "tag", 255));
        }
        return cleaned;
    }

    static Long id(Long value) {
        if (value == null || value < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Expected a positive ID");
        }
        return value;
    }
}
