package edu.sst.independentmakersmarketplace.entity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    @ElementCollection
    @CollectionTable(name = "product_tags", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "tag", nullable = false)
    private Set<String> tags = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private SellerProfile owner;

    protected Product() {
    }

    public Product(String name, String description, Set<String> tags, SellerProfile owner) {
        update(name, description, tags, owner);
    }

    public void update(String name, String description, Set<String> tags, SellerProfile owner) {
        this.name = name;
        this.description = description;
        this.tags.clear();
        this.tags.addAll(tags);
        this.owner = owner;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Set<String> getTags() {
        return tags;
    }

    public SellerProfile getOwner() {
        return owner;
    }
}
