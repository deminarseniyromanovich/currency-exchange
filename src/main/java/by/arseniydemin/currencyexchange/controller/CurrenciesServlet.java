package by.arseniydemin.currencyexchange.controller;

import by.arseniydemin.currencyexchange.model.Currency;
import by.arseniydemin.currencyexchange.service.CurrenciesService;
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

@WebServlet("/currencies")
public class CurrenciesServlet extends HttpServlet {

    private final CurrenciesService currenciesService = new CurrenciesService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");

        PrintWriter writer = resp.getWriter();

        try {
            List<Currency> currencies = currenciesService.currencies();
            if (!currencies.isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_OK);
                writer.println(gson.toJson(currencies));
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                writer.println("{\"error\": \"Not found currencies\"}");
            }
        } catch (SQLException | ClassNotFoundException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            writer.println("{\"error\": \"Database error\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter writer = resp.getWriter();

        Currency currency = gson.fromJson(req.getReader(), Currency.class);
        try {
            currenciesService.addCurrency(currency);
            resp.setStatus(HttpServletResponse.SC_CREATED);
            writer.println(gson.toJson(currency));
        } catch (SQLException | ClassNotFoundException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            writer.println("{\"error\": \"Database error\"}");
        }
    }


}
