package com.windyc.community.user.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.concurrent.TimeUnit;

@Getter
@Builder
public class AvailabilityResponse {
    private boolean availability;
    private String resource;
    private String reservationToken;
    private long ttl;
    private TimeUnit timeUnit;
}
