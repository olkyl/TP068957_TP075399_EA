<%-- 
    Document   : manageClass
    Created on : Dec 17, 2025, 10:23:29 PM
    Author     : Charlotte Goh
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ page import="java.util.List" %>
<%@ page import="model.MyClass" %>
<%@ page import="model.MyClassFacade" %>
<%@ page import="model.MyModule" %>
<%@ page import="model.MyModuleFacade" %>
<%@ page import="javax.naming.InitialContext" %>

<%
    // Lookup facades
    InitialContext ic = new InitialContext();
    MyClassFacade myClassFacade = (MyClassFacade) ic.lookup(
        "java:global/TP068957_TP075399_EA/TP068957_TP075399_EA-ejb/MyClassFacade");
    MyModuleFacade myModuleFacade = (MyModuleFacade) ic.lookup(
        "java:global/TP068957_TP075399_EA/TP068957_TP075399_EA-ejb/MyModuleFacade");

    // Get classes - search or all
    String searchTerm = request.getParameter("searchTerm");
    if (searchTerm == null) searchTerm = "";
    
    List<MyClass> classList = myClassFacade.searchClasses(searchTerm);
    request.setAttribute("classList", classList);
    request.setAttribute("searchTerm", searchTerm);
    
    request.setAttribute("classList", classList);
    request.setAttribute("searchTerm", searchTerm);
    
    // Get all modules for dropdown
    List<MyModule> moduleList = myModuleFacade.findAll();
    request.setAttribute("moduleList", moduleList);
    
    // Check if in edit mode
    String editId = request.getParameter("editId");
    if (editId != null && !editId.trim().isEmpty()) {
        MyClass editClass = myClassFacade.find(editId);
        request.setAttribute("editClass", editClass);
    }
%>

<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Class Management and Enrollment Page</title>
    </head>
    <body>
        <%@ include file="navigation.jsp" %> 
        
        <h2>Manage Classes</h2>
        
        <%-- Create New Class Form --%>
        <c:if test="${empty editClass}">
            <h3>Create New Class</h3>
            <form action="${pageContext.request.contextPath}/ADM/ManageClass" method="POST">
                <input type="hidden" name="action" value="create">
                <p>
                    <label for="classId">Class ID *</label><br>
                    <input type="text" id="classId" name="classId" size="20" 
                           placeholder="e.g. CLS001" required>
                </p>
                <p>
                    <label for="className">Class Name *</label><br>
                    <input type="text" id="className" name="className" size="40" 
                           placeholder="e.g. Morning Class A" required>
                </p>
                <p>
                    <label for="moduleId">Module *</label><br>
                    <select id="moduleId" name="moduleId" required>
                        <option value="">-- Select Module --</option>
                        <c:forEach var="mdl" items="${moduleList}">
                            <option value="${mdl.moduleId}">${mdl.moduleId} - ${mdl.moduleName} (${mdl.facultyName})</option>
                        </c:forEach>
                    </select>
                    <c:if test="${empty moduleList}">
                        <br><small style="color:orange;">No modules available. Please create a module first.</small>
                    </c:if>
                </p>
                <p>
                    <label for="commenceDate">Commence Date *</label><br>
                    <input type="date" id="commenceDate" name="commenceDate" required>
                </p>
                <p>
                    <label for="classSize">Class Size (1-10) *</label><br>
                    <input type="number" id="classSize" name="classSize" min="1" max="10" value="10" required>
                </p>
                <p>
                    <button type="submit">Create Class</button>
                    <button type="reset">Clear</button>
                </p>
            </form>
            <hr>
        </c:if>
        
        <%-- Edit Class Form --%>
        <c:if test="${not empty editClass}">
            <h3>Edit Class: ${editClass.classId}</h3>
            <form action="${pageContext.request.contextPath}/ADM/ManageClass" method="POST">
                <input type="hidden" name="action" value="update">
                <input type="hidden" name="classId" value="${editClass.classId}">
                <p>
                    <label for="classIdDisplay">Class ID</label><br>
                    <input type="text" id="classIdDisplay" size="20" 
                           value="${editClass.classId}" readonly style="background-color:#eee;">
                    <small>(Cannot be changed)</small>
                </p>
                <p>
                    <label for="className">Class Name *</label><br>
                    <input type="text" id="className" name="className" size="40" 
                           value="${editClass.className}" required>
                </p>
                <p>
                    <label for="moduleId">Module *</label><br>
                    <select id="moduleId" name="moduleId" required>
                        <option value="">-- Select Module --</option>
                        <c:forEach var="mdl" items="${moduleList}">
                            <option value="${mdl.moduleId}" 
                                ${editClass.module != null && editClass.module.moduleId == mdl.moduleId ? 'selected' : ''}>
                                ${mdl.moduleId} - ${mdl.moduleName} (${mdl.facultyName})
                            </option>
                        </c:forEach>
                    </select>
                </p>
                <p>
                    <label for="commenceDate">Commence Date *</label><br>
                    <input type="date" id="commenceDate" name="commenceDate" 
                           value="<fmt:formatDate value='${editClass.commenceDate}' pattern='yyyy-MM-dd'/>" required>
                </p>
                <p>
                    <label for="classSize">Class Size (1-10) *</label><br>
                    <input type="number" id="classSize" name="classSize" min="1" max="10" 
                           value="${editClass.classSize}" required>
                </p>
                <p>
                    <button type="submit">Update Class</button>
                    <a href="${pageContext.request.contextPath}/ADM/manageClass.jsp">
                        <button type="button">Cancel</button>
                    </a>
                </p>
            </form>
            <hr>
        </c:if>
        
        <%-- Search Form --%>
        <h3>All Classes</h3>
        <form action="${pageContext.request.contextPath}/ADM/manageClass.jsp" method="GET">
            <p>
                <label for="searchTerm">Search:</label>
                <input type="text" id="searchTerm" name="searchTerm" size="30" 
                       placeholder="Enter class ID or name..." 
                       value="${searchTerm}">
                <button type="submit">Search</button>
                <a href="${pageContext.request.contextPath}/ADM/manageClass.jsp">
                    <button type="button">Clear</button>
                </a>
            </p>
        </form>
        
        <%-- Search Results Info --%>
        <c:if test="${not empty searchTerm}">
            <p>Showing results for: "<strong>${searchTerm}</strong>"</p>
        </c:if>
        
        <%-- Classes Table --%>
        <c:if test="${not empty classList}">
            <table border="1" cellpadding="5">
                <thead>
                    <tr>
                        <th>Class ID</th>
                        <th>Class Name</th>
                        <th>Module</th>
                        <th>Faculty</th>
                        <th>Lecturer</th>
                        <th>Commence Date</th>
                        <th>Class Size</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="cls" items="${classList}">
                        <tr>
                            <td>${cls.classId}</td>
                            <td>${cls.className}</td>
                            <td>${cls.moduleIdDisplay} - ${cls.moduleName}</td>
                            <td>${cls.facultyName}</td>
                            <td>${cls.lecturerName}</td>
                            <td><fmt:formatDate value="${cls.commenceDate}" pattern="dd/MM/yyyy"/></td>
                            <td>${cls.classSize}</td>
                            <td>
                                <a href="${pageContext.request.contextPath}/ADM/manageClass.jsp?editId=${cls.classId}">Edit</a> |
                                <a href="${pageContext.request.contextPath}/ADM/ManageClass?action=delete&classId=${cls.classId}" 
                                   onclick="return confirm('Are you sure you want to delete this class?');">Delete</a>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
            <p>Total: ${classList.size()} class(es)</p>
        </c:if>
        
        <%-- No Results Message --%>
        <c:if test="${empty classList}">
            <p style="color:orange;">No classes found.</p>
        </c:if>
        
    </body>
</html>
