
package com.nestu.controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/reset-password")
public class ResetPasswordServlet extends HttpServlet {

    // Display Reset Password Page
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Check whether user is logged in
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("username") == null) {

            response.sendRedirect(
                request.getContextPath() + "/login"
            );

            return;
        }

        request.getRequestDispatcher(
            "/WEB-INF/views/account/reset_password.jsp"
        ).forward(request, response);
    }


    // Process Reset Password Form
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        // Check whether user is logged in
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("username") == null) {

            response.sendRedirect(
                request.getContextPath() + "/login"
            );

            return;
        }

        // Get password values from JSP form
        String newPassword = request.getParameter("new_password");

        String confirmPassword = request.getParameter("confirm_password");


        // Check empty fields
        if (newPassword == null || confirmPassword == null ||
            newPassword.trim().isEmpty() ||
            confirmPassword.trim().isEmpty()) {

            request.setAttribute(
                "errorMessage",
                "Please fill in all password fields."
            );

            request.getRequestDispatcher(
                "/WEB-INF/views/account/reset_password.jsp"
            ).forward(request, response);

            return;
        }


        // Check whether passwords match
        if (!newPassword.equals(confirmPassword)) {

            request.setAttribute(
                "errorMessage",
                "Passwords do not match. Please try again."
            );

            request.getRequestDispatcher(
                "/WEB-INF/views/account/reset_password.jsp"
            ).forward(request, response);

            return;
        }


        // Password validation
        if (newPassword.length() < 8) {

            request.setAttribute(
                "errorMessage",
                "Password must contain at least 8 characters."
            );

            request.getRequestDispatcher(
                "/WEB-INF/views/account/reset_password.jsp"
            ).forward(request, response);

            return;
        }


        // Password reset processing
        // Database update will be implemented using UserDAO.

        request.setAttribute(
            "successMessage",
            "Password validation successful. Database update is pending."
        );

        request.getRequestDispatcher(
            "/WEB-INF/views/account/reset_password.jsp"
        ).forward(request, response);

    }
}