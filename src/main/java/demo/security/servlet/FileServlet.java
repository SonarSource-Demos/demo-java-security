package demo.security.servlet;

import demo.security.util.Utils;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/files")
public class FileServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            if (request.getUserPrincipal() == null) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            } else {
                String data = request.getParameter("data");
                Utils.deleteFile(data);
            }
        } catch (IllegalArgumentException e) {
            sendBadRequest(response);
        } catch (IOException e) {
            log("Failed to process file deletion request", e);
        }
    }

    private void sendBadRequest(HttpServletResponse response) {
        try {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (IOException e) {
            log("Failed to send bad request response", e);
        }
    }
}
