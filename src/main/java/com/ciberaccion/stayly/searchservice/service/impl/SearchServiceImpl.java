package com.ciberaccion.stayly.searchservice.service.impl;

import com.ciberaccion.stayly.searchservice.client.HotelServiceClient;
import com.ciberaccion.stayly.searchservice.dto.response.RoomAvailabilityResponse;
import com.ciberaccion.stayly.searchservice.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {

    private final HotelServiceClient hotelServiceClient;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final long CACHE_TTL_SECONDS = 300;

    @Override
    public List<RoomAvailabilityResponse> searchAvailableRooms(UUID hotelId, LocalDate checkIn, LocalDate checkOut) {
        String cacheKey = buildCacheKey(hotelId, checkIn, checkOut);

        // 1. Buscar en Redis
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.info("Cache HIT - key: {}", cacheKey);
            return (List<RoomAvailabilityResponse>) cached;
        }

        // 2. Cache MISS - consultar hotel-service
        log.info("Cache MISS - key: {}", cacheKey);
        List<RoomAvailabilityResponse> rooms = hotelServiceClient.getAvailableRooms(hotelId);

        // 3. Guardar en Redis con TTL
        redisTemplate.opsForValue().set(cacheKey, rooms, CACHE_TTL_SECONDS, TimeUnit.SECONDS);

        return rooms;
    }

    private String buildCacheKey(UUID hotelId, LocalDate checkIn, LocalDate checkOut) {
        return String.format("availability:hotel:%s:%s:%s", hotelId, checkIn, checkOut);
    }
}