<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width-device-width, initial-scale=1.0">
        <title>Manage Account</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <div class="form-container">
            <div class="form-title">Manage My Account</div>

            <div class="profile-photo">
             <div class="photo-circle"></div>
          
  
             <label for="profile_photo">Profile Photo:</label>

    <input type="file"
           id="profile_photo"
           name="profile_photo"
           accept="image/*">

</div>

            <div class="form-group">
            <form action="manage_account.php" method="post">

                <label for="fullname">Full Name:</label>
                <input type="text" id="fullname" name="fullname" required>

                <label for="username">Username:</label>
                <input type="text" id="username" name="username" required>

                <label for="email">Email:</label>
                <input type="email" id="email" name="email" required>

                <label for="phone">Phone Number:</label>
                <input type="tel" id="phone" name="phone" required>

                <label for="password">Password:</label>
                <input type="password" id="password" name="password" required>

                <label for="user_type">User Type:</label>
                <select id="user_type" name="user_type" required>

                <option value="student">Student</option>
                <option value="landlord">Landlord</option>
                </select>

                <input type="submit" value="Update Account" class="form-button">
            </form>

        

    </body>
</html>    
