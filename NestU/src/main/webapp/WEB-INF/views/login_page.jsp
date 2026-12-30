<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Login Page</title>
    <link rel="stylesheet" 
        href="${pageContext.request.contextPath}/css/style.css">
</head>

<body>

    <!-- Navigation Bar -->
    <div class="navbar">

        <!-- Logo on the left -->
        <div class="logo">
            <img src="${pageContext.request.contextPath}/images/NestU Home Logo on Transparency.png"
                 alt="NestU Logo" class="logo-image">
        </div>

        <!-- Navigation links on the right -->
        <ul class="nav-links">
            <li><a href="${pageContext.request.contextPath}/home">Home</a></li>
            <li><a href="${pageContext.request.contextPath}/property_listing">Property Listing</a></li>
            <li><a href="${pageContext.request.contextPath}/contact">Contact</a></li>
        </ul>

    </div>

    <!-- Main Form Container -->
    <div class="form-container">

        <h1 class="form-title">Welcome</h1>

        
   <!-- Error message from Servlet, if any -->
        <p class="error-message">${requestScope.errorMessage}</p>

        <form action="${pageContext.request.contextPath}/login"
              method="post">

            <!-- Username -->
            <div class="form-group">
                <label for="username">Username:</label>
                <input type="text" id="username" name="username" required>
            </div>

            <!-- Password -->
            <div class="form-group">
                <label for="password">Password:</label>
                <input type="password" id="password" name="password" required>
            </div>

            <input type="submit" value="Login" class="login-button">

        </form>

        <!-- Google Login -->
        <input type="button"
               value="Login with Google"
               class="google-login-button"
               onclick="window.location.href='https://accounts.google.com/signin';">

        <!-- Create Account Link -->
           <a href="${pageContext.request.contextPath}/register"
            class="form-link">
            Create Account
        </a>

    </div>

</body>
</html>