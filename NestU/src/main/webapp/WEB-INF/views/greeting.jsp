<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>JSP Greeting</title>
</head>
<body>
    <h1>Welcome!</h1>

    <form method="post">
        <label for="name">Your name:</label>
        <input type="text" id="name" name="name" required>
        <button type="submit">Say hello</button>
    </form>

    <c:if test="${not empty param.name}">
        <p>Hello, <c:out value="${param.name}" />!</p>
    </c:if>
</body>
</html>