package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.database.InsertRentDAO;
import it.unipd.dei.webapp.database.InsertRentExpirationDAO;
import it.unipd.dei.webapp.database.SearchMovieByIdDAO;
import it.unipd.dei.webapp.database.InsertTransactionDAO;
import it.unipd.dei.webapp.resource.AppUser;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.resource.MovieDetails;
import it.unipd.dei.webapp.utils.EmailSender;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

public class PaymentServlet extends AbstractDatabaseServlet {

    /**
     * Displays the payment pages.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @throws ServletException if any error occurs.
     * @throws IOException      if any error occurs.
     */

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
            String movieIdStr = req.getParameter("movieId");
            String daysStr = req.getParameter("days");

            if (movieIdStr == null || daysStr == null || movieIdStr.isBlank() || daysStr.isBlank()) {
                req.setAttribute("message", new Message("Invalid payment request. Missing movie or days.", "E400", null));
                req.getRequestDispatcher("/WEB-INF/views/payment.jsp").forward(req, res);
                return;
            }

            int movieId = Integer.parseInt(movieIdStr);
            int days = Integer.parseInt(daysStr);

            // fetch the movie to get the actual base price
            MovieDetails movieDetails = new SearchMovieByIdDAO(getConnection(), movieId).access().getOutputParam();

            if (movieDetails == null) {
                req.setAttribute("message", new Message("Movie not found.", "E404", null));
                req.getRequestDispatcher("/WEB-INF/views/payment.jsp").forward(req, res);
                return;
            }

            // do a secure, server-side calculation of the price to be payed
            double realTotal = movieDetails.getMovie().getBasePriceEur() * days;

            req.setAttribute("movieDetails", movieDetails);
            req.setAttribute("total", realTotal);
            req.setAttribute("days", days);
            req.getRequestDispatcher("/WEB-INF/views/payment.jsp").forward(req, res);

        } catch (NumberFormatException e) {
            req.setAttribute("message", new Message("Invalid number format provided.", "E400", e.getMessage()));
            req.getRequestDispatcher("/WEB-INF/views/payment.jsp").forward(req, res);

        } catch (SQLException e) {
            throw new RuntimeException(e);

        } finally {
            LogContext.removeIPAddress();
            LogContext.removeResource();
        }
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

            // compute the real total price server-side (avoid security issues)
            MovieDetails movieDetails = new SearchMovieByIdDAO(getConnection(), movieId).access().getOutputParam();
            double serverCalculatedTotal = movieDetails.getMovie().getBasePriceEur() * days;

            // insert in 'rent', 'rent_expiration' and 'transaction' table
            int rentId = new InsertRentDAO(getConnection(), userId, movieId).access().getOutputParam();
            int rentExpirationId = new InsertRentExpirationDAO(getConnection(), rentId, days).access().getOutputParam();
            new InsertTransactionDAO(getConnection(), rentExpirationId, serverCalculatedTotal, "rent").access();

            // send the email to the user as confirmation of its rent
            //EmailSender.sendEmail(loggedUser.getEmail(), "New rental in WISE!", "Thank for your new rent!");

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