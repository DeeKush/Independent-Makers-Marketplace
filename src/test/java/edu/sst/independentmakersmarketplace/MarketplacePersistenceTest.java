package edu.sst.independentmakersmarketplace;

import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:marketplace")
@Transactional
class MarketplacePersistenceTest {
    @Autowired
    private EntityManager db;

    private SellerProfile clayStudio() {
        return new SellerProfile("Clay Studio", "clay@example.test",
                "Makes ceramic kitchenware", Set.of("ceramics"));
    }

    @Test
    void findsTheMugThroughItsSeller() {
        SellerProfile seller = clayStudio();
        db.persist(seller);
        Product mug = new Product("Glazed tea mug", "Handmade blue stoneware mug",
                Set.of("drinkware"), seller);
        db.persist(mug);
        db.flush();
        db.clear();

        SellerProfile studio = db.createQuery(
                "select s from SellerProfile s where :tag member of s.tags", SellerProfile.class)
                .setParameter("tag", "ceramics")
                .getSingleResult();
        assertEquals(seller.getId(), studio.getId());

        Product listing = db.createQuery(
                "select p from Product p where p.owner = :seller and :tag member of p.tags", Product.class)
                .setParameter("seller", studio)
                .setParameter("tag", "drinkware")
                .getSingleResult();
        assertEquals(mug.getId(), listing.getId());
        assertEquals("Glazed tea mug", listing.getName());
        assertEquals("clay@example.test", listing.getOwner().getEmail());
    }

    @Test
    void rejectsDuplicateEmails() {
        db.persist(clayStudio());
        assertThrows(PersistenceException.class, () -> {
            db.persist(clayStudio());
            db.flush();
        });
    }
}
