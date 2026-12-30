
package com.nestu.controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

@WebServlet("/manage-account")

@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,
    maxFileSize = 5 * 1024 * 1024,
    maxRequestSize = 10 * 1024 * 1024
)

public class ManageAccountServlet extends HttpServlet {

    // Display Manage Account Page
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Check user session
        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("username") == null) {

            response.sendRedirect(
                request.getContextPath() + "/login"
            );

            return;
        }

        // Retrieve username from session
        String username = (String) session.getAttribute("username");

        // Retrieve user information
        // Database connection will be implemented using UserDAO.

        request.setAttribute("username", username);

        request.getRequestDispatcher(
            "/WEB-INF/views/account/manage_account.jsp"
        ).forward(request, response);
    }


    // Update Manage Account Information
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        // Check user session
        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("username") == null) {

            response.sendRedirect(
                request.getContextPath() + "/login"
            );

            return;
        }

        // Get username from session
        String username = (String) session.getAttribute("username");

        // Retrieve form information
        request.setCharacterEncoding("UTF-8");

        String fullname = request.getParameter("fullname");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");

        // Retrieve uploaded profile photo
        Part profilePhoto = request.getPart("profile_photo");


        // Validate required fields
        if (fullname == null || fullname.trim().isEmpty() ||
            email == null || email.trim().isEmpty() ||
            phone == null || phone.trim().isEmpty()) {

            request.setAttribute(
                "errorMessage",
                "Please complete all required fields."
            );

            request.getRequestDispatcher(
                "/WEB-INF/views/account/manage_account.jsp"
            ).forward(request, response);

            return;
        }


        // Process profile photo
        if (profilePhoto != null &&
            profilePhoto.getSize() > 0) {

            String contentType = profilePhoto.getContentType();

            if (contentType == null ||
                !contentType.startsWith("image/")) {

                request.setAttribute(
                    "errorMessage",
                    "Please upload a valid image file."
                );

                request.getRequestDispatcher(
                    "/WEB-INF/views/account/manage_account.jsp"
                ).forward(request, response);

                return;
            }
        }


        // Account update processing
        // Database update will be implemented using UserDAO.

        request.setAttribute(
            "successMessage",
            "Account information validation successful. Database update is pending."
        );

        request.setAttribute("fullname", fullname);
        request.setAttribute("username", username);
        request.setAttribute("email", email);
        request.setAttribute("phone", phone);

        request.getRequestDispatcher(
            "/WEB-INF/views/account/manage_account.jsp"
        ).forward(request, response);

    }
}