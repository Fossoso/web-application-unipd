package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * A base Servlet providing smart, standardized routing capabilities.
 * It handles the opening and closing of DB connections for REST resources.
 */
public abstract class AbstractRestRouterServlet extends AbstractDatabaseServlet {

    protected static final String JSON_UTF_8_MEDIA_TYPE = "application/json; charset=utf-8";

    @Override
    protected final void service(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String pathInfo = req.getPathInfo() == null ? "/" : req.getPathInfo();
        String method = req.getMethod();

        try {
            boolean handled = dispatch(req, res, method, pathInfo);

            if (!handled) {
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                res.setContentType(JSON_UTF_8_MEDIA_TYPE);
                new Message("Endpoint not found", "E404", method + " " + req.getRequestURI() + " does not exist.").toJSON(res.getOutputStream());
            }
        } catch (Throwable t) {
            LOGGER.error("Unhandled critical error in Router.", t);
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            res.setContentType(JSON_UTF_8_MEDIA_TYPE);
            new Message("Critical Error", "E500", "A critical error occurred.").toJSON(res.getOutputStream());
        }
    }

    /**
     * Implemented in child servlets (e.g., MovieRestServlet) to map endpoints to resources.
     * * @return true if the request was handled by a RestResource, false otherwise.
     */
    protected abstract boolean dispatch(HttpServletRequest req, HttpServletResponse res, String method, String pathInfo) throws Exception;
}