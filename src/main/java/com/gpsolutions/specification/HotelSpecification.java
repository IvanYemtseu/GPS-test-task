package com.gpsolutions.specification;

import com.gpsolutions.entity.Hotel;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class HotelSpecification {

    private HotelSpecification() {}

    public static Specification<Hotel> hasName(String name) {
        return (root, query, cb) -> {
            if (name == null || name.isBlank()) return null;
            return cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
        };
    }

    public static Specification<Hotel> hasBrand(String brand) {
        return (root, query, cb) -> {
            if (brand == null || brand.isBlank()) return null;
            return cb.like(cb.lower(root.get("brand")), "%" + brand.toLowerCase() + "%");
        };
    }

    public static Specification<Hotel> hasCity(String city) {
        return (root, query, cb) -> {
            if (city == null || city.isBlank()) return null;
            return cb.like(cb.lower(root.get("address").get("city")), "%" + city.toLowerCase() + "%");
        };
    }

    public static Specification<Hotel> hasCountry(String country) {
        return (root, query, cb) -> {
            if (country == null || country.isBlank()) return null;
            return cb.like(cb.lower(root.get("address").get("country")), "%" + country.toLowerCase() + "%");
        };
    }

    public static Specification<Hotel> hasAmenities(List<String> amenities) {
        return (root, query, cb) -> {
            if (amenities == null || amenities.isEmpty()) return null;
            query.distinct(true);
            Join<Hotel, String> amenityJoin = root.join("amenities");
            Predicate[] predicates = amenities.stream()
                .map(a -> cb.like(cb.lower(amenityJoin), "%" + a.toLowerCase() + "%"))
                .toArray(Predicate[]::new);
            return cb.or(predicates);
        };
    }
}
