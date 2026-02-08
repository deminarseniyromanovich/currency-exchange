package by.arseniydemin.currencyexchange.repository;

import by.arseniydemin.currencyexchange.model.Currency;
import by.arseniydemin.currencyexchange.model.Exchange;
import by.arseniydemin.currencyexchange.model.ExchangeRate;
import by.arseniydemin.currencyexchange.model.ExchangeRateRequest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExchangeRatesRepository {

    private final CurrenciesRepository currenciesRepository = new CurrenciesRepository();

    private Connection getConnection() throws SQLException, ClassNotFoundException {
        Class.forName("org.sqlite.JDBC");
        Connection connection = DriverManager.getConnection("jdbc:sqlite:currency_exchange.db");

        // ТОЧНО ТАКОЙ ЖЕ КУСОК КАК В CurrenciesRepository ↓
        try (Statement stmt = connection.createStatement()) {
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

            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM currencies");
            if (rs.next() && rs.getInt(1) == 0) {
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

    public List<ExchangeRate> exchangeRates() throws SQLException, ClassNotFoundException {
        Connection connection = getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT * FROM exchange_rates;");
        ResultSet resultSet = preparedStatement.executeQuery();

        List<ExchangeRateRequest> exchangeRateRequest = new ArrayList<>();
        while (resultSet.next()) {
            exchangeRateRequest.add(new ExchangeRateRequest(
                    resultSet.getInt("id"),
                    resultSet.getInt("base_currency_id"),
                    resultSet.getInt("target_currency_id"),
                    resultSet.getDouble("rate")
            ));
        }

        List<ExchangeRate> exchangeRates = new ArrayList<>();
        for (ExchangeRateRequest exchangeRateRequest1: exchangeRateRequest) {
            exchangeRates.add(new ExchangeRate(exchangeRateRequest1));
        }

        return exchangeRates;
    }

    public ExchangeRate exchangeRateByCodes(String first_code, String second_code) throws SQLException, ClassNotFoundException {
        Connection connection = getConnection();
        //USDRUB
        //USD
        Currency base_currency = currenciesRepository.currencyByCode(first_code);
        //RUB
        Currency target_currency = currenciesRepository.currencyByCode(second_code);

        PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT * FROM exchange_rates WHERE base_currency_id=? AND target_currency_id=?;");
        preparedStatement.setInt(1, base_currency.getId());
        preparedStatement.setInt(2, target_currency.getId());

        //получили строку из таблицы:
        // id | base_currency_id | target_currency_id |   rate
        //----+------------------+--------------------+-----------
        //  1 |                2 |                  3 | 76.910000 <- вот эту
        ResultSet resultSet = preparedStatement.executeQuery();

        //засунули результат в объект
        ExchangeRateRequest exchangeRateRequest = null;
        while (resultSet.next()) {
             exchangeRateRequest = new ExchangeRateRequest(
                    resultSet.getInt("id"),
                    resultSet.getInt("base_currency_id"),
                    resultSet.getInt("target_currency_id"),
                    resultSet.getDouble("rate")
            );
        }

        if (exchangeRateRequest == null) {
            return null;
        }
        //возвращаем
        return new ExchangeRate(exchangeRateRequest);
    }
}