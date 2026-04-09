package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.database.CreateMagiclinkDao;
import it.unipd.dei.webapp.database.LoginDAO;
import it.unipd.dei.webapp.database.SearchUserByEmailDAO;
import it.unipd.dei.webapp.resource.AppUser;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.utils.EmailSender;
import it.unipd.dei.webapp.utils.TokenGenerator;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;


public class PasswordlessLoginServlet extends AbstractDatabaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        boolean loggedIn = (session != null && session.getAttribute("AppUser") != null);

        if (loggedIn) {
            response.sendRedirect(request.getContextPath() + "/auth/auth.jsp");
            return;
        }

        request.getRequestDispatcher("/WEB-INF/views/passwordless-login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());

        LOGGER.info("Login user.");

        try {
            String email = req.getParameter("email");

            AppUser retrievedUser = new SearchUserByEmailDAO(getConnection(), email).access().getOutputParam();
            LOGGER.info("Received: %s!", retrievedUser);

            if (retrievedUser != null) {
                //TODO: send email with magic link
                String token = new CreateMagiclinkDao(getConnection(), retrievedUser.getId()).access().getOutputParam();
                String link = "http://localhost:8080/magic/" + token;

                EmailSender.sendEmail(retrievedUser.getEmail(), "Your Magic Login Link", "Click here to login: %s".formatted(link));

            }
            req.setAttribute("message", new Message("Se esiste un account legato alla mail inserita riceverai un link per accedere senza password", "E200", ""));
            req.getRequestDispatcher("/WEB-INF/views/passwordless-login.jsp").forward(req, res);
        } catch (SQLException e) {
            LOGGER.error("Unable to send magin link to user.", e);
            req.setAttribute("message", new Message("An error occurred while accessing the database.", "E500", e.getMessage()));
//            req.getRequestDispatcher("/login.jsp").forward(req, res);
            req.getRequestDispatcher("/WEB-INF/views/passwordless-login.jsp").forward(req, res);
        } catch (Exception e) {
            throw new RuntimeException(e);
            //todo handle exception
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeResource();
        }
    }
}
