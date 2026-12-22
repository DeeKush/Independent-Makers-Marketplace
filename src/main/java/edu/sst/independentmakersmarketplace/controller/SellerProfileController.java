package edu.sst.independentmakersmarketplace.controller;

import edu.sst.independentmakersmarketplace.dto.*;
import edu.sst.independentmakersmarketplace.service.SellerProfileService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
public class SellerProfileController {
    private final ObjectProvider<SellerProfileService> services;

    public SellerProfileController(ObjectProvider<SellerProfileService> services) {
        this.services = services;
    }

    private SellerProfileService service() {
        SellerProfileService service = services.getIfAvailable();
        if (service == null) {
            throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED);
        }
        return service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SellerProfileResponse create(@RequestBody SellerProfileCreateRequest request) {
        return service().create(request);
    }

    @GetMapping
    public List<SellerProfileResponse> findAll() {
        return service().findAll();
    }

    @GetMapping("/{id}")
    public SellerProfileResponse findById(@PathVariable Long id) {
        return service().findById(id);
    }

    @PutMapping("/{id}")
    public SellerProfileResponse replace(@PathVariable Long id, @RequestBody SellerProfileReplaceRequest request) {
        return service().replace(id, request);
    }

    @PatchMapping("/{id}")
    public SellerProfileResponse patch(@PathVariable Long id, @RequestBody SellerProfilePatchRequest request) {
        return service().patch(id, request);
    }

    @GetMapping("/search")
    public List<SellerProfileResponse> searchByTag(@RequestParam String tag) {
        return service().searchByTag(tag);
    }
}
