<%-- 
    Document   : manageUser
    Created on : Dec 17, 2025, 6:34:51 PM
    Author     : Charlotte Goh
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page import="java.util.List" %>
<%@ page import="model.MyUser" %>
<%@ page import="model.MyUserFacade" %>
<%@ page import="model.MyFaculty" %>
<%@ page import="model.MyFacultyFacade" %>
<%@ page import="javax.naming.InitialContext" %>

<%    
    // Lookup the facades
    InitialContext ic = new InitialContext();
    MyUserFacade myUserFacade = (MyUserFacade) ic.lookup("java:global/TP068957_TP075399_EA/TP068957_TP075399_EA-ejb/MyUserFacade!model.MyUserFacade");
    MyFacultyFacade myFacultyFacade = (MyFacultyFacade) ic.lookup("java:global/TP068957_TP075399_EA/TP068957_TP075399_EA-ejb/MyFacultyFacade");
    
    // Get users - search or all
    String searchTerm = request.getParameter("searchTerm");
    if (searchTerm == null) searchTerm = "";
    
    List<MyUser> userList = myUserFacade.searchUsers(searchTerm);
    request.setAttribute("userList", userList);
    request.setAttribute("searchTerm", searchTerm);
    
    // Get all faculties for dropdown
    List<MyFaculty> facultyList = myFacultyFacade.findAll();
    request.setAttribute("facultyList", facultyList);
%>

<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>User Management Page</title>
    </head>
    <body>
        <%@ include file="navigation.jsp" %> 
        <h2>Manage Users</h2>
        
        <%-- Search Form --%>
        <form action="${pageContext.request.contextPath}/ADM/manageUser.jsp" method="GET">
            <p>
                <label for="searchTerm">Search User:</label>
                <input type="text" id="searchTerm" name="searchTerm" size="40" 
                       placeholder="Enter search keyword..." 
                       value="${searchTerm}">
                <button type="submit">Search</button>
                <a href="${pageContext.request.contextPath}/ADM/manageUser.jsp">
                    <button type="button">Clear</button>
                </a>
            </p>
        </form>
        
        <%-- Search Results Info --%>
        <c:if test="${not empty searchTerm}">
            <p>Showing results for: "<strong>${searchTerm}</strong>"</p>
        </c:if>
        
        <%-- Users Table --%>
        <c:if test="${not empty userList}">
            <h3>Users (${userList.size()} total)</h3>
            <table border="1" cellpadding="5" cellspacing="0">
                <thead>
                    <tr>
                        <th>Email</th>
                        <th>Full Name</th>
                        <th>IC Number</th>
                        <th>Gender</th>
                        <th>Phone</th>
                        <th>Role</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="user" items="${userList}">
                        <tr>
                            <td>${user.id}</td>
                            <td>${user.fullName}</td>
                            <td>${user.icNumber}</td>
                            <td>${user.gender}</td>
                            <td>${user.phoneContact}</td>
                            <td>${user.role}</td>
                            <td>
                                <a href="${pageContext.request.contextPath}/ADM/ManageUser?action=edit&userId=${user.id}">Edit</a> | 
                                <a href="#" onclick="confirmDelete('${user.id}', '${user.fullName}')">Delete</a>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </c:if>
        
        <%-- No Results Message --%>
        <c:if test="${empty userList}">
            <p style="color:orange;">No users found.</p>
        </c:if>
        
        <%-- Edit Form (shown when editing a user) --%>
        <c:if test="${not empty editUser}">
            <hr>
            <h3>Edit User: ${editUser.fullName}</h3>
            <form action="${pageContext.request.contextPath}/ADM/ManageUser" method="POST">
                <input type="hidden" name="action" value="update">
                <input type="hidden" name="userId" value="${editUser.id}">
                
                <p>
                    <label for="email">Email (Login ID)</label><br>
                    <input type="email" id="email" name="email" size="40" 
                           value="${editUser.id}" readonly style="background-color:#eee;">
                    <small>(Cannot be changed)</small>
                </p>
                <p>
                    <label for="password">New Password (leave blank to keep current)</label><br>
                    <input type="password" id="password" name="password" size="40">
                </p>
                <p>
                    <label for="fullName">Full Name *</label><br>
                    <input type="text" id="fullName" name="fullName" size="40" 
                           value="${editUser.fullName}" required>
                </p>
                <p>
                    <label for="icNumber">IC Number *</label><br>
                    <input type="text" id="icNumber" name="icNumber" size="40" 
                           value="${editUser.icNumber}" required>
                </p>
                <p>
                    <label for="gender">Gender *</label><br>
                    <select id="gender" name="gender" required>
                        <option value="Male" ${editUser.gender == 'Male' ? 'selected' : ''}>Male</option>
                        <option value="Female" ${editUser.gender == 'Female' ? 'selected' : ''}>Female</option>
                    </select>
                </p>
                <p>
                    <label for="phoneContact">Phone Contact *</label><br>
                    <input type="text" id="phoneContact" name="phoneContact" size="40" 
                           value="${editUser.phoneContact}" required>
                </p>
                <p>
                    <label for="homeAddress">Home Address *</label><br>
                    <textarea id="homeAddress" name="homeAddress" rows="4" cols="42" required>${editUser.homeAddress}</textarea>
                </p>
                <p>
                    <label for="role">Role *</label><br>
                    <select id="role" name="role" required onchange="toggleFacultyField()">
                        <option value="SUPERADMIN" ${editUser.role == 'SUPERADMIN' ? 'selected' : ''}>Super Admin</option>
                        <option value="ADMIN" ${editUser.role == 'ADMIN' ? 'selected' : ''}>Admin</option>
                        <option value="ACADEMIC_LEADER" ${editUser.role == 'ACADEMIC_LEADER' ? 'selected' : ''}>Academic Leader</option>
                        <option value="LECTURER" ${editUser.role == 'LECTURER' ? 'selected' : ''}>Lecturer</option>
                        <option value="STUDENT" ${editUser.role == 'STUDENT' ? 'selected' : ''}>Student</option>
                    </select>
                </p>
                
                <%-- Faculty Field (shown for Academic Leader and Lecturer) --%>
                <p id="facultyField" style="display:none;">
                    <label for="facultyId">Faculty *</label><br>
                    <select id="facultyId" name="facultyId">
                        <option value="">-- Select Faculty --</option>
                        <c:forEach var="fac" items="${facultyList}">
                            <option value="${fac.facultyId}" ${editUserFacultyId == fac.facultyId ? 'selected' : ''}>
                                ${fac.facultyName}
                            </option>
                        </c:forEach>
                    </select>
                    <small>(Required for Academic Leader / Lecturer)</small>
                </p>
                
                <p>
                    <button type="submit">Update User</button>
                    <button type="button" onclick="window.location.href='${pageContext.request.contextPath}/ADM/manageUser.jsp'">Cancel</button>
                </p>
            </form>
        </c:if>
        
        <%-- Delete Confirmation Form (Hidden) --%>
        <div id="deleteModal" style="display:none; position:fixed; top:0; left:0; width:100%; height:100%; background-color:rgba(0,0,0,0.5); z-index:1000;">
            <div style="background-color:white; padding:20px; margin:15% auto; width:300px; border-radius:5px;">
                <h3>Confirm Delete</h3>
                <p>You are about to delete: <strong id="deleteUserName"></strong></p>
                <form action="${pageContext.request.contextPath}/ADM/ManageUser" method="POST">
                    <input type="hidden" name="action" value="delete">
                    <input type="hidden" id="deleteUserId" name="userId" value="">
                    <p>
                        <label for="adminPassword">Enter your password to confirm:</label><br>
                        <input type="password" id="adminPassword" name="adminPassword" size="30" required>
                    </p>
                    <p>
                        <button type="submit">Confirm Delete</button>
                        <button type="button" onclick="closeDeleteModal()">Cancel</button>
                    </p>
                </form>
            </div>
        </div>
        
        <script>
            function toggleFacultyField() {
                var role = document.getElementById('role');
                if (!role) return;

                var facultyField = document.getElementById('facultyField');
                var facultySelect = document.getElementById('facultyId');

                if (role.value === 'ACADEMIC_LEADER' || role.value === 'LECTURER') {
                    facultyField.style.display = 'block';
                    facultySelect.required = true;
                } else {
                    facultyField.style.display = 'none';
                    facultySelect.required = false;
                    facultySelect.value = '';
                }
            }
            
            function confirmDelete(userId, userName) {
                document.getElementById('deleteUserId').value = userId;
                document.getElementById('deleteUserName').textContent = userName;
                document.getElementById('adminPassword').value = '';
                document.getElementById('deleteModal').style.display = 'block';
            }
            
            function closeDeleteModal() {
                document.getElementById('deleteModal').style.display = 'none';
            }
            
            // Run on page load to show faculty field if editing Academic Leader or Lecturer
            window.onload = function() {
                toggleFacultyField();
            };
        </script>
    </body>
</html>