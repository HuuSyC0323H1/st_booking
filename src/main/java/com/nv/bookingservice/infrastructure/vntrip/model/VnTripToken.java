package com.nv.bookingservice.infrastructure.vntrip.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * @author Tieppv
 * @date 4/23/2025 - 9:39 PM
 * Description: Token model
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class VnTripToken {
    private String accessToken;
    private String refreshToken;
    private Instant expiresAt;

    @JsonIgnore
    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt.minusSeconds(60));
    }
}
