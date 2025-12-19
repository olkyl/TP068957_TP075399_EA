<%-- 
    Document   : enrollStudents
    Created on : Dec 19, 2025, 9:02:34 PM
    Author     : Charlotte Goh
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ page import="java.util.List" %>
<%@ page import="model.MyClass" %>
<%@ page import="model.MyClassFacade" %>
<%@ page import="model.MyStudent" %>
<%@ page import="model.MyStudentFacade" %>
<%@ page import="controller.UTIL.ValidationUtil" %>
<%@ page import="javax.naming.InitialContext" %>

<%
    // Lookup facades
    InitialContext ic = new InitialContext();
    MyClassFacade myClassFacade = (MyClassFacade) ic.lookup(
        "java:global/TP068957_TP075399_EA/TP068957_TP075399_EA-ejb/MyClassFacade");
    MyStudentFacade myStudentFacade = (MyStudentFacade) ic.lookup(
        "java:global/TP068957_TP075399_EA/TP068957_TP075399_EA-ejb/MyStudentFacade");

    // Get all classes
    String searchTerm = request.getParameter("searchTerm");
    if (searchTerm == null) searchTerm = "";
    
    List<MyClass> classList = myClassFacade.searchClasses(searchTerm);
    request.setAttribute("classList", classList);
    request.setAttribute("searchTerm", searchTerm);
    
    // Get selected class (if any)
    String selectedClassId = request.getParameter("classId");
    if (selectedClassId != null && !selectedClassId.trim().isEmpty()) {
        MyClass selectedClass = myClassFacade.find(selectedClassId);
        request.setAttribute("selectedClass", selectedClass);
        
        if (selectedClass != null) {
            // Get enrolled students for this class
            List<MyStudent> enrolledStudents = myStudentFacade.findStudentsByClass(selectedClassId);
            request.setAttribute("enrolledStudents", enrolledStudents);
            
            // Get current enrollment count
            int currentEnrollment = myStudentFacade.countStudentsByClass(selectedClassId);
            request.setAttribute("currentEnrollment", currentEnrollment);
            
            // Use ValidationUtil to check capacity
            int maxCapacity = selectedClass.getClassSize();
            int availableSlots = ValidationUtil.getAvailableSlots(currentEnrollment, maxCapacity);
            boolean isClassFull = ValidationUtil.isClassFull(currentEnrollment, maxCapacity);
            
            request.setAttribute("availableSlots", availableSlots);
            request.setAttribute("isClassFull", isClassFull);
        }
    }
    
    // Get unenrolled students (for the enrollment modal)
    List<MyStudent> unenrolledStudents = myStudentFacade.findUnenrolledStudents();
    request.setAttribute("unenrolledStudents", unenrolledStudents);
%>

<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Student Enrollment Page</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/enroll-Students.css">
    </head>
    <body>
        <%@ include file="navigation.jsp" %> 
        
        <h2>Student Enrollment</h2>
        
        <%-- Success/Error Messages --%>
        <c:if test="${not empty param.success}">
            <p class="msg-success">${param.success}</p>
        </c:if>
        <c:if test="${not empty param.error}">
            <p class="msg-error">${param.error}</p>
        </c:if>
        
        <div class="enrollment-container">
            <%-- Left Panel: Class List --%>
            <div class="class-list-panel">
                <h3>Classes</h3>
                
                <%-- Search Form --%>
                <form action="${pageContext.request.contextPath}/ADM/enrollStudents.jsp" method="GET">
                    <p>
                        <input type="text" name="searchTerm" size="18" 
                               placeholder="Search classes..." 
                               value="${searchTerm}">
                        <button type="submit">Search</button>
                    </p>
                </form>
                
                <%-- Class List --%>
                <c:if test="${not empty classList}">
                    <c:forEach var="cls" items="${classList}">
                        <%
                            // Get enrollment count for each class
                            MyClass currentClass = (MyClass) pageContext.getAttribute("cls");
                            int enrolled = myStudentFacade.countStudentsByClass(currentClass.getClassId());
                            boolean isFull = ValidationUtil.isClassFull(enrolled, currentClass.getClassSize());
                            pageContext.setAttribute("enrolledCount", enrolled);
                            pageContext.setAttribute("isFull", isFull);
                        %>
                        <a href="${pageContext.request.contextPath}/ADM/enrollStudents.jsp?classId=${cls.classId}" class="class-item-link">
                            <div class="class-item ${selectedClass.classId == cls.classId ? 'selected' : ''}">
                                <div class="class-item-id">${cls.classId}</div>
                                <div class="class-item-name">${cls.className}</div>
                                <div class="class-item-enrollment ${isFull ? 'full' : ''}">
                                    ${enrolledCount} / ${cls.classSize}
                                    <c:if test="${isFull}"> (Full)</c:if>
                                </div>
                            </div>
                        </a>
                    </c:forEach>
                </c:if>
                
                <c:if test="${empty classList}">
                    <p class="msg-warning">No classes found.</p>
                </c:if>
            </div>
            
            <%-- Right Panel: Class Details --%>
            <div class="class-details-panel">
                <c:if test="${empty selectedClass}">
                    <div class="no-selection">
                        <h3>Select a Class</h3>
                        <p>Click on a class from the list to view details and manage enrollments.</p>
                    </div>
                </c:if>
                
                <c:if test="${not empty selectedClass}">
                    <h3>Class Details</h3>
                    
                    <%-- Class Information --%>
                    <div class="class-info-grid">
                        <div class="class-info-label">Class ID:</div>
                        <div class="class-info-value">${selectedClass.classId}</div>
                        
                        <div class="class-info-label">Class Name:</div>
                        <div class="class-info-value">${selectedClass.className}</div>
                        
                        <div class="class-info-label">Module:</div>
                        <div class="class-info-value">${selectedClass.moduleIdDisplay} - ${selectedClass.moduleName}</div>
                        
                        <div class="class-info-label">Commence Date:</div>
                        <div class="class-info-value">
                            <fmt:formatDate value="${selectedClass.commenceDate}" pattern="dd/MM/yyyy"/>
                        </div>
                    </div>
                    
                    <%-- Enrollment Status --%>
                    <div class="enrollment-status ${isClassFull ? 'full' : 'available'}">
                        <strong>Enrollment:</strong> ${currentEnrollment} / ${selectedClass.classSize} students
                        <c:if test="${not isClassFull}">
                            — ${availableSlots} slot(s) available
                        </c:if>
                        <c:if test="${isClassFull}">
                            — <strong>CLASS IS FULL</strong>
                        </c:if>
                    </div>
                    
                    <%-- Enrolled Students Table --%>
                    <h4>Enrolled Students</h4>
                    <c:if test="${not empty enrolledStudents}">
                        <table class="student-table">
                            <thead>
                                <tr>
                                    <th>No.</th>
                                    <th>Email</th>
                                    <th>Full Name</th>
                                    <th>IC Number</th>
                                    <th>Gender</th>
                                    <th>Phone</th>
                                    <th>Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="student" items="${enrolledStudents}" varStatus="status">
                                    <tr>
                                        <td>${status.index + 1}</td>
                                        <td>${student.id}</td>
                                        <td>${student.fullName}</td>
                                        <td>${student.icNumber}</td>
                                        <td>${student.gender}</td>
                                        <td>${student.phoneContact}</td>
                                        <td class="action-cell">
                                            <form action="${pageContext.request.contextPath}/ADM/EnrollStudent" method="POST" class="inline-form">
                                                <input type="hidden" name="action" value="unenroll">
                                                <input type="hidden" name="studentId" value="${student.id}">
                                                <input type="hidden" name="classId" value="${selectedClass.classId}">
                                                <button type="submit" class="btn-unenroll" 
                                                        onclick="return confirm('Remove ${student.fullName} from this class?');">
                                                    Remove
                                                </button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </c:if>
                    
                    <c:if test="${empty enrolledStudents}">
                        <p class="msg-warning">No students enrolled in this class yet.</p>
                    </c:if>
                    
                    <%-- Action Buttons --%>
                    <div class="button-container">
                        <c:if test="${not isClassFull}">
                            <button type="button" class="btn-enroll" onclick="openEnrollModal()">
                                + Enroll Students
                            </button>
                        </c:if>
                        <c:if test="${isClassFull}">
                            <a href="${pageContext.request.contextPath}/ADM/manageClass.jsp?editId=${selectedClass.classId}">
                                <button type="button" class="btn-edit">
                                    Edit Class
                                </button>
                            </a>
                        </c:if>
                    </div>
                </c:if>
            </div>
        </div>
        
        <%-- Enrollment Modal --%>
        <div id="enrollModal" class="modal-overlay">
            <div class="enroll-modal-content">
                <h3>Enroll Students to: ${selectedClass.className}</h3>
                
                <div class="modal-info">
                    <strong>Class:</strong> ${selectedClass.classId} - ${selectedClass.className} | 
                    <strong>Available Slots:</strong> ${availableSlots}
                </div>
                
                <c:if test="${empty unenrolledStudents}">
                    <p class="msg-warning">No available students to enroll. All students are already enrolled in classes.</p>
                    <div class="modal-buttons">
                        <button type="button" onclick="closeEnrollModal()">Close</button>
                    </div>
                </c:if>
                
                <c:if test="${not empty unenrolledStudents}">
                    <form action="${pageContext.request.contextPath}/ADM/EnrollStudent" method="POST" id="enrollForm">
                        <input type="hidden" name="action" value="enroll">
                        <input type="hidden" name="classId" value="${selectedClass.classId}">
                        
                        <p>
                            <span class="selected-count" id="selectedCount">Selected: 0 / ${availableSlots}</span>
                        </p>
                        
                        <div class="checkbox-table-container">
                            <table class="checkbox-table">
                                <thead>
                                    <tr>
                                        <th>
                                            <input type="checkbox" id="selectAll" onclick="toggleSelectAll(this, ${availableSlots})">
                                        </th>
                                        <th>Email</th>
                                        <th>Full Name</th>
                                        <th>IC Number</th>
                                        <th>Gender</th>
                                        <th>Phone</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="student" items="${unenrolledStudents}">
                                        <tr id="row-${student.id}">
                                            <td>
                                                <input type="checkbox" name="studentIds" value="${student.id}" 
                                                       onclick="updateSelectedCount(${availableSlots})">
                                            </td>
                                            <td>${student.id}</td>
                                            <td>${student.fullName}</td>
                                            <td>${student.icNumber}</td>
                                            <td>${student.gender}</td>
                                            <td>${student.phoneContact}</td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                        
                        <div class="modal-buttons">
                            <button type="button" onclick="closeEnrollModal()">Cancel</button>
                            <button type="submit" id="enrollBtn">Enroll Selected Students</button>
                        </div>
                    </form>
                </c:if>
            </div>
        </div>
        
        <script src="${pageContext.request.contextPath}/js/enroll-Students.js"></script>
    </body>
</html>