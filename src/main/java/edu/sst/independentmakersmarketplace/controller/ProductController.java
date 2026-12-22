package edu.sst.independentmakersmarketplace.controller;

import edu.sst.independentmakersmarketplace.dto.*;
import edu.sst.independentmakersmarketplace.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class ProductController {
    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@RequestBody ProductCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<ProductResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ProductResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public ProductResponse replace(@PathVariable Long id, @RequestBody ProductReplaceRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public ProductResponse patch(@PathVariable Long id, @RequestBody ProductPatchRequest request) {
        return service.patch(id, request);
    }

    @GetMapping("/search")
    public List<ProductResponse> searchByTag(@RequestParam String tag) {
        return service.searchByTag(tag);
    }

    @GetMapping("/by-owner/{ownerId}")
    public List<ProductResponse> findByOwnerId(@PathVariable Long ownerId) {
        return service.findByOwnerId(ownerId);
    }
}
