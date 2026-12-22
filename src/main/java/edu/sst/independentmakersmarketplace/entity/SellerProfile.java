package edu.sst.independentmakersmarketplace.entity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "seller_profiles")
public class SellerProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String shopName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(length = 2000)
    private String description;

    @ElementCollection
    @CollectionTable(name = "seller_tags", joinColumns = @JoinColumn(name = "seller_id"))
    @Column(name = "tag", nullable = false)
    private Set<String> tags = new HashSet<>();

    protected SellerProfile() {
    }

    public SellerProfile(String shopName, String email, String description, Set<String> tags) {
        update(shopName, email, description, tags);
    }

    public void update(String shopName, String email, String description, Set<String> tags) {
        this.shopName = shopName;
        this.email = email;
        this.description = description;
        this.tags.clear();
        this.tags.addAll(tags);
    }

    public Long getId() {
        return id;
    }

    public String getShopName() {
        return shopName;
    }

    public String getEmail() {
        return email;
    }

    public String getDescription() {
        return description;
    }

    public Set<String> getTags() {
        return tags;
    }
}
