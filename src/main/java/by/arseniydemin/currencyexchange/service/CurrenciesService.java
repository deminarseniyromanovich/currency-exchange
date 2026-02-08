package by.arseniydemin.currencyexchange.service;

import by.arseniydemin.currencyexchange.model.Currency;
import by.arseniydemin.currencyexchange.repository.CurrenciesRepository;

import java.sql.SQLException;
import java.util.List;

public class CurrenciesService {

    private final CurrenciesRepository currenciesRepository = new CurrenciesRepository();

    public List<Currency> currencies() throws SQLException, ClassNotFoundException {
        return currenciesRepository.currencies();
    }

    public Currency currencyByCode(String code) throws SQLException, ClassNotFoundException {
        return currenciesRepository.currencyByCode(code);
    }

    public void addCurrency(Currency currency) throws SQLException, ClassNotFoundException {
        currenciesRepository.addCurrency(currency);
    }
}
