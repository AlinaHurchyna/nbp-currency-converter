package pl.alina.app.repository;

import pl.alina.app.model.ComputerPurchase;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ComputerPurchaseRepository implements AutoCloseable {
    private final Connection connection;

    public ComputerPurchaseRepository(String jdbcUrl) throws SQLException {
        this.connection = DriverManager.getConnection(jdbcUrl);
        createTableIfNotExists();
    }

    private void createTableIfNotExists() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS computer_purchase (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nazwa TEXT NOT NULL,
                    data_ksiegowania TEXT NOT NULL,
                    koszt_USD REAL NOT NULL,
                    koszt_PLN REAL NOT NULL
                )
                """;
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    public void save(ComputerPurchase purchase) throws SQLException {
        String sql = "INSERT INTO computer_purchase(nazwa, data_ksiegowania, koszt_USD, koszt_PLN) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, purchase.getName());
            statement.setString(2, purchase.getBookingDate().toString());
            statement.setBigDecimal(3, purchase.getCostUsd());
            statement.setBigDecimal(4, purchase.getCostPln());
            statement.executeUpdate();
        }
    }

    public List<ComputerPurchase> findByNameFragment(String fragment, String sortBy) throws SQLException {
        String orderBy = resolveSortColumn(sortBy);
        String sql = "SELECT nazwa, data_ksiegowania, koszt_USD, koszt_PLN FROM computer_purchase WHERE LOWER(nazwa) LIKE LOWER(?) ORDER BY " + orderBy;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + fragment + "%");
            try (ResultSet rs = statement.executeQuery()) {
                return mapResults(rs);
            }
        }
    }

    public List<ComputerPurchase> findByBookingDate(LocalDate date, String sortBy) throws SQLException {
        String orderBy = resolveSortColumn(sortBy);
        String sql = "SELECT nazwa, data_ksiegowania, koszt_USD, koszt_PLN FROM computer_purchase WHERE data_ksiegowania = ? ORDER BY " + orderBy;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, date.toString());
            try (ResultSet rs = statement.executeQuery()) {
                return mapResults(rs);
            }
        }
    }

    public List<ComputerPurchase> findAll(String sortBy) throws SQLException {
        String orderBy = resolveSortColumn(sortBy);
        String sql = "SELECT nazwa, data_ksiegowania, koszt_USD, koszt_PLN FROM computer_purchase ORDER BY " + orderBy;
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            return mapResults(rs);
        }
    }

    private List<ComputerPurchase> mapResults(ResultSet rs) throws SQLException {
        List<ComputerPurchase> purchases = new ArrayList<>();
        while (rs.next()) {
            ComputerPurchase purchase = new ComputerPurchase(
                    rs.getString("nazwa"),
                    LocalDate.parse(rs.getString("data_ksiegowania")),
                    BigDecimal.valueOf(rs.getDouble("koszt_USD"))
            );
            purchase.setCostPln(BigDecimal.valueOf(rs.getDouble("koszt_PLN")));
            purchases.add(purchase);
        }
        return purchases;
    }

    private String resolveSortColumn(String sortBy) {
        if ("date".equalsIgnoreCase(sortBy) || "data".equalsIgnoreCase(sortBy)) {
            return "data_ksiegowania";
        }
        return "nazwa";
    }

    @Override
    public void close() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}
