<%-- 
    Document   : login
    Created on : Dec 17, 2025, 5:13:18 PM
    Author     : Charlotte Goh
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>AFS Login Page</title>
    </head>
    <body>
        <h2>Welcome to APU Feedback System!</h2>
        <p>Please login.</p>
        
        <form action="${pageContext.request.contextPath}/Login" method="POST">
            <p>
                <label for="email">Email</label><br>
                <input type="email" id="email" name="email" size="40" required>
            </p>
            <p>
                <label for="password">Password</label><br>
                <input type="password" id="password" name="password" size="40" required>
            </p>
            <p>
                <button type="submit">Login</button>
                <button type="reset">Clear</button>
            </p>
        </form>
    </body>
</html>
