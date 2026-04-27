package com.gpsolutions.dto;

import com.gpsolutions.entity.Address;
import com.gpsolutions.entity.ArrivalTime;
import com.gpsolutions.entity.Contact;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateHotelRequest {
    private String name;
    private String description;
    private String brand;
    private Address address;
    private Contact contacts;
    private ArrivalTime arrivalTime;
}
