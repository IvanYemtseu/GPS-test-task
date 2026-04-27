package com.gpsolutions.service;

import com.gpsolutions.dto.CreateHotelRequest;
import com.gpsolutions.dto.HotelDetailDto;
import com.gpsolutions.dto.HotelSummaryDto;
import com.gpsolutions.entity.Hotel;
import com.gpsolutions.exception.HotelNotFoundException;
import com.gpsolutions.repository.HotelRepository;
import com.gpsolutions.specification.HotelSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotelService {

    private final HotelRepository hotelRepository;

    public List<HotelSummaryDto> getAllHotels() {
        return hotelRepository.findAll().stream()
            .map(this::toSummary)
            .collect(Collectors.toList());
    }

    public HotelDetailDto getHotelById(Long id) {
        Hotel hotel = hotelRepository.findById(id)
            .orElseThrow(() -> new HotelNotFoundException(id));
        return toDetail(hotel);
    }

    public List<HotelSummaryDto> searchHotels(String name, String brand, String city,
                                               String country, List<String> amenities) {
        Specification<Hotel> spec = Specification
            .where(HotelSpecification.hasName(name))
            .and(HotelSpecification.hasBrand(brand))
            .and(HotelSpecification.hasCity(city))
            .and(HotelSpecification.hasCountry(country))
            .and(HotelSpecification.hasAmenities(amenities));

        return hotelRepository.findAll(spec).stream()
            .map(this::toSummary)
            .collect(Collectors.toList());
    }

    @Transactional
    public HotelSummaryDto createHotel(CreateHotelRequest request) {
        Hotel hotel = new Hotel();
        hotel.setName(request.getName());
        hotel.setDescription(request.getDescription());
        hotel.setBrand(request.getBrand());
        hotel.setAddress(request.getAddress());
        hotel.setContacts(request.getContacts());
        hotel.setArrivalTime(request.getArrivalTime());
        return toSummary(hotelRepository.save(hotel));
    }

    @Transactional
    public HotelDetailDto addAmenities(Long id, List<String> amenities) {
        Hotel hotel = hotelRepository.findById(id)
            .orElseThrow(() -> new HotelNotFoundException(id));
        hotel.getAmenities().addAll(amenities);
        return toDetail(hotelRepository.save(hotel));
    }

    public Map<String, Long> getHistogram(String param) {
        List<Object[]> results = switch (param.toLowerCase()) {
            case "brand"     -> hotelRepository.countByBrand();
            case "city"      -> hotelRepository.countByCity();
            case "country"   -> hotelRepository.countByCountry();
            case "amenities" -> hotelRepository.countByAmenity();
            default -> throw new IllegalArgumentException(
                "Invalid histogram parameter: '" + param + "'. Valid values: brand, city, country, amenities");
        };

        return results.stream()
            .filter(row -> row[0] != null)
            .collect(Collectors.toMap(
                row -> (String) row[0],
                row -> (Long) row[1]
            ));
    }

    private HotelSummaryDto toSummary(Hotel hotel) {
        return HotelSummaryDto.builder()
            .id(hotel.getId())
            .name(hotel.getName())
            .description(hotel.getDescription())
            .address(formatAddress(hotel))
            .phone(hotel.getContacts() != null ? hotel.getContacts().getPhone() : null)
            .build();
    }

    private HotelDetailDto toDetail(Hotel hotel) {
        return HotelDetailDto.builder()
            .id(hotel.getId())
            .name(hotel.getName())
            .description(hotel.getDescription())
            .brand(hotel.getBrand())
            .address(hotel.getAddress())
            .contacts(hotel.getContacts())
            .arrivalTime(hotel.getArrivalTime())
            .amenities(hotel.getAmenities())
            .build();
    }

    private String formatAddress(Hotel hotel) {
        if (hotel.getAddress() == null) return null;
        var a = hotel.getAddress();
        return "%s %s, %s, %s, %s".formatted(
            a.getHouseNumber(), a.getStreet(), a.getCity(), a.getPostCode(), a.getCountry());
    }
}
