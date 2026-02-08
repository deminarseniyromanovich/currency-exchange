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

@WebServlet("/currency/*")
public class CurrencyServlet extends HttpServlet {

    private final CurrenciesService currenciesService = new CurrenciesService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter writer = resp.getWriter();

        String pathInfo = req.getPathInfo();

        if (pathInfo == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writer.println("{\"error\": \"Missing currency code\"}");
        } else {
            try {
                Currency currency = currenciesService.currencyByCode(pathInfo.toUpperCase().substring(1));
                if (currency == null) {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    writer.println("{\"error\": \"Not found currency by code\"}");
                } else {
                    resp.setStatus(HttpServletResponse.SC_OK);
                    writer.println(gson.toJson(currency));
                }
            } catch (SQLException | ClassNotFoundException e) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                writer.println("{\"error\": \"Database error\"}");
            }
        }
    }
}
