package com.nv.bookingservice.api.controllers.api.ticket;

import com.nv.bookingservice.api.forms.CheckoutCartForm;
import com.nv.bookingservice.api.forms.DeleteCartTicketItemForm;
import com.nv.bookingservice.api.forms.UpdateCartForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.CartService;
import com.nv.bookingservice.service.CheckoutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/31/2025 - 3:21 PM
 * Description:
 */
@RestController
@AllArgsConstructor
@RequestMapping(value = "/api/v1/booking/cart")
@Tag(name = "Danh sách API về giỏ hàng")
public class CartController {
    private final CartService cartService;
    private final CheckoutService checkoutService;

    @Operation(summary = "API xem giỏ hàng")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @GetMapping("")
    public ResponseObject getCart(@RequestParam(value = "itemType", required = false) String itemType,
                                  @RequestParam(value = "langCode", required = false) String langCode) {
        langCode = langCode == null ? "vi" : langCode;
        return new ResponseObject(cartService.getCart(itemType, langCode));
    }

    @Operation(summary = "API xem chi tiết sản phẩm giỏ hàng")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @GetMapping("/detail")
    public ResponseObject getDetailItem(@RequestParam(value = "itemId") String itemId,
                                  @RequestParam(value = "langCode", required = false) String langCode) {
        langCode = langCode == null ? "vi" : langCode;
        return new ResponseObject(cartService.getDetailItem(itemId, langCode));
    }

    @Operation(summary = "API xoá giỏ hàng")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @DeleteMapping("/delete")
    public ResponseObject deleteCart(@RequestParam(value = "itemIds") List<String> itemIds) {
        return new ResponseObject(cartService.deleteCart(itemIds));
    }

    @Operation(summary = "API cập nhật giỏ hàng")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @PostMapping("/update")
    public ResponseObject updateCart(@RequestBody UpdateCartForm updateCartForm) {
        return new ResponseObject(cartService.updateCart(updateCartForm));
    }

    @Operation(summary = "API thanh toán giỏ hàng")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @PostMapping("/checkout")
    public ResponseObject checkoutCart(@RequestBody CheckoutCartForm checkoutCartForm, HttpServletRequest request) {
        return new ResponseObject(checkoutService.checkoutCart(checkoutCartForm, request));
    }

    @Operation(summary = "API thanh toán giỏ hàng")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @PostMapping("/{cartId}/payments")
    public ResponseObject paymentCarts(@PathVariable String cartId, @RequestBody CheckoutCartForm checkoutCartForm, HttpServletRequest request) {
        return new ResponseObject(checkoutService.paymentCarts(cartId, checkoutCartForm, request));
    }

    @Operation(summary = "API xoá item TICKET trong giỏ hàng")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @PostMapping("/delete-ticket")
    public ResponseObject deleteTicket(@RequestBody List<DeleteCartTicketItemForm> request) {
        return new ResponseObject(cartService.deleteTicketItem(request));
    }

    @GetMapping ("/get-product-category")
    public ResponseObject getProductCategory ( @RequestParam( defaultValue = "0") int page, // trang
                                               @RequestParam (defaultValue =  "10") int size // kích thước trang
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return new ResponseObject((cartService.getProductCategory(pageable)));
    }
}
