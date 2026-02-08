package by.arseniydemin.currencyexchange.model;

import java.util.Objects;

public class Exchange {
    private Currency base_currency;
    private Currency target_currency;
    private double rate;
    private double amount;
    private double convertedAmount;

    public Exchange(Currency base_currency, Currency target_currency, double rate, double amount, double convertedAmount) {
        this.base_currency = base_currency;
        this.target_currency = target_currency;
        this.rate = rate;
        this.amount = amount;
        this.convertedAmount = convertedAmount;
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

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public double getConvertedAmount() {
        return convertedAmount;
    }

    public void setConvertedAmount(double convertedAmount) {
        this.convertedAmount = convertedAmount;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Exchange exchange = (Exchange) o;
        return Double.compare(rate, exchange.rate) == 0 && Double.compare(amount, exchange.amount) == 0 && Double.compare(convertedAmount, exchange.convertedAmount) == 0 && Objects.equals(base_currency, exchange.base_currency) && Objects.equals(target_currency, exchange.target_currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(base_currency, target_currency, rate, amount, convertedAmount);
    }
}
