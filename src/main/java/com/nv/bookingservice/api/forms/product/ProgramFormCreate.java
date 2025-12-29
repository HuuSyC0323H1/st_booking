package com.nv.bookingservice.api.forms.product;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.nv.bookingservice.infrastructure.constants.Message;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProgramFormCreate {

    @NotNull(message = Message.NOT_NULL)
    private Long productId;

    @NotNull(message = Message.NOT_NULL)
    private Integer status;

    @NotNull(message = Message.NOT_NULL)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    private LocalDate startDate;

    @NotNull(message = Message.NOT_NULL)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    private LocalDate endDate;

    @NotEmpty(message = Message.NOT_EMPTY)
    private List<String> hours;

    @NotEmpty(message = Message.NOT_EMPTY)
    @Valid
    private List<ProgramForm> programForms;

    @NotNull(message = Message.NOT_NULL)
    private String createdBy;
}
