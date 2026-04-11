package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.database.RentDAO;
import it.unipd.dei.webapp.database.RentExpirationDAO;
import it.unipd.dei.webapp.database.SearchMovieByIdDAO;
import it.unipd.dei.webapp.database.TransactionDAO;
import it.unipd.dei.webapp.resource.AppUser;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.resource.Movie;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

public class PaymentServlet extends AbstractDatabaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());

        // check the authentication
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("AppUser") == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        try {
            String movieId = req.getParameter("movieId");
            Movie movie = new SearchMovieByIdDAO(getConnection(), Integer.parseInt(movieId)).access().getOutputParam();
            String total = req.getParameter("total");
            String days = req.getParameter("days");

            if (movieId == null || total == null) {
                req.setAttribute("message", new Message("Invalid payment request.", "E400", null));
                req.getRequestDispatcher("/WEB-INF/views/payment.jsp").forward(req, res);
                return;
            }
            req.setAttribute("movie", movie);
            req.setAttribute("total", total);
            req.setAttribute("days", days);
            req.getRequestDispatcher("/WEB-INF/views/payment.jsp").forward(req, res);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


        LogContext.removeIPAddress();
        LogContext.removeResource();
    }


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("AppUser") == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        try {
            AppUser loggedUser = (AppUser) session.getAttribute("AppUser");
            int userId = loggedUser.getId();
            int movieId = Integer.parseInt(req.getParameter("movieId"));
            int days = Integer.parseInt(req.getParameter("days"));
            double total = Double.parseDouble(req.getParameter("total"));

            // insert in 'rent' table
            int rentId = new RentDAO(getConnection(), userId, movieId).access().getOutputParam();

            //insert in 'rent_expiration' table
            int rentExpirationId = new RentExpirationDAO(getConnection(), rentId, days).access().getOutputParam();

            //insert into 'transaction' table
            new TransactionDAO(getConnection(), rentExpirationId, total, "rent").access();

            res.sendRedirect(req.getContextPath() + "/auth/movie?id=" + movieId);

        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("Unable to process payment.", e);
            req.setAttribute("message", new Message("An error occurred while processing payment .", "E500", e.getMessage()));
            req.getRequestDispatcher("/WEB-INF/views/payment.jsp").forward(req, res);

        } finally {
            LogContext.removeIPAddress();
            LogContext.removeResource();
        }
    }

}