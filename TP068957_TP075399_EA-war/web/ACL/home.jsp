<%-- 
    Document   : home.jsp
    Created on : Dec 18, 2025, 8:04:48 PM
    Author     : Charlotte Goh
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page import="java.util.List" %>
<%@ page import="model.MyModule" %>
<%@ page import="model.MyModuleFacade" %>
<%@ page import="model.MyLecturer" %>
<%@ page import="model.MyUserFacade" %>
<%@ page import="javax.naming.InitialContext" %>

<%
    String userFacultyId = (String) session.getAttribute("userFacultyId");
    
    InitialContext ic = new InitialContext();
    MyModuleFacade myModuleFacade = (MyModuleFacade) ic.lookup(
        "java:global/TP068957_TP075399_EA/TP068957_TP075399_EA-ejb/MyModuleFacade");
    MyUserFacade myUserFacade = (MyUserFacade) ic.lookup(
        "java:global/TP068957_TP075399_EA/TP068957_TP075399_EA-ejb/MyUserFacade");
    
    // Get module count for this faculty
    List<MyModule> moduleList = myModuleFacade.findByFacultyId(userFacultyId);
    request.setAttribute("moduleCount", moduleList.size());
    
    // Get lecturer count for this faculty
    List<MyLecturer> lecturerList = myUserFacade.findLecturersByFacultyId(userFacultyId);
    request.setAttribute("lecturerCount", lecturerList.size());
    
    // Count unassigned modules
    int unassignedCount = 0;
    for (MyModule m : moduleList) {
        if (m.getAssignedLecturer() == null) {
            unassignedCount++;
        }
    }
    request.setAttribute("unassignedModuleCount", unassignedCount);
%>

<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Academic Leader Home Page</title>
    </head>
    <body>
        <%@ include file="navigation.jsp" %>
        
        <h2>Welcome, ${sessionScope.userName}!</h2>
        <p>You are logged in as <strong>Academic Leader</strong> of <strong>${sessionScope.userFaculty}</strong> Faculty.</p>
        
        <hr>
        
        <h3>Dashboard</h3>
        <table>
            <tr>
                <td><strong>Total Modules</strong></td>
                <td>${moduleCount}</td>
            </tr>
            <tr>
                <td><strong>Total Lecturers</strong></td>
                <td>${lecturerCount}</td>
            </tr>
            <tr>
                <td><strong>Modules without Lecturer</strong></td>
                <td>
                    <c:if test="${unassignedModuleCount > 0}">
                        <span style="color:orange;">${unassignedModuleCount}</span>
                    </c:if>
                    <c:if test="${unassignedModuleCount == 0}">
                        <span style="color:green;">0</span>
                    </c:if>
                </td>
            </tr>
        </table>
    </body>
</html>
