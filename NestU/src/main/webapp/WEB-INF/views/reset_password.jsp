
<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Manage Account</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>

<body>

    <!-- Main Form Container -->
    <div class="form-container">

        <h1 class="form-title">Manage My Account</h1>

        <!-- Error Message from Servlet -->
        <p class="error-message">${requestScope.errorMessage}</p>

        <!-- Success Message from Servlet -->
        <p class="success-message">${requestScope.successMessage}</p>

        <!-- Manage Account Form -->
        <form action="${pageContext.request.contextPath}/manage-account"
              method="post"
              enctype="multipart/form-data">

            <!-- Profile Photo -->
            <div class="profile-photo">

                <div class="photo-circle"></div>

                <label for="profile_photo">Profile Photo:</label>

                <input type="file"
                       id="profile_photo"
                       name="profile_photo"
                       accept="image/*">

            </div>

            <!-- Full Name -->
            <div class="form-group">
                <label for="fullname">Full Name:</label>

                <input type="text"
                       id="fullname"
                       name="fullname"
                       required>
            </div>

            <!-- Username -->
            <div class="form-group">
                <label for="username">Username:</label>

                <input type="text"
                       id="username"
                       name="username"
                       required>
            </div>

            <!-- Email -->
            <div class="form-group">
                <label for="email">Email:</label>

                <input type="email"
                       id="email"
                       name="email"
                       required>
            </div>

            <!-- Phone Number -->
            <div class="form-group">
                <label for="phone">Phone Number:</label>

                <input type="tel"
                       id="phone"
                       name="phone"
                       required>
            </div>

            <!-- Update Account Button -->
            <input type="submit"
                   value="Update Account"
                   class="form-button">

        </form>

        <!-- Reset Password Link -->
        <a href="${pageContext.request.contextPath}/reset-password"
           class="form-link">
            Change Password
        </a>

    </div>

</body>
</html>