package by.arseniydemin.currencyexchange.repository;

import by.arseniydemin.currencyexchange.model.Currency;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CurrenciesRepository {

    private Connection getConnection() throws SQLException, ClassNotFoundException {
        Class.forName("org.sqlite.JDBC");
        Connection connection = DriverManager.getConnection("jdbc:sqlite:currency_exchange.db");

        // ДОБАВЬ ЭТОТ КУСОК ↓ (создание таблиц если их нет)
        try (Statement stmt = connection.createStatement()) {
            // Создать таблицы
            stmt.execute("CREATE TABLE IF NOT EXISTS currencies (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "code TEXT NOT NULL UNIQUE," +
                    "full_name TEXT NOT NULL," +
                    "sign TEXT NOT NULL)");

            stmt.execute("CREATE TABLE IF NOT EXISTS exchange_rates (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "base_currency_id INTEGER NOT NULL," +
                    "target_currency_id INTEGER NOT NULL," +
                    "rate REAL NOT NULL," +
                    "FOREIGN KEY (base_currency_id) REFERENCES currencies(id)," +
                    "FOREIGN KEY (target_currency_id) REFERENCES currencies(id)," +
                    "UNIQUE(base_currency_id, target_currency_id))");

            // Проверить пустая ли БД
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM currencies");
            if (rs.next() && rs.getInt(1) == 0) {
                // Добавить твои тестовые данные
                stmt.execute("INSERT INTO currencies (code, full_name, sign) VALUES " +
                        "('USD', 'US Dollar', '$')," +
                        "('EUR', 'Euro', '€')," +
                        "('RUB', 'Russian Ruble', 'RUB')," +
                        "('GBP', 'British Pound', '£')," +
                        "('JPY', 'Japanese Yen', '¥')");

                stmt.execute("INSERT INTO exchange_rates (base_currency_id, target_currency_id, rate) VALUES " +
                        "(1, 2, 0.940000)," +
                        "(1, 3, 91.500000)," +
                        "(2, 3, 97.340000)," +
                        "(1, 4, 0.790000)," +
                        "(1, 5, 148.000000)");
            }
        }

        return connection;
    }

    public List<Currency> currencies() throws ClassNotFoundException, SQLException {
        Connection connection = getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT * FROM currencies;");
        ResultSet resultSet = preparedStatement.executeQuery();

        List<Currency> currencies = new ArrayList<>();
        while (resultSet.next()) {
            currencies.add(new Currency(
                    resultSet.getInt("id"),
                    resultSet.getString("code"),
                    resultSet.getString("full_name"),
                    resultSet.getString("sign")
            ));
        }
        return currencies;
    }

    public Currency currencyByCode(String code) throws SQLException, ClassNotFoundException {
        Connection connection = getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT * FROM currencies WHERE code=?;");
        preparedStatement.setString(1, code);
        ResultSet resultSet = preparedStatement.executeQuery();

        Currency currency = null;
        while (resultSet.next()) {
            currency = new Currency(
                    resultSet.getInt("id"),
                    resultSet.getString("code"),
                    resultSet.getString("full_name"),
                    resultSet.getString("sign")
            );
        }
        return currency;
    }

    public void addCurrency(Currency currency) throws SQLException, ClassNotFoundException {
        Connection connection = getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO currencies (code, full_name, sign) values (?, ?, ?);");
        preparedStatement.setString(1, currency.getCode());
        preparedStatement.setString(2, currency.getFull_name());
        preparedStatement.setString(3, currency.getSign());
        preparedStatement.executeUpdate();
    }

    public Currency currencyByID(int id) throws SQLException, ClassNotFoundException {
        Connection connection = getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT * FROM currencies WHERE id=?;");
        preparedStatement.setInt(1, id);
        ResultSet resultSet = preparedStatement.executeQuery();

        Currency currency = null;
        while (resultSet.next()) {
            currency = new Currency(
                    resultSet.getInt("id"),
                    resultSet.getString("code"),
                    resultSet.getString("full_name"),
                    resultSet.getString("sign")
            );
        }
        return currency;
    }


}
