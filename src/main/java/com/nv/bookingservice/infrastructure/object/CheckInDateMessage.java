package com.nv.bookingservice.infrastructure.object;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.nv.bookingservice.infrastructure.constants.BookingOrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckInDateMessage {
    private String orderCode;

    // Rabbit listener expects LocalDate
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate checkInDate;
}

