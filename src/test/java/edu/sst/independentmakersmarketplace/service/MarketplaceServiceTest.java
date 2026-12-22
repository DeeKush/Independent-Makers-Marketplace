package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.http.HttpStatus.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:marketplace")
@Transactional
class MarketplaceServiceTest {
    @Autowired
    SellerProfileService profiles;

    @Autowired
    ProductService products;

    @Autowired
    EntityManager db;

    private SellerProfileResponse studio() {
        return profiles.create(new SellerProfileCreateRequest(
                "Clay Studio", "clay@example.test", "Kitchenware", Set.of("ceramics")));
    }

    @Test
    void patchesPreserveOtherFieldsAfterReload() {
        var seller = studio();
        var mug = products.create(new ProductCreateRequest(
                "Mug", "Blue stoneware", Set.of("drinkware"), seller.id()));

        profiles.patch(seller.id(), new SellerProfilePatchRequest(null, null, "Pottery", null));
        products.patch(mug.id(), new ProductPatchRequest("Tea mug", null, null, null));
        db.flush();
        db.clear();

        var updatedSeller = new SellerProfileResponse(seller.id(), "Clay Studio",
                "clay@example.test", "Pottery", Set.of("ceramics"));
        var updatedMug = new ProductResponse(mug.id(), "Tea mug", "Blue stoneware",
                Set.of("drinkware"), seller.id());
        assertEquals(updatedSeller, profiles.findById(seller.id()));
        assertEquals(updatedMug, products.findById(mug.id()));
        assertEquals(List.of(updatedSeller), profiles.searchByTag("CERAMICS"));
        assertEquals(List.of(updatedMug), products.searchByTag("Drinkware"));
        assertTrue(products.searchByTag("drink").isEmpty());
    }

    @Test
    void replacementKeepsIdsAndUpdatesOwnership() {
        var first = studio();
        var second = profiles.create(new SellerProfileCreateRequest(
                "Wood Shop", "wood@example.test", "Carving", Set.of("wood")));
        var mug = products.create(new ProductCreateRequest(
                "Mug", "Stoneware", Set.of("cups"), first.id()));

        var seller = profiles.replace(second.id(), new SellerProfileReplaceRequest(
                "Oak Shop", "oak@example.test", "Woodwork", Set.of("oak")));
        var bowl = products.replace(mug.id(), new ProductReplaceRequest(
                "Bowl", "Oak bowl", Set.of("bowls"), second.id()));
        db.flush();
        db.clear();

        assertEquals(second.id(), seller.id());
        assertEquals(mug.id(), bowl.id());
        assertEquals(List.of(seller), profiles.searchByTag("oak"));
        assertTrue(products.findByOwnerId(first.id()).isEmpty());
        assertEquals(List.of(bowl), products.findByOwnerId(second.id()));
        assertEquals(List.of(bowl), products.findAll());
        assertEquals(2, profiles.findAll().size());
    }

    @Test
    void rejectsDuplicateEmailRegardlessOfCase() {
        studio();
        var error = assertThrows(ResponseStatusException.class, () -> profiles.create(
                new SellerProfileCreateRequest("Other", "CLAY@example.test", "Art", Set.of())));
        assertEquals(CONFLICT, error.getStatusCode());
    }

    @Test
    void rejectsMissingOwner() {
        var error = assertThrows(ResponseStatusException.class, () -> products.create(
                new ProductCreateRequest("Mug", "Stoneware", Set.of("cups"), 999L)));
        assertEquals(NOT_FOUND, error.getStatusCode());
    }

    @Test
    void putRequiresTheFullProfile() {
        var seller = studio();
        var error = assertThrows(ResponseStatusException.class, () -> profiles.replace(
                seller.id(), new SellerProfileReplaceRequest("New shop", null, null, null)));
        assertEquals(BAD_REQUEST, error.getStatusCode());
    }
}
