package edu.sst.independentmakersmarketplace.repository;

import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:marketplace")
@Transactional
class MarketplaceRepositoryTest {
    @Autowired
    SellerProfileRepository profiles;

    @Autowired
    ProductRepository products;

    private SellerProfile studio() {
        return profiles.save(new SellerProfile("Clay Studio", "Clay@example.test",
                "Kitchenware", Set.of("ceramics", "Ceramics")));
    }

    @Test
    void emailLookupIgnoresCase() {
        var seller = studio();
        assertEquals(seller, profiles.findByEmailIgnoreCase("CLAY@example.test").orElseThrow());
        assertTrue(profiles.findByEmailIgnoreCase("other@example.test").isEmpty());
    }

    @Test
    void wholeTagsMatchOnceEvenWithDifferentCapitalization() {
        var seller = studio();
        var mug = products.save(new Product("Mug", "Stoneware", Set.of("Cups", "cups"), seller));
        products.save(new Product("Mini mug", "Porcelain", Set.of("teacups"), seller));

        assertEquals(List.of(seller), profiles.findDistinctByTag("CERAMICS"));
        assertTrue(profiles.findDistinctByTag("ceramic").isEmpty());
        assertEquals(List.of(mug), products.findDistinctByTag("CuPs"));
        assertTrue(products.findDistinctByTag("%").isEmpty());
    }

    @Test
    void ownerLookupOnlyReturnsThatSellersListings() {
        var seller = studio();
        var other = profiles.save(new SellerProfile("Wood Shop", "wood@example.test",
                "Woodwork", Set.of("oak")));
        var mug = products.save(new Product("Mug", "Stoneware", Set.of("cups"), seller));
        var plate = products.save(new Product("Plate", "Porcelain", Set.of("plates"), seller));
        products.save(new Product("Board", "Oak", Set.of("boards"), other));

        assertEquals(Set.of(mug, plate), Set.copyOf(products.findByOwner_Id(seller.getId())));
    }
}
