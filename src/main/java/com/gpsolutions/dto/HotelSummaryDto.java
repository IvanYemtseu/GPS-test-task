package com.gpsolutions.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class HotelSummaryDto {
    private Long id;
    private String name;
    private String description;
    private String address;
    private String phone;
}
