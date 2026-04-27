package com.gpsolutions.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.gpsolutions.entity.Address;
import com.gpsolutions.entity.ArrivalTime;
import com.gpsolutions.entity.Contact;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class HotelDetailDto {
    private Long id;
    private String name;
    private String description;
    private String brand;
    private Address address;
    private Contact contacts;
    private ArrivalTime arrivalTime;
    private List<String> amenities;
}
