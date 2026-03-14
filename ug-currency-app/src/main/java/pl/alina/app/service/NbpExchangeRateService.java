package pl.alina.app.service;

import org.json.JSONArray;
import org.json.JSONObject;
import pl.alina.app.model.ExchangeRateResult;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

public class NbpExchangeRateService {
    private static final String BASE_URL = "https://api.nbp.pl/api/exchangerates/rates/A/USD/";
    private final HttpClient httpClient;

    public NbpExchangeRateService() {
        this.httpClient = HttpClient.newHttpClient();
    }

    public ExchangeRateResult getUsdRateForDateOrPreviousBusinessDay(LocalDate requestedDate)
            throws IOException, InterruptedException {
        LocalDate checkedDate = requestedDate;

        for (int i = 0; i < 10; i++) {
            ExchangeRateResult result = tryFetchRate(checkedDate);
            if (result != null) {
                return result;
            }
            checkedDate = checkedDate.minusDays(1);
        }

        throw new IllegalStateException("Could not find NBP USD rate for date " + requestedDate + " or previous days.");
    }

    private ExchangeRateResult tryFetchRate(LocalDate date) throws IOException, InterruptedException {
        String url = BASE_URL + URLEncoder.encode(date.toString(), StandardCharsets.UTF_8) + "/?format=json";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 404) {
            return null;
        }
        if (response.statusCode() != 200) {
            throw new IllegalStateException("NBP API error. HTTP status: " + response.statusCode());
        }

        JSONObject json = new JSONObject(response.body());
        JSONArray rates = json.getJSONArray("rates");
        JSONObject firstRate = rates.getJSONObject(0);
        BigDecimal rate = firstRate.getBigDecimal("mid");
        LocalDate effectiveDate = LocalDate.parse(firstRate.getString("effectiveDate"));
        return new ExchangeRateResult(rate, effectiveDate);
    }
}
