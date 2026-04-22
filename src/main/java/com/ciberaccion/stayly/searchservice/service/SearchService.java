package com.ciberaccion.stayly.searchservice.service;

import com.ciberaccion.stayly.searchservice.dto.response.RoomAvailabilityResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface SearchService {

    List<RoomAvailabilityResponse> searchAvailableRooms(UUID hotelId, LocalDate checkIn, LocalDate checkOut);
}