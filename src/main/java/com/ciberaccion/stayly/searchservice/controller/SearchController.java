package com.ciberaccion.stayly.searchservice.controller;

import com.ciberaccion.stayly.searchservice.dto.response.RoomAvailabilityResponse;
import com.ciberaccion.stayly.searchservice.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public ResponseEntity<List<RoomAvailabilityResponse>> search(
            @RequestParam UUID hotelId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut) {

        return ResponseEntity.ok(searchService.searchAvailableRooms(hotelId, checkIn, checkOut));
    }
}