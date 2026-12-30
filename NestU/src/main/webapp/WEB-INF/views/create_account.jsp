<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">    

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0"> 
    <title>Create Account</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

</head>

<body>
    <div class="navbar">

        <!--Logo on the left-->
        <div class ="logo">
        <img src="${pageContext.request.contextPath}/images/NestU Home Logo on Transparency.png"
         alt="Logo" class="logo-image">

         </div>

 
        <!--navigation link-----> 
        
        <ul class="nav-links">
            <li>
                <a href="${pageContext.request.contextPath}/home">Home</a>
            </li>

            <li>
                <a href="${pageContext.request.contextPath}/property_listing">
                    Property Listing
                </a>
            </li>

            <li>
                <a href="${pageContext.request.contextPath}/contact">Contact</a>
            </li>
        </ul>
    </div>


    <div class="form-container">

        <h1 class="form-title">Create My Account</h1>   

          <c:if test="${not empty requestScope.errorMessage}">
    <p class="error-message">
        ${requestScope.errorMessage}
    </p>
</c:if>

     <div class="form-group">
        <form action="${pageContext.request.contextPath}/register"
      method="post">

        <label for="fullname">Full Name</label>
        <input type="text" id="fullname" name="fullname" required>

        <label for="username">Username:</label>
        <input type="text" id="username" name="username" required>

        <label for="email">Email:</label>
        <input type="email" id="email" name="email" required>

        <label for="password">Password:</label>
        <input type="password" id="password" name="password" required>

        <input type="submit" value="Create Account" class="form-button">
  
        </form>

             <a href="${pageContext.request.contextPath}/login"
           class="form-link">
            Already have an account? Login
        </a>

    </div>
</body>

</html>

