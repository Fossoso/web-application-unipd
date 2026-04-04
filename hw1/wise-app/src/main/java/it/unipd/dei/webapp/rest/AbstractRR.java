package it.unipd.dei.webapp.rest;

import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.sql.Connection;

/**
 * Strictly manages the lifecycle of a single REST operation.
 */
public abstract class AbstractRR implements RestResource {

    protected static final Logger LOGGER = LogManager.getLogger(AbstractRR.class);
    protected static final String JSON_UTF_8_MEDIA_TYPE = "application/json; charset=utf-8";

    protected final HttpServletRequest req;
    protected final HttpServletResponse res;
    protected final Connection con;

    public AbstractRR(final HttpServletRequest req, final HttpServletResponse res, final Connection con) {
        this.req = req;
        this.res = res;
        this.con = con;
    }

    @Override
    public final void serve() throws IOException {
        try {
            if (!checkMethodMediaType(req, res)) {
                return; // Errors are handled inside checkMethodMediaType
            }
            // Always force the correct charset and content type in the response
            res.setContentType(JSON_UTF_8_MEDIA_TYPE);
            doServe();
        } catch (Exception t) {
            LOGGER.error("Unexpected error while processing REST request.", t);
            sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "E500", "Internal server error: " + t.getMessage());
        }
    }

    /**
     * Performs the actual logic needed for serving the REST request.
     */
    protected abstract void doServe() throws Exception;

    /**
     * A clean utility method to send formatted JSON error messages.
     */
    protected void sendError(int statusCode, String errorCode, String details) throws IOException {
        res.setStatus(statusCode);
        Message m = new Message("API Error", errorCode, details);
        m.toJSON(res.getOutputStream());
    }

    /**
     * Validates the HTTP method and media types.
     */
    protected boolean checkMethodMediaType(final HttpServletRequest req, final HttpServletResponse res) throws IOException {
        final String accept = req.getHeader("Accept");

        if (accept != null && !accept.contains("application/json") && !accept.equals("*/*")) {
            sendError(HttpServletResponse.SC_NOT_ACCEPTABLE, "E406", "Unsupported media type requested. Requires application/json.");
            return false;
        }

        final String method = req.getMethod();
        if ("POST".equals(method) || "PUT".equals(method)) {
            final String contentType = req.getHeader("Content-Type");
            if (contentType == null || !contentType.contains("application/json")) {
                sendError(HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE, "E415", "Content-Type must be application/json.");
                return false;
            }
        }
        return true;
    }
}