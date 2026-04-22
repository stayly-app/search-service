package com.ciberaccion.stayly.searchservice.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomAvailabilityResponse {

    @JsonProperty("id")
    private UUID roomId;
    private UUID hotelId;
    private String roomNumber;
    private String type;
    private Integer capacity;
    private BigDecimal pricePerNight;
    private String amenities;
    private String status;
}