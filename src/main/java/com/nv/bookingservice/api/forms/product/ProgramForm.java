    package com.nv.bookingservice.api.forms.product;

    import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
    import com.nv.bookingservice.infrastructure.constants.Message;
    import jakarta.validation.Valid;
    import jakarta.validation.constraints.NotEmpty;
    import jakarta.validation.constraints.NotNull;
    import lombok.AllArgsConstructor;
    import lombok.Builder;
    import lombok.Data;
    import lombok.NoArgsConstructor;

    import java.util.List;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public class ProgramForm {

        @NotNull
        private Long packageId;

        @NotNull(message = Message.NOT_NULL)
        @Valid
        private List<ProductPackageProgramForm> productPackageProgramForms;
    }
