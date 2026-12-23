package com.bbsrexplore.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
@Entity
@Table(name = "places")
public class Place {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "place_id")
    private Long placeId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
    @Column(name = "place_name", nullable = false, length = 200)
    private String placeName;
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    @Column(name = "address", columnDefinition = "TEXT")
    private String address;
    @Column(name = "latitude", precision = 10, scale = 7)
    private BigDecimal latitude;
    @Column(name = "longitude", precision = 10, scale = 7)
    private BigDecimal longitude;
    @Column(name = "min_price", precision = 10, scale = 2)
    private BigDecimal minPrice;
    @Column(name = "max_price", precision = 10, scale = 2)
    private BigDecimal maxPrice;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "opening_hours", columnDefinition = "JSON")
    private String openingHours;
    @Column(name = "is_wheelchair_accessible")
    private Boolean wheelchairAccessible = false;
    @Column(name = "has_parking")
    private Boolean hasParking = false;
    @Column(name = "has_restroom")
    private Boolean hasRestroom = false;
    @Column(name = "contact_number", length = 20)
    private String contactNumber;
    @Column(name = "website_url", length = 500)
    private String websiteUrl;
    @Column(name = "average_rating", precision = 3, scale = 2)
    private BigDecimal averageRating = new BigDecimal("0.00");
    @ElementCollection
    @CollectionTable(name = "place_amenities", joinColumns = @JoinColumn(name = "place_id"))
    @Column(name = "amenity_name", nullable = false, length = 80)
    private Set<String> amenities = new HashSet<>();
    @ElementCollection
    @CollectionTable(name = "place_mood_tags", joinColumns = @JoinColumn(name = "place_id"))
    @Column(name = "mood_tag", nullable = false, length = 80)
    private Set<String> moodTags = new HashSet<>();
    @Column(name = "is_active")
    private Boolean active = true;
    @Column(name = "is_hidden_gem", nullable = false)
    private Boolean hiddenGem = false;
    @Column(name = "created_at",
            insertable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at",
            insertable = false, updatable = false)
    private LocalDateTime updatedAt;
    // Default constructor
    public Place() {
    }
    // Getters and setters
    public Long getPlaceId() {
        return placeId;
    }
    public void setPlaceId(Long placeId) {
        this.placeId = placeId;
    }
    public Category getCategory() {
        return category;
    }
    public void setCategory(Category category) {
        this.category = category;
    }
    public String getPlaceName() {
        return placeName;
    }
    public void setPlaceName(String placeName) {
        this.placeName = placeName;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public String getAddress() {
        return address;
    }
    public void setAddress(String address) {
        this.address = address;
    }
    public BigDecimal getLatitude() {
        return latitude;
    }
    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }
    public BigDecimal getLongitude() {
        return longitude;
    }
    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }
    public BigDecimal getMinPrice() {
        return minPrice;
    }
    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }
    public BigDecimal getMaxPrice() {
        return maxPrice;
    }
    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }
    public String getOpeningHours() {
        return openingHours;
    }
    public void setOpeningHours(String openingHours) {
        this.openingHours = openingHours;
    }
    public Boolean getWheelchairAccessible() {
        return wheelchairAccessible;
    }
    public void setWheelchairAccessible(Boolean wheelchairAccessible) {
        this.wheelchairAccessible = wheelchairAccessible;
    }
    public Boolean getHasParking() {
        return hasParking;
    }
    public void setHasParking(Boolean hasParking) {
        this.hasParking = hasParking;
    }
    public Boolean getHasRestroom() {
        return hasRestroom;
    }
    public void setHasRestroom(Boolean hasRestroom) {
        this.hasRestroom = hasRestroom;
    }
    public String getContactNumber() {
        return contactNumber;
    }
    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }
    public String getWebsiteUrl() {
        return websiteUrl;
    }
    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl;
    }
    public BigDecimal getAverageRating() {
        return averageRating;
    }
    public void setAverageRating(BigDecimal averageRating) {
        this.averageRating = averageRating;
    }
    public Set<String> getAmenities() { return amenities; }
    public void setAmenities(Set<String> amenities) { this.amenities = amenities == null ? new HashSet<>() : new HashSet<>(amenities); }
    public Set<String> getMoodTags() { return moodTags; }
    public void setMoodTags(Set<String> moodTags) { this.moodTags = moodTags == null ? new HashSet<>() : new HashSet<>(moodTags); }
    public Boolean getActive() {
        return active;
    }
    public void setActive(Boolean active) {
        this.active = active;
    }
    public Boolean getHiddenGem() {
        return hiddenGem;
    }
    public void setHiddenGem(Boolean hiddenGem) {
        this.hiddenGem = hiddenGem;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
