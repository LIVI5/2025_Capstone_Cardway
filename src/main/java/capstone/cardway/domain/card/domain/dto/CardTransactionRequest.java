package capstone.cardway.domain.card.domain.dto;

import org.antlr.v4.runtime.misc.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record CardTransactionRequest(
        @NotNull
        @DateTimeFormat(pattern = "yyyy-MM-dd")
        LocalDate startDate,

        @NotNull
        @DateTimeFormat(pattern = "yyyy-MM-dd")
        LocalDate endDate) {
}
