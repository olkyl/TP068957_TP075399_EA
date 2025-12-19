<%-- 
    Document   : registerUser
    Created on : Dec 17, 2025, 12:07:09 PM
    Author     : Charlotte Goh
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page import="java.util.List" %>
<%@ page import="model.MyFaculty" %>
<%@ page import="model.MyFacultyFacade" %>
<%@ page import="javax.naming.InitialContext" %>

<%
    // Get all faculties for dropdown
    InitialContext ic = new InitialContext();
    MyFacultyFacade myFacultyFacade = (MyFacultyFacade) ic.lookup(
        "java:global/TP068957_TP075399_EA/TP068957_TP075399_EA-ejb/MyFacultyFacade");
    List<MyFaculty> facultyList = myFacultyFacade.findAll();
    request.setAttribute("facultyList", facultyList);
%>

<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>New User Registration Page</title>
    </head>
    <body>
        <%@ include file="navigation.jsp" %> 
        
        <h2>Register New User</h2>
        <form action="${pageContext.request.contextPath}/ADM/RegisterUser" method="POST">
            <p>
                <label for="role">User Role *</label><br>
                <select id="role" name="role" required onchange="toggleFacultyField()">
                    <option value="">-- Select User Type --</option>
                    <option value="ADMIN">Admin</option>
                    <option value="ACADEMIC_LEADER">Academic Leader</option>
                    <option value="LECTURER">Lecturer</option>
                    <option value="STUDENT">Student</option>
                </select>
            </p>
            
            <p id="facultyField" style="display:none;">
                <label for="facultyId">Faculty *</label><br>
                <select id="facultyId" name="facultyId">
                    <option value="">-- Select Faculty --</option>
                    <c:forEach var="fac" items="${facultyList}">
                        <option value="${fac.facultyId}">${fac.facultyName}</option>
                    </c:forEach>
                </select>
                <small>(Required for Academic Leader / Lecturer)</small>
            </p>

            <p>
                <label for="email">Email (Login ID) *</label><br>
                <input type="email" id="email" name="email" size="32" required>
            </p>

            <p>
                <label for="password">Password *</label><br>
                <input type="password" id="password" name="password" size="32" required>
            </p>

            <p>
                <label for="confirmPassword">Confirm Password *</label><br>
                <input type="password" id="confirmPassword" name="confirmPassword" size="32" required>
            </p>

            <p>
                <label for="fullName">Full Name *</label><br>
                <input type="text" id="fullName" name="fullName" size="50" required>
            </p>

            <p>
                <label for="icNumber">IC Number *</label><br>
                <input type="text" id="icNumber" name="icNumber" size="20" required>
            </p>

            <p>
                <label for="gender">Gender *</label><br>
                <select id="gender" name="gender" required>
                    <option value="">-- Select Gender --</option>
                    <option value="Male">Male</option>
                    <option value="Female">Female</option>
                </select>
            </p>

            <p>
                <label for="phoneContact">Phone Contact *</label><br>
                <input type="text" id="phoneContact" name="phoneContact" size="20" required>
            </p>

            <p>
                <label for="homeAddress">Home Address *</label><br>
                <textarea id="homeAddress" name="homeAddress" rows="5" cols="42" style="resize: none;" required></textarea>
            </p>

            <p>
                <button type="submit">Register User</button>
                <button type="reset" onclick="resetForm()">Clear Form</button>
                <button type="button" onclick="window.location.href='${pageContext.request.contextPath}/ADM/home.jsp'">Cancel</button>
            </p>
        </form>
        
        <script>
            function toggleFacultyField() {
                var role = document.getElementById('role').value;
                var facultyField = document.getElementById('facultyField');
                var facultySelect = document.getElementById('facultyId');

                if (role === 'ACADEMIC_LEADER' || role === 'LECTURER') {
                    facultyField.style.display = 'block';
                    facultySelect.required = true;
                } else {
                    facultyField.style.display = 'none';
                    facultySelect.required = false;
                    facultySelect.value = '';
                }
            }
            
            function resetForm() {
                document.getElementById('facultyField').style.display = 'none';
                document.getElementById('facultyId').required = false;
            }
        </script>
    </body>
</html>