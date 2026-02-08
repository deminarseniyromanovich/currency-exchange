package by.arseniydemin.currencyexchange.service;

import by.arseniydemin.currencyexchange.model.Currency;
import by.arseniydemin.currencyexchange.model.Exchange;
import by.arseniydemin.currencyexchange.model.ExchangeRate;
import by.arseniydemin.currencyexchange.model.ExchangeRateRequest;
import by.arseniydemin.currencyexchange.repository.CurrenciesRepository;
import by.arseniydemin.currencyexchange.repository.ExchangeRatesRepository;

import java.sql.SQLException;
import java.util.List;

public class ExchangeRatesService {

    private final ExchangeRatesRepository exchangeRatesRepository = new ExchangeRatesRepository();
    private final CurrenciesRepository currenciesRepository = new CurrenciesRepository();

    public List<ExchangeRate> exchangeRates() throws SQLException, ClassNotFoundException {
        return exchangeRatesRepository.exchangeRates();
    }

    public ExchangeRate exchangeRateByCodes(String first_code, String second_code) throws SQLException, ClassNotFoundException {
        return exchangeRatesRepository.exchangeRateByCodes(first_code, second_code);
    }

    public Exchange exchange(String first_code, String second_code, int amount) throws SQLException, ClassNotFoundException {
        Currency currency1 = currenciesRepository.currencyByCode(first_code);
        Currency currency2 = currenciesRepository.currencyByCode(second_code);

        //если валют в таблице нет, то возвращаем null
        if (currency1 == null || currency2 == null) {
            return null;
        }
        //иначе продолжаем

        //прямой курс
        ExchangeRate exchangeRate = exchangeRatesRepository.exchangeRateByCodes(currency1.getCode(), currency2.getCode());

        if (exchangeRate != null) {
            return new Exchange(
                    currency1,
                    currency2,
                    exchangeRate.getRate(),
                    amount,
                    exchangeRate.getRate() * amount
            );
        }

        //обратный курс
        ExchangeRate exchangeRate2 = exchangeRatesRepository.exchangeRateByCodes(currency2.getCode(), currency1.getCode());

        if (exchangeRate2 != null) {
            return new Exchange(
                    currency2,
                    currency1,
                    1 / exchangeRate2.getRate(),
                    amount,
                    amount / exchangeRate2.getRate()
            );
        }

        // 3. Попробовать через USD
        String usdCode = "USD";

        // Ищем USD->A или A->USD
        ExchangeRate usdToFirst = exchangeRatesRepository.exchangeRateByCodes(usdCode, first_code);
        ExchangeRate firstToUsd = exchangeRatesRepository.exchangeRateByCodes(first_code, usdCode);

        // Ищем USD->B или B->USD
        ExchangeRate usdToSecond = exchangeRatesRepository.exchangeRateByCodes(usdCode, second_code);
        ExchangeRate secondToUsd = exchangeRatesRepository.exchangeRateByCodes(second_code, usdCode);

        // Случай 1: USD->A и USD->B
        if (usdToFirst != null && usdToSecond != null) {
            // A = USD * rate1, B = USD * rate2
            // Значит A->B = rate2 / rate1
            double rate = usdToSecond.getRate() / usdToFirst.getRate();
            return new Exchange(currency1, currency2, rate, amount, amount * rate);
        }

        // Случай 2: A->USD и B->USD
        if (firstToUsd != null && secondToUsd != null) {
            // USD = A / rate1, USD = B / rate2
            // Значит A->B = rate1 / rate2
            double rate = firstToUsd.getRate() / secondToUsd.getRate();
            return new Exchange(currency1, currency2, rate, amount, amount * rate);
        }

        // Случай 3: USD->A и B->USD
        if (usdToFirst != null && secondToUsd != null) {
            // A = USD * rate1, USD = B * rate2
            // Значит A->B = 1 / (rate1 * rate2)
            double rate = 1.0 / (usdToFirst.getRate() * secondToUsd.getRate());
            return new Exchange(currency1, currency2, rate, amount, amount * rate);
        }

        // Случай 4: A->USD и USD->B
        if (firstToUsd != null && usdToSecond != null) {
            // USD = A / rate1, B = USD * rate2
            // Значит A->B = rate2 / rate1
            double rate = usdToSecond.getRate() / firstToUsd.getRate();
            return new Exchange(currency1, currency2, rate, amount, amount * rate);
        }

        // Ничего не нашли
        return null;

    }
}
