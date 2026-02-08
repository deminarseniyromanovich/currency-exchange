package by.arseniydemin.currencyexchange.controller;

import by.arseniydemin.currencyexchange.model.ExchangeRate;
import by.arseniydemin.currencyexchange.service.ExchangeRatesService;
import com.google.gson.Gson;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/exchangeRates")
public class ExchangeRatesServlet extends HttpServlet {

    private final ExchangeRatesService exchangeRatesService = new ExchangeRatesService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter writer = resp.getWriter();

        try {
            List<ExchangeRate> exchangeRates = exchangeRatesService.exchangeRates();
            if (exchangeRates.isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                writer.println("{\"error\": \"Not found exchange rates\"}");
            } else {
                resp.setStatus(HttpServletResponse.SC_OK);
                writer.println(gson.toJson(exchangeRates));
            }
        } catch (SQLException | ClassNotFoundException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            writer.println("{\"error\": \"Database error\"}");
        }

    }
}
