package pl.alina.app.service;

import pl.alina.app.model.ComputerPurchase;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class XmlExportService {

    public void exportInvoice(List<ComputerPurchase> purchases, Path outputPath) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(outputPath)) {
            writer.write("<faktura>\n");
            for (ComputerPurchase purchase : purchases) {
                writer.write("  <komputer>\n");
                writer.write("    <nazwa>" + escapeXml(purchase.getName()) + "</nazwa>\n");
                writer.write("    <data_ksiegowania>" + purchase.getBookingDate() + "</data_ksiegowania>\n");
                writer.write("    <koszt_USD>" + purchase.getCostUsd() + "</koszt_USD>\n");
                writer.write("    <koszt_PLN>" + purchase.getCostPln() + "</koszt_PLN>\n");
                writer.write("  </komputer>\n");
            }
            writer.write("</faktura>\n");
        }
    }

    private String escapeXml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
