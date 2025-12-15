package com.nv.bookingservice.api.controllers.api.vntrip;

import com.nv.bookingservice.api.forms.RequestForm;
import com.nv.bookingservice.api.forms.VnTripPostbackForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.VnTripResponse;
import com.nv.bookingservice.infrastructure.vntrip.constants.VnTripResponseCode;
import com.nv.bookingservice.infrastructure.vntrip.payload.request.RedirectURLRequest;
import com.nv.bookingservice.service.vntrip.VnTripUrlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * @author Tieppv
 * @date 4/24/2025 - 8:28 AM
 * Description: Api for VNTRIP Integration
 */
@RestController
@AllArgsConstructor
@RequestMapping(value = "/api/v1/booking/vntrip")
@Tag(name = "Danh sách API về tích hợp hệ thống VNTRIP")
public class VnTripIntegrationController {
    private final VnTripUrlService vnTripUrlService;

    @Operation(
            summary = "API lấy url webview",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "API lấy url webview",
                    required = true,
                    content = @Content(schema =  @Schema(implementation = RedirectURLRequest.class))
            )
    )

    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )

    @PostMapping("/url")
    public ResponseObject getUrl(@Valid @RequestBody RequestForm request) {
        return new ResponseObject(vnTripUrlService.getRedirectURL(request.convertToObject(RedirectURLRequest.class)));
    }

    @Operation(summary = "API lấy link web view VNTRIP")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @GetMapping("/get-web-view")
    public ResponseObject getListPartnerByType(@RequestParam(value = "type", defaultValue = "hotel") String type) {
        RedirectURLRequest request = new RedirectURLRequest();
        request.setType(type);
        return new ResponseObject(vnTripUrlService.getRedirectURL(request));
    }

    @PostMapping("/postback")
    public ResponseEntity<VnTripResponse> postBack(@Valid @RequestBody VnTripPostbackForm request) {
        vnTripUrlService.handleVnTripPostback(request);
        return ResponseEntity.ok(VnTripResponseCode.SUCCESS.toResponse());
    }
}
