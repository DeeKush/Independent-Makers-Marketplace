package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.*;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import static org.springframework.http.HttpStatus.*;

@Service
@Transactional(readOnly = true)
public class SellerProfileService {
    private final SellerProfileRepository profiles;

    public SellerProfileService(SellerProfileRepository profiles) {
        this.profiles = profiles;
    }

    @Transactional
    public SellerProfileResponse create(SellerProfileCreateRequest request) {
        SellerProfile profile = new SellerProfile(
                Validation.text(request.shopName(), "shop name", 255),
                availableEmail(request.email(), null),
                Validation.text(request.description(), "description", 2000),
                Validation.tags(request.tags()));
        return response(profiles.save(profile));
    }

    public List<SellerProfileResponse> findAll() {
        return profiles.findAll().stream().map(this::response).toList();
    }

    public SellerProfileResponse findById(Long id) {
        return response(load(id));
    }

    @Transactional
    public SellerProfileResponse replace(Long id, SellerProfileReplaceRequest request) {
        return update(load(id), request);
    }

    private SellerProfileResponse update(SellerProfile profile, SellerProfileReplaceRequest request) {
        profile.update(
                Validation.text(request.shopName(), "shop name", 255),
                availableEmail(request.email(), profile.getId()),
                Validation.text(request.description(), "description", 2000),
                Validation.tags(request.tags()));
        return response(profile);
    }

    @Transactional
    public SellerProfileResponse patch(Long id, SellerProfilePatchRequest request) {
        SellerProfile profile = load(id);
        return update(profile, new SellerProfileReplaceRequest(
                request.shopName() == null ? profile.getShopName() : request.shopName(),
                request.email() == null ? profile.getEmail() : request.email(),
                request.description() == null ? profile.getDescription() : request.description(),
                request.tags() == null ? profile.getTags() : request.tags()));
    }

    public List<SellerProfileResponse> searchByTag(String tag) {
        String query = Validation.text(tag, "tag", 255);
        return profiles.findAll().stream()
                .filter(profile -> profile.getTags().stream().anyMatch(query::equalsIgnoreCase))
                .map(this::response)
                .toList();
    }

    private String availableEmail(String value, Long currentId) {
        String email = Validation.text(value, "email", 255).toLowerCase(Locale.ROOT);
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new ResponseStatusException(BAD_REQUEST, "Invalid email");
        }
        boolean taken = profiles.findAll().stream()
                .anyMatch(p -> p.getEmail().equalsIgnoreCase(email) && !p.getId().equals(currentId));
        if (taken) {
            throw new ResponseStatusException(CONFLICT, "Email already in use");
        }
        return email;
    }

    private SellerProfile load(Long id) {
        return profiles.findById(Validation.id(id))
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Seller not found"));
    }

    private SellerProfileResponse response(SellerProfile profile) {
        return new SellerProfileResponse(profile.getId(), profile.getShopName(), profile.getEmail(),
                profile.getDescription(), Set.copyOf(profile.getTags()));
    }
}
