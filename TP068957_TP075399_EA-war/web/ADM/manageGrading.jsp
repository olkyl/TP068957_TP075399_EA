<%-- 
    Document   : manageGrading
    Created on : Dec 17, 2025, 7:46:29 PM
    Author     : Charlotte Goh
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page import="java.util.List" %>
<%@ page import="model.MyGradingSystem" %>
<%@ page import="model.MyGradingSystemFacade" %>
<%@ page import="javax.naming.InitialContext" %>

<%
    // Lookup the facade
    InitialContext ic = new InitialContext();
    MyGradingSystemFacade myGradingSystemFacade = (MyGradingSystemFacade) ic.lookup(
        "java:global/TP068957_TP075399_EA/TP068957_TP075399_EA-ejb/MyGradingSystemFacade!model.MyGradingSystemFacade");
    
    // Get all grades ordered by minMark
    List<MyGradingSystem> gradeList = myGradingSystemFacade.displayAllGrades();
    request.setAttribute("gradeList", gradeList);
    
    // Check if in edit mode
    String editMode = request.getParameter("edit");
    boolean isEditMode = (editMode != null && editMode.equals("true"));
    request.setAttribute("isEditMode", isEditMode);
%>

<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Grading System Management Page</title>
    </head>
    <body>
        <%@ include file="navigation.jsp" %> 
        <h2>Manage APU Grading System</h2>
        
        <c:if test="${not isEditMode}">
            <%-- View Mode --%>
            <p>
                <a href="${pageContext.request.contextPath}/ADM/manageGrading.jsp?edit=true">
                    <button type="button" class="btn btn-edit">Edit Grading System</button>
                </a>
            </p>
            
            <table>
                <thead>
                    <tr>
                        <th>Grade</th>
                        <th>Minimum Mark (%)</th>
                        <th>Point</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="grade" items="${gradeList}">
                        <tr>
                            <td><strong>${grade.grade}</strong></td>
                            <td>${grade.minMark}</td>
                            <td>${grade.point}</td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </c:if>
        
        <c:if test="${isEditMode}">
            <%-- Edit Mode --%>
            <form action="${pageContext.request.contextPath}/ADM/ManageGrading" method="POST">
                <input type="hidden" name="action" value="updateAll">
                
                <table border="1">
                    <thead>
                        <tr>
                            <th>Grade</th>
                            <th>Minimum Mark (%)</th>
                            <th>Point</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="grade" items="${gradeList}">
                            <tr>
                                <td><strong>${grade.grade}</strong></td>
                                <td>
                                    <input type="number" name="minMark_${grade.grade}" 
                                           value="${grade.minMark}" step="0.1" min="0" max="100" required>
                                </td>
                                <td>
                                    <input type="number" name="point_${grade.grade}" 
                                           value="${grade.point}" step="0.01" min="0" max="4" required>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
                
                <p>
                    <button type="submit" class="btn btn-save">Save Changes</button>
                    <a href="${pageContext.request.contextPath}/ADM/manageGrading.jsp">
                        <button type="button" class="btn btn-cancel">Cancel</button>
                    </a>
                </p>
            </form>
        </c:if>
    </body>
</html>
