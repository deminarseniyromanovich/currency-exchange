package by.arseniydemin.currencyexchange.controller;

import by.arseniydemin.currencyexchange.model.Exchange;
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
import java.util.Enumeration;

@WebServlet("/exchange")
public class ExchangeServlet extends HttpServlet {

    private final ExchangeRatesService exchangeRatesService = new ExchangeRatesService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter writer = resp.getWriter();

        String from = req.getParameter("from");
        String to = req.getParameter("to");
        String stringAmount = req.getParameter("amount");
        if (stringAmount == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writer.println("{\"error\": \"Missing parameter 'amount'\"}");
            return;
        }
        int amount = Integer.parseInt(stringAmount);

        if (from == null || to == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writer.println("{\"error\": \"Missing parameters\"}");
        } else {
            try {
                Exchange exchange = exchangeRatesService.exchange(from, to, amount);
                if (exchange != null) {
                    resp.setStatus(HttpServletResponse.SC_OK);
                    writer.println(gson.toJson(exchange));
                } else {
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    writer.println("{\"message\": \"Валюта не найдена\"}");
                }
            } catch (SQLException | ClassNotFoundException e) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                writer.println("{\"message\": \"Валюта не найдена\"}");
            }
        }
    }
}

