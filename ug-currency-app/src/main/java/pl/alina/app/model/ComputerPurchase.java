package pl.alina.app.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class ComputerPurchase {
    private final String name;
    private final LocalDate bookingDate;
    private final BigDecimal costUsd;
    private BigDecimal costPln;
    private BigDecimal exchangeRate;
    private LocalDate rateDate;

    public ComputerPurchase(String name, LocalDate bookingDate, BigDecimal costUsd) {
        this.name = name;
        this.bookingDate = bookingDate;
        this.costUsd = costUsd.setScale(2, RoundingMode.HALF_UP);
    }

    public String getName() {
        return name;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public BigDecimal getCostUsd() {
        return costUsd;
    }

    public BigDecimal getCostPln() {
        return costPln;
    }

    public void setCostPln(BigDecimal costPln) {
        this.costPln = costPln.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getExchangeRate() {
        return exchangeRate;
    }

    public void setExchangeRate(BigDecimal exchangeRate) {
        this.exchangeRate = exchangeRate.setScale(4, RoundingMode.HALF_UP);
    }

    public LocalDate getRateDate() {
        return rateDate;
    }

    public void setRateDate(LocalDate rateDate) {
        this.rateDate = rateDate;
    }
}
