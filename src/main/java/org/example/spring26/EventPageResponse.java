package org.example.spring26;

public record EventPageResponse(Long id, String name, Double latitude, Double longitude,
                                Double distanceInMeters) {
}