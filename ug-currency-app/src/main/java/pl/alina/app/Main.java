package pl.alina.app;

import pl.alina.app.model.ComputerPurchase;
import pl.alina.app.model.ExchangeRateResult;
import pl.alina.app.repository.ComputerPurchaseRepository;
import pl.alina.app.service.CurrencyConversionService;
import pl.alina.app.service.NbpExchangeRateService;
import pl.alina.app.service.XmlExportService;
import pl.alina.app.util.ConsolePrinter;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        List<ComputerPurchase> purchases = prepareInputData();
        NbpExchangeRateService nbpService = new NbpExchangeRateService();
        CurrencyConversionService conversionService = new CurrencyConversionService();
        XmlExportService xmlExportService = new XmlExportService();

        try (ComputerPurchaseRepository repository = new ComputerPurchaseRepository("jdbc:sqlite:computers.db")) {
            for (ComputerPurchase purchase : purchases) {
                ExchangeRateResult rateResult = nbpService.getUsdRateForDateOrPreviousBusinessDay(purchase.getBookingDate());
                conversionService.convertUsdToPln(purchase, rateResult);
                repository.save(purchase);

                System.out.printf("Przeliczono: %s | data księgowania: %s | kurs NBP z dnia: %s | USD: %.2f | PLN: %.2f%n",
                        purchase.getName(),
                        purchase.getBookingDate(),
                        rateResult.rateDate(),
                        purchase.getCostUsd().doubleValue(),
                        purchase.getCostPln().doubleValue());
            }

            xmlExportService.exportInvoice(purchases, Path.of("faktura.xml"));
            System.out.println("\nDane zostały zapisane do bazy SQLite (computers.db) oraz do pliku XML (faktura.xml).");

            ConsolePrinter.printPurchases("Wszystkie komputery posortowane po nazwie", repository.findAll("name"));
            ConsolePrinter.printPurchases("Wszystkie komputery posortowane po dacie", repository.findAll("date"));
            ConsolePrinter.printPurchases("Wyszukiwanie po fragmencie nazwy: 'top'", repository.findByNameFragment("top", "name"));
            ConsolePrinter.printPurchases("Wyszukiwanie po dacie: 2026-01-19", repository.findByBookingDate(LocalDate.of(2026, 1, 19), "date"));

        } catch (Exception e) {
            System.err.println("Wystąpił błąd podczas uruchamiania aplikacji: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static List<ComputerPurchase> prepareInputData() {
        List<ComputerPurchase> purchases = new ArrayList<>();
        purchases.add(new ComputerPurchase("ACER Aspire", LocalDate.of(2026, 1, 5), BigDecimal.valueOf(345)));
        purchases.add(new ComputerPurchase("DELL Latitude", LocalDate.of(2026, 1, 11), BigDecimal.valueOf(543)));
        purchases.add(new ComputerPurchase("HP Victus", LocalDate.of(2026, 1, 19), BigDecimal.valueOf(346)));
        return purchases;
    }
}
