package pl.alina.app.service;

import pl.alina.app.model.ComputerPurchase;
import pl.alina.app.model.ExchangeRateResult;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CurrencyConversionService {

    public void convertUsdToPln(ComputerPurchase purchase, ExchangeRateResult exchangeRateResult) {
        BigDecimal plnValue = purchase.getCostUsd()
                .multiply(exchangeRateResult.rate())
                .setScale(2, RoundingMode.HALF_UP);

        purchase.setExchangeRate(exchangeRateResult.rate());
        purchase.setRateDate(exchangeRateResult.rateDate());
        purchase.setCostPln(plnValue);
    }
}
