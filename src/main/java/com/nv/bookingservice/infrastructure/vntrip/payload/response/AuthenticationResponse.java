package com.nv.bookingservice.infrastructure.vntrip.payload.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nv.bookingservice.infrastructure.vntrip.model.VnTripToken;
import lombok.Data;

import java.time.Instant;

/**
 * @author Tieppv
 * @date 4/23/2025 - 4:21 PM
 * Description: Authentication body response
 */
@Data
public class AuthenticationResponse {
    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("token_type")
    private String tokenType;

    @JsonProperty("expires_in")
    private Long expiresIn;

    @JsonProperty("refresh_token")
    private String refreshToken;

    @JsonProperty("scope")
    private String scope;

    public VnTripToken toToken() {
        Instant expiresAt = Instant.now().plusSeconds(expiresIn);
        return new VnTripToken(accessToken, refreshToken, expiresAt);
    }
}
