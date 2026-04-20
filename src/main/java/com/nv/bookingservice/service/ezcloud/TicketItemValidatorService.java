package com.nv.bookingservice.service.ezcloud;

import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.ezcloud.payload.request.SearchAvailabilityTicketRequest;
import com.nv.bookingservice.infrastructure.ezcloud.payload.response.AvailabilityTicketResponse;
import com.nv.bookingservice.infrastructure.proxy.EzCloudProxy;
import com.nv.bookingservice.utils.PriceUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * @author Tieppv
 * @date 11/6/2025 - 5:34 PM
 * Description:
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TicketItemValidatorService {
    private final EzCloudProxy ezCloudProxy;
    @Value("${ezcloud.markup.price.percent}")
    private String ezMarkupPricePercent;

    public void validateTicketRequest(Integer siteId, String checkInDate,
                                      List<CreateBookingForm.Ticket> tickets, BigDecimal totalAmount, BigDecimal paymentAmount) {
        SearchAvailabilityTicketRequest request = new SearchAvailabilityTicketRequest();
        request.setSiteId(siteId);
        request.setCheckInDate(checkInDate);
        AvailabilityTicketResponse response = ezCloudProxy.searchAvailabilityTicket(request);

        if (response == null || CollectionUtils.isEmpty(response.getTickets())) {
            throw new NVException(ErrorCode.TICKET_NOT_FOUND);
        }

        BigDecimal computedTotal = BigDecimal.ZERO;
        float markUpPrice = Float.parseFloat(ezMarkupPricePercent);

        for (CreateBookingForm.Ticket ticketReq : tickets) {
            //Vé có tồn tại ko
            AvailabilityTicketResponse.TicketRes ticketRes = response.getTickets().stream()
                    .filter(t -> t.getServiceGroupId().equals(ticketReq.getServiceGroupId()))
                    .findFirst()
                    .orElseThrow(() -> new NVException(ErrorCode.TICKET_NOT_FOUND));

            //Tìm đúng loại giá trong serviceRates
            AvailabilityTicketResponse.ServiceRateRes rateRes = ticketRes.getServiceRates().stream()
                    .filter(r -> r.getServiceRateId().equals(ticketReq.getServiceRateId()))
                    .findFirst()
                    .orElseThrow(() -> new NVException(ErrorCode.SERVICE_RATE_NOT_FOUND));


            //Validate giá vé
            BigDecimal backendPrice = BigDecimal.valueOf(rateRes.getPrice());
            BigDecimal clientPrice = ticketReq.getPrice();

            //Markup Price
            if (markUpPrice > 0) {
                clientPrice = PriceUtils.removeMakeupPrice(clientPrice, ezMarkupPricePercent);
            }

            if (clientPrice.compareTo(backendPrice) > 0.001) {
                throw new NVException(ErrorCode.INVALID_TICKET_PRICE);
            }

            //Validate số lượng
            int quantity = ticketReq.getQuantity();
            if (quantity <= 0) {
                throw new NVException(ErrorCode.INVALID_TICKET_QUANTITY);
            }

            // Lấy thông tin giới hạn
            int min = rateRes.getMinTicketBooking();
            int max = rateRes.getMaxTicketBooking();
            int daily = rateRes.getDailyQuantity();
            int sale = rateRes.getSaleQuantity();
            int unit = rateRes.getUnitQuantity();

            //Kiểm tra min
            if (min > 0 && quantity < min) {
                throw new NVException(ErrorCode.BELOW_MIN_BOOKING);
            }

            //Kiểm tra max
            if (max > 0 && quantity > max) {
                throw new NVException(ErrorCode.EXCEED_MAX_BOOKING);
            }

            //Kiểm tra daily limit
            if (daily > 0 && quantity > daily) {
                throw new NVException(ErrorCode.EXCEED_DAILY_LIMIT);
            }

            //Kiểm tra tổng sale quantity
            if (sale > 0 && quantity > sale) {
                throw new NVException(ErrorCode.EXCEED_TOTAL_LIMIT);
            }

            //Kiểm tra bội số (unitQuantity)
            if (unit > 1 && (quantity % unit != 0)) {
                throw new NVException(ErrorCode.INVALID_TICKET_UNIT);
            }

            computedTotal = computedTotal.add(
                    backendPrice.multiply(BigDecimal.valueOf(quantity))
            );

        }

        BigDecimal expectedTotal = computedTotal;


        if (expectedTotal.compareTo(BigDecimal.ZERO) < 0) expectedTotal = BigDecimal.ZERO;
        if (markUpPrice > 0) {
            totalAmount = PriceUtils.removeMakeupPrice(totalAmount, ezMarkupPricePercent);
            paymentAmount = PriceUtils.removeMakeupPrice(paymentAmount, ezMarkupPricePercent);
        }

        //Validate tổng tiền
        if (totalAmount.compareTo(expectedTotal) > 0.01) {
            throw new NVException(ErrorCode.INVALID_TOTAL_AMOUNT);
        }

        if (!Objects.equals(paymentAmount, totalAmount)) {
            throw new NVException(ErrorCode.INVALID_AMOUNT);
        }

        //Validate số tiền thanh toán
        if (paymentAmount.compareTo(totalAmount) > 0.01) {
            throw new NVException(ErrorCode.INVALID_PAYMENT_AMOUNT);
        }
    }




}
