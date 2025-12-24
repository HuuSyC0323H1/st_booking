package com.nv.bookingservice.api.forms.product;

import com.nv.bookingservice.infrastructure.constants.Message;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class ProgramUpdateForm {
    private Long id;

    @NotNull(message = Message.NOT_NULL)
    private Long productId;

    @NotNull(message = Message.NOT_NULL)
    private Integer status;

    @NotNull(message = Message.NOT_NULL)
    private LocalDate startDate;

    @NotNull(message = Message.NOT_NULL)
    private LocalDate endDate;

    @NotEmpty(message = Message.NOT_EMPTY)
    private List<String> hours;

    @NotEmpty(message = Message.NOT_EMPTY)
    @Valid
    private List<ProgramForm> programForms;

    @NotNull(message = Message.NOT_NULL)
    private String updatedBy;
}
