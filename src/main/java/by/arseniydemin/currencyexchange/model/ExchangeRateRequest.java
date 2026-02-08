package by.arseniydemin.currencyexchange.model;

import java.util.Objects;

public class ExchangeRateRequest {
    private int id;
    private int base_currency_id;
    private int target_currency_id;
    private double rate;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBase_currency_id() {
        return base_currency_id;
    }

    public void setBase_currency_id(int base_currency_id) {
        this.base_currency_id = base_currency_id;
    }

    public int getTarget_currency_id() {
        return target_currency_id;
    }

    public void setTarget_currency_id(int target_currency_id) {
        this.target_currency_id = target_currency_id;
    }

    public double getRate() {
        return rate;
    }

    public void setRate(double rate) {
        this.rate = rate;
    }

    public ExchangeRateRequest(int id, int base_currency_id, int target_currency_id, double rate) {
        this.id = id;
        this.base_currency_id = base_currency_id;
        this.target_currency_id = target_currency_id;
        this.rate = rate;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ExchangeRateRequest that = (ExchangeRateRequest) o;
        return id == that.id && base_currency_id == that.base_currency_id && target_currency_id == that.target_currency_id && rate == that.rate;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, base_currency_id, target_currency_id, rate);
    }
}
