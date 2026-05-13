package com.nv.bookingservice.api.controllers.api.ticket;

import com.nv.bookingservice.api.forms.ticket.ClickItemBookingForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Tieppv
 * @date 11/11/2025 - 7:44 PM
 * Description:
 */
@RestController
@AllArgsConstructor
@RequestMapping(value = "/api/v1/booking/search")
@Tag(name = "Danh sách API về lịch sử tìm kiếm")
public class SearchController {
    private final SearchService searchService;

    @Operation(summary = "API lấy danh sách lịch sử tìm kiếm")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @GetMapping("/history")
    public ResponseObject getHistory(@RequestParam(value = "searchType", defaultValue = "TICKET") String searchType) {
        return new ResponseObject(searchService.getUserSearchHistory(searchType));
    }

    @Operation(summary = "API xoá 1 lịch sử tìm kiếm")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @DeleteMapping("/delete")
    public ResponseObject deleteOne(@RequestParam(value = "id") String id) {
        searchService.deleteSearchHistory(id);
        return new ResponseObject(true, null, ErrorCode.SUCCESS.toString(), ErrorCode.SUCCESS.toString(), null, "true");
    }

    @Operation(summary = "API xoá tất cả lịch sử tìm kiếm")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @DeleteMapping("/delete-all")
    public ResponseObject deleteAll(@RequestParam(value = "searchType", defaultValue = "TICKET") String searchType) {
        searchService.deleteAllSearchHistory(searchType);
        return new ResponseObject(true, null, ErrorCode.SUCCESS.toString(), ErrorCode.SUCCESS.toString(), null, "true");
    }

    @Operation(summary = "API lấy danh sách top tìm kiếm")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @GetMapping("/top")
    public ResponseObject getTopSearch(@RequestParam(value = "searchType", defaultValue = "TICKET") String searchType) {
        return new ResponseObject(searchService.getTopItems(searchType));
    }

    @Operation(summary = "API lưu item tìm kiếm")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @PostMapping("/click-item")
    public ResponseObject saveClickItem(@RequestBody ClickItemBookingForm form) {
        Map<String, Object> moreInfo = new HashMap<>();
        moreInfo.put("itemType", form.getItemType());
        moreInfo.put("defaultPrice", form.getDefaultPrice());
        searchService.saveItemClick(form.getItemId(), "TICKET", form.getItemName(), moreInfo);
        return new ResponseObject(true, null, ErrorCode.SUCCESS.toString(), ErrorCode.SUCCESS.toString(), null, "true");
    }


}
