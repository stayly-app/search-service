package com.ciberaccion.stayly.searchservice.listener;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingEventListener {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    @SqsListener("${booking.events.queue.url}")
    public void onBookingConfirmed(String message) {
        try {
            // Extraer mensaje del envelope SNS
            JsonNode envelope = objectMapper.readTree(message);
            String actualMessage = envelope.has("Message")
                    ? envelope.path("Message").asText()
                    : message;

            JsonNode root = objectMapper.readTree(actualMessage);
            JsonNode payload = root.path("payload");

            String hotelId = payload.path("hotelId").asText();
            String checkIn = payload.path("checkIn").asText();
            String checkOut = payload.path("checkOut").asText();

            String cacheKey = String.format("availability:hotel:%s:%s:%s", hotelId, checkIn, checkOut);
            redisTemplate.delete(cacheKey);
            log.info("Cache invalidated for key: {}", cacheKey);

        } catch (Exception e) {
            log.error("Failed to process BookingConfirmed event", e);
        }
    }
}