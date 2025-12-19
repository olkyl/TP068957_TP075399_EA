<%-- 
    Document   : editProfile
    Created on : Dec 19, 2025, 12:52:16 PM
    Author     : Charlotte Goh
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page import="model.MyUser" %>
<%@ page import="model.MyUserFacade" %>
<%@ page import="javax.naming.InitialContext" %>

<%
    String userId = (String) session.getAttribute("userId");
    String userRole = (String) session.getAttribute("userRole");
    
    InitialContext ic = new InitialContext();
    MyUserFacade myUserFacade = (MyUserFacade) ic.lookup(
        "java:global/TP068957_TP075399_EA/TP068957_TP075399_EA-ejb/MyUserFacade");
    
    // Get current user (works for any role since all extend MyUser)
    MyUser user = myUserFacade.find(userId);
    request.setAttribute("user", user);
    request.setAttribute("userRole", userRole);
    
    // Determine navigation and form action based on role
    String navFile = "";
    String formAction = "";
    String homeLink = "";
    
    if ("ACADEMIC_LEADER".equals(userRole)) {
        navFile = "/ACL/navigation.jsp";
        formAction = request.getContextPath() + "/UTIL/EditProfile";
        homeLink = request.getContextPath() + "/ACL/home.jsp";
    } else if ("LECTURER".equals(userRole)) {
        navFile = "/LECT/navigation.jsp";
        formAction = request.getContextPath() + "/UTIL/EditProfile";
        homeLink = request.getContextPath() + "/LECT/home.jsp";
    } else if ("STUDENT".equals(userRole)) {
        navFile = "/STU/navigation.jsp";
        formAction = request.getContextPath() + "/UTIL/EditProfile";
        homeLink = request.getContextPath() + "/STU/home.jsp";
    }
    
    request.setAttribute("navFile", navFile);
    request.setAttribute("formAction", formAction);
    request.setAttribute("homeLink", homeLink);
%>

<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Profile Page</title>
    </head>
    <body>
        <jsp:include page="${navFile}" />
        
        <form action="${formAction}" method="POST">
            <input type="hidden" name="action" value="update">
            
            <p>
                <label for="email">Email (Login ID)</label><br>
                <input type="email" id="email" size="40" 
                       value="${user.id}" readonly style="background-color:#eee;">
                <small>(Contact Admin to change)</small>
            </p>
            
            <p>
                <label for="role">Role</label><br>
                <input type="text" id="role" size="40" 
                       value="${userRole}" readonly style="background-color:#eee;">
                <small>(Contact Admin to change)</small>
            </p>
            
            <%-- Show faculty for Academic Leader and Lecturer --%>
            <c:if test="${userRole == 'ACADEMIC_LEADER' || userRole == 'LECTURER'}">
                <p>
                    <label for="faculty">Faculty</label><br>
                    <input type="text" id="faculty" size="40" 
                           value="${sessionScope.userFaculty}" readonly style="background-color:#eee;">
                    <small>(Contact Admin to change)</small>
                </p>
            </c:if>
            
            <p>
                <label for="fullName">Full Name *</label><br>
                <input type="text" id="fullName" name="fullName" size="40" 
                       value="${user.fullName}" required>
            </p>
            
            <p>
                <label for="icNumber">IC Number *</label><br>
                <input type="text" id="icNumber" name="icNumber" size="40" 
                       value="${user.icNumber}" required>
            </p>
            
            <p>
                <label for="gender">Gender *</label><br>
                <select id="gender" name="gender" required>
                    <option value="Male" ${user.gender == 'Male' ? 'selected' : ''}>Male</option>
                    <option value="Female" ${user.gender == 'Female' ? 'selected' : ''}>Female</option>
                </select>
            </p>
            
            <p>
                <label for="phoneContact">Phone Contact *</label><br>
                <input type="text" id="phoneContact" name="phoneContact" size="40" 
                       value="${user.phoneContact}" required>
            </p>
            
            <p>
                <label for="homeAddress">Home Address *</label><br>
                <textarea id="homeAddress" name="homeAddress" rows="4" cols="42" 
                          style="resize: none;" required>${user.homeAddress}</textarea>
            </p>
            
            <hr>
            <h3>Change Password</h3>
            <p><small>Leave blank to keep current password</small></p>
            
            <p>
                <label for="currentPassword">Current Password</label><br>
                <input type="password" id="currentPassword" name="currentPassword" size="40">
            </p>
            
            <p>
                <label for="newPassword">New Password</label><br>
                <input type="password" id="newPassword" name="newPassword" size="40">
            </p>
            
            <p>
                <label for="confirmPassword">Confirm New Password</label><br>
                <input type="password" id="confirmPassword" name="confirmPassword" size="40">
            </p>
            
            <p>
                <button type="submit">Save Changes</button>
                <a href="${homeLink}">
                    <button type="button">Cancel</button>
                </a>
            </p>
        </form>
    </body>
</html>
