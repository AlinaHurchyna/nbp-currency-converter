package pl.alina.app.util;

import pl.alina.app.model.ComputerPurchase;

import java.util.List;

public class ConsolePrinter {

    public static void printPurchases(String header, List<ComputerPurchase> purchases) {
        System.out.println("\n==== " + header + " ====");
        if (purchases.isEmpty()) {
            System.out.println("Brak wyników.");
            return;
        }

        for (ComputerPurchase purchase : purchases) {
            System.out.printf("Nazwa: %-18s | Data księgowania: %s | Koszt USD: %7.2f | Koszt PLN: %8.2f%n",
                    purchase.getName(),
                    purchase.getBookingDate(),
                    purchase.getCostUsd().doubleValue(),
                    purchase.getCostPln().doubleValue());
        }
    }
}
