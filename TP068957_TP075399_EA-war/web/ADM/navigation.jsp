<%-- 
    Document   : Navigation
    Created on : Dec 17, 2025, 4:44:53 PM
    Author     : Charlotte Goh
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
    
<a href="home.jsp">Home</a> | 

<c:if test="${sessionScope.userRole == 'SUPERADMIN'}">
    <a href="registerUser.jsp">Register New User</a> | 
    <a href="manageUser.jsp">Manage Users</a> | 
    <a href="manageGrading.jsp">Manage Grading System</a> |
</c:if>
    
<a href="manageClass.jsp">Manage Classes</a> | 
<a href="enrollStudents.jsp">Enroll Students</a> | 
<a href="${pageContext.request.contextPath}/Logout">Logout</a>
