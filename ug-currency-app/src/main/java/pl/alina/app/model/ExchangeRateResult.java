package pl.alina.app.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExchangeRateResult(BigDecimal rate, LocalDate rateDate) {
}
