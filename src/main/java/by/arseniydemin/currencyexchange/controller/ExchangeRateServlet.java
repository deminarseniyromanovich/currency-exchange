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

@WebServlet("/exchangeRate/*")
public class ExchangeRateServlet extends HttpServlet {

    private final ExchangeRatesService exchangeRatesService = new ExchangeRatesService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter writer = resp.getWriter();

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.substring(1).length() > 6) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writer.println("{\"error\": \"Missing currency code\"}");
        } else {
            String first_code = pathInfo.substring(1, 4);
            String second_code = pathInfo.substring(4);

            try {
                ExchangeRate exchangeRate = exchangeRatesService.exchangeRateByCodes(first_code, second_code);
                writer.println(gson.toJson(exchangeRate));
            } catch (SQLException e) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                writer.println("{\"error\": \"Database error\"}");
            } catch (ClassNotFoundException e) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                writer.println("{\"error\": \"Database error2\"}");
            }
        }
    }
}
