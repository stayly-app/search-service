package com.ciberaccion.stayly.searchservice.client;

import com.ciberaccion.stayly.searchservice.dto.response.RoomAvailabilityResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class HotelServiceClient {

    private final RestClient restClient;

    @Value("${hotel-service.url}")
    private String hotelServiceUrl;

    public List<RoomAvailabilityResponse> getAvailableRooms(UUID hotelId) {
        return restClient.get()
                .uri(hotelServiceUrl + "/api/v1/hotels/{hotelId}/rooms?status=AVAILABLE", hotelId)
                .retrieve()
                .body(new ParameterizedTypeReference<List<RoomAvailabilityResponse>>() {});
    }
}