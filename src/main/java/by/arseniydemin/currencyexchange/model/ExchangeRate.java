package by.arseniydemin.currencyexchange.model;

import by.arseniydemin.currencyexchange.repository.CurrenciesRepository;

import java.sql.SQLException;
import java.util.Objects;

public class ExchangeRate {
    private int id;
    private Currency base_currency;
    private Currency target_currency;
    private double rate;

    public ExchangeRate(ExchangeRateRequest exchangeRateRequest) throws SQLException, ClassNotFoundException {
        CurrenciesRepository currenciesRepository = new CurrenciesRepository();
        this.id = exchangeRateRequest.getId();
        this.base_currency = currenciesRepository.currencyByID(exchangeRateRequest.getBase_currency_id());
        this.target_currency = currenciesRepository.currencyByID(exchangeRateRequest.getTarget_currency_id());
        this.rate = exchangeRateRequest.getRate();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Currency getBase_currency() {
        return base_currency;
    }

    public void setBase_currency(Currency base_currency) {
        this.base_currency = base_currency;
    }

    public Currency getTarget_currency() {
        return target_currency;
    }

    public void setTarget_currency(Currency target_currency) {
        this.target_currency = target_currency;
    }

    public double getRate() {
        return rate;
    }

    public void setRate(double rate) {
        this.rate = rate;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ExchangeRate that = (ExchangeRate) o;
        return id == that.id && Double.compare(rate, that.rate) == 0 && Objects.equals(base_currency, that.base_currency) && Objects.equals(target_currency, that.target_currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, base_currency, target_currency, rate);
    }
}
