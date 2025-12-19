<%-- 
    Document   : manageModule
    Created on : Dec 18, 2025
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
    String userFaculty = (String) session.getAttribute("userFaculty");
    
    InitialContext ic = new InitialContext();
    MyModuleFacade myModuleFacade = (MyModuleFacade) ic.lookup(
        "java:global/TP068957_TP075399_EA/TP068957_TP075399_EA-ejb/MyModuleFacade");
    MyUserFacade myUserFacade = (MyUserFacade) ic.lookup(
        "java:global/TP068957_TP075399_EA/TP068957_TP075399_EA-ejb/MyUserFacade");
    
    // Get search term
    String searchTerm = request.getParameter("searchTerm");
    if (searchTerm == null) searchTerm = "";
    
    // Search modules within this faculty only
    List<MyModule> moduleList = myModuleFacade.searchModulesByFaculty(searchTerm, userFacultyId);
    
    request.setAttribute("moduleList", moduleList);
    request.setAttribute("searchTerm", searchTerm);
    request.setAttribute("userFaculty", userFaculty);
    
    // Get lecturers for this faculty (for dropdown)
    List<MyLecturer> lecturerList = myUserFacade.findLecturersByFacultyId(userFacultyId);
    request.setAttribute("lecturerList", lecturerList);
    
    // Check if in edit mode
    String editId = request.getParameter("editId");
    if (editId != null && !editId.trim().isEmpty()) {
        MyModule editModule = myModuleFacade.find(editId);
        request.setAttribute("editModule", editModule);
    }
%>

<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Module Management Page</title>
    </head>
    <body>
        <%@ include file="navigation.jsp" %>
        
        <h2>Manage Modules</h2>
        <p>Faculty: <strong>${userFaculty}</strong></p>
        
        <%-- Create New Module Form --%>
        <c:if test="${empty editModule}">
            <h3>Create New Module</h3>
            <form action="${pageContext.request.contextPath}/ACL/ManageModule" method="POST">
                <input type="hidden" name="action" value="create">
                <p>
                    <label for="moduleId">Module ID *</label><br>
                    <input type="text" id="moduleId" name="moduleId" size="20" 
                           placeholder="e.g. MOD001" required>
                </p>
                <p>
                    <label for="moduleName">Module Name *</label><br>
                    <input type="text" id="moduleName" name="moduleName" size="40" 
                           placeholder="e.g. Introduction to Programming" required>
                </p>
                <p>
                    <label for="creditHours">Credit Hours *</label><br>
                    <input type="number" id="creditHours" name="creditHours" min="1" max="10" value="3" required>
                </p>
                <p>
                    <label for="moduleDesc">Module Description</label><br>
                    <textarea id="moduleDesc" name="moduleDesc" rows="6" cols="50" maxlength="2000" style="resize: none;" placeholder="Enter module description (max 200 words)..."></textarea>
                    <br><small id="wordCount">0 / 200 words</small>
                </p>
                <p>
                    <label for="lecturerId">Assign Lecturer</label><br>
                    <select id="lecturerId" name="lecturerId">
                        <option value="">-- No Lecturer (NA) --</option>
                        <c:forEach var="lect" items="${lecturerList}">
                            <option value="${lect.id}">${lect.fullName}</option>
                        </c:forEach>
                    </select>
                    <c:if test="${empty lecturerList}">
                        <br><small style="color:orange;">No lecturers available in your faculty.</small>
                    </c:if>
                </p>
                <p>
                    <button type="submit">Create Module</button>
                    <button type="reset">Clear</button>
                </p>
            </form>
            <hr>
        </c:if>
        
        <%-- Edit Module Form --%>
        <c:if test="${not empty editModule}">
            <h3>Edit Module: ${editModule.moduleId}</h3>
            <form action="${pageContext.request.contextPath}/ACL/ManageModule" method="POST">
                <input type="hidden" name="action" value="update">
                <input type="hidden" name="moduleId" value="${editModule.moduleId}">
                <p>
                    <label for="moduleIdDisplay">Module ID</label><br>
                    <input type="text" id="moduleIdDisplay" size="20" 
                           value="${editModule.moduleId}" readonly style="background-color:#eee;">
                    <small>(Cannot be changed)</small>
                </p>
                <p>
                    <label for="moduleName">Module Name *</label><br>
                    <input type="text" id="moduleName" name="moduleName" size="40" 
                           value="${editModule.moduleName}" required>
                </p>
                <p>
                    <label for="creditHours">Credit Hours *</label><br>
                    <input type="number" id="creditHours" name="creditHours" min="1" max="10" 
                           value="${editModule.creditHours}" required>
                </p>
                <p>
                    <label for="moduleDesc">Module Description</label><br>
                    <textarea id="moduleDescEdit" name="moduleDesc" rows="6" cols="50" maxlength="2000" style="resize: none;" placeholder="Enter module description (max 200 words)...">${editModule.moduleDesc}</textarea>
                    <br><small id="wordCountEdit">0 / 200 words</small>
                </p>
                <p>
                    <label for="lecturerId">Assign Lecturer</label><br>
                    <select id="lecturerId" name="lecturerId">
                        <option value="">-- No Lecturer (NA) --</option>
                        <c:forEach var="lect" items="${lecturerList}">
                            <option value="${lect.id}" 
                                ${editModule.assignedLecturer != null && editModule.assignedLecturer.id == lect.id ? 'selected' : ''}>
                                ${lect.fullName}
                            </option>
                        </c:forEach>
                    </select>
                </p>
                <p>
                    <button type="submit">Update Module</button>
                    <a href="${pageContext.request.contextPath}/ACL/manageModule.jsp">
                        <button type="button">Cancel</button>
                    </a>
                </p>
            </form>
            <hr>
        </c:if>
        
        <%-- Search Form --%>
        <h3>All Modules</h3>
        <form action="${pageContext.request.contextPath}/ACL/manageModule.jsp" method="GET">
            <p>
                <label for="searchTerm">Search:</label>
                <input type="text" id="searchTerm" name="searchTerm" size="30" 
                       placeholder="Enter module ID or name..." 
                       value="${searchTerm}">
                <button type="submit">Search</button>
                <a href="${pageContext.request.contextPath}/ACL/manageModule.jsp">
                    <button type="button">Clear</button>
                </a>
            </p>
        </form>
        
        <%-- Search Results Info --%>
        <c:if test="${not empty searchTerm}">
            <p>Showing results for: "<strong>${searchTerm}</strong>"</p>
        </c:if>
        
        <%-- Modules Table --%>
        <c:if test="${not empty moduleList}">
            <table border="1" cellpadding="5">
                <thead>
                    <tr>
                        <th>Module ID</th>
                        <th>Module Name</th>
                        <th>Credit Hours</th>
                        <th>Description</th>
                        <th>Assigned Lecturer</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="mdl" items="${moduleList}">
                        <tr>
                            <td>${mdl.moduleId}</td>
                            <td>${mdl.moduleName}</td>
                            <td>${mdl.creditHours}</td>
                            <td>
                                <c:if test="${not empty mdl.moduleDesc}">
                                    ${mdl.moduleDesc.length() > 50 ? mdl.moduleDesc.substring(0, 50).concat('...') : mdl.moduleDesc}
                                </c:if>
                                <c:if test="${empty mdl.moduleDesc}">
                                    <span style="color:gray;">-</span>
                                </c:if>
                            </td>
                            <td>
                                <c:if test="${mdl.assignedLecturer == null}">
                                    <span style="color:orange;">NA</span>
                                </c:if>
                                <c:if test="${mdl.assignedLecturer != null}">
                                    ${mdl.lecturerName}
                                </c:if>
                            </td>
                            <td>
                                <a href="${pageContext.request.contextPath}/ACL/manageModule.jsp?editId=${mdl.moduleId}">Edit</a> |
                                <a href="${pageContext.request.contextPath}/ACL/ManageModule?action=delete&moduleId=${mdl.moduleId}" 
                                   onclick="return confirm('Are you sure you want to delete this module?');">Delete</a>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
            <p>Total: ${moduleList.size()} module(s)</p>
        </c:if>
        
        <%-- No Results Message --%>
        <c:if test="${empty moduleList}">
            <p style="color:orange;">No modules found. Create your first module above.</p>
        </c:if>
        
    </body>
    <script>
        // Word counter for create form
        function countWords(text) {
            if (!text || text.trim() === '') return 0;
            return text.trim().split(/\s+/).length;
        }

        var descField = document.getElementById('moduleDesc');
        var wordCountDisplay = document.getElementById('wordCount');

        if (descField && wordCountDisplay) {
            descField.addEventListener('input', function() {
                var words = countWords(this.value);
                wordCountDisplay.textContent = words + ' / 200 words';

                if (words > 200) {
                    wordCountDisplay.style.color = 'red';
                } else {
                    wordCountDisplay.style.color = 'black';
                }
            });
        }

        // Word counter for edit form
        var descFieldEdit = document.getElementById('moduleDescEdit');
        var wordCountDisplayEdit = document.getElementById('wordCountEdit');

        if (descFieldEdit && wordCountDisplayEdit) {
            // Initial count
            var initialWords = countWords(descFieldEdit.value);
            wordCountDisplayEdit.textContent = initialWords + ' / 200 words';

            descFieldEdit.addEventListener('input', function() {
                var words = countWords(this.value);
                wordCountDisplayEdit.textContent = words + ' / 200 words';

                if (words > 200) {
                    wordCountDisplayEdit.style.color = 'red';
                } else {
                    wordCountDisplayEdit.style.color = 'black';
                }
            });
        }
    </script>
</html>
