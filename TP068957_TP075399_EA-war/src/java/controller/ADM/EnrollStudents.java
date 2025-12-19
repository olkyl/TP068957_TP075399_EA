package controller.ADM;

import controller.UTIL.ValidationUtil;
import java.io.IOException;
import java.io.PrintWriter;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.MyClass;
import model.MyClassFacade;
import model.MyStudent;
import model.MyStudentFacade;

/**
 *
 * @author Charlotte Goh
 */
public class EnrollStudents extends HttpServlet {

    @EJB
    private MyClassFacade myClassFacade;

    @EJB
    private MyStudentFacade myStudentFacade;

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        
        String action = request.getParameter("action");
        String classId = request.getParameter("classId");
        
        try (PrintWriter out = response.getWriter()) {
            if (action == null || classId == null) {
                response.sendRedirect(request.getContextPath() + "/ADM/enrollStudents.jsp");
                return;
            }
            
            switch (action) {
                case "enroll":
                    enrollStudents(request, response, out, classId);
                    break;
                case "unenroll":
                    unenrollStudent(request, response, out, classId);
                    break;
                default:
                    response.sendRedirect(request.getContextPath() + "/ADM/enrollStudents.jsp?classId=" + classId);
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/ADM/enrollStudents.jsp?classId=" + classId + "&error=An error occurred");
        }
    }
    
    /**
     * Enroll multiple students to a class
     */
    private void enrollStudents(HttpServletRequest request, HttpServletResponse response, 
                                PrintWriter out, String classId) throws Exception {
        // Get selected student IDs
        String[] studentIds = request.getParameterValues("studentIds");
        
        if (studentIds == null || studentIds.length == 0) {
            response.sendRedirect(request.getContextPath() + "/ADM/enrollStudents.jsp?classId=" + classId + 
                "&error=Please select at least one student to enroll!");
            return;
        }
        
        // Get the class
        MyClass myClass = myClassFacade.find(classId);
        if (myClass == null) {
            response.sendRedirect(request.getContextPath() + "/ADM/enrollStudents.jsp?error=Class not found!");
            return;
        }
        
        // Get current enrollment and max capacity
        int currentEnrollment = myStudentFacade.countStudentsByClass(classId);
        int maxCapacity = myClass.getClassSize();
        
        // Use ValidationUtil to validate enrollment capacity
        String validationError = ValidationUtil.validateEnrollmentCapacity(
            currentEnrollment, maxCapacity, studentIds.length);
        
        if (validationError != null) {
            response.sendRedirect(request.getContextPath() + "/ADM/enrollStudents.jsp?classId=" + classId + 
                "&error=" + java.net.URLEncoder.encode(validationError, "UTF-8"));
            return;
        }
        
        // Enroll each student
        int enrolledCount = 0;
        StringBuilder skippedStudents = new StringBuilder();
        
        for (String studentId : studentIds) {
            MyStudent student = myStudentFacade.find(studentId);
            if (student != null) {
                // Use ValidationUtil to check if student can be enrolled
                String studentError = ValidationUtil.validateStudentEnrollment(studentId, student.isEnrolled());
                
                if (studentError == null) {
                    student.setEnrolledClass(myClass);
                    myStudentFacade.edit(student);
                    enrolledCount++;
                } else {
                    if (skippedStudents.length() > 0) {
                        skippedStudents.append(", ");
                    }
                    skippedStudents.append(student.getFullName());
                }
            }
        }
        
        // Build success message
        String successMsg = "Successfully enrolled " + enrolledCount + " student(s)";
        if (skippedStudents.length() > 0) {
            successMsg += ". Skipped (already enrolled): " + skippedStudents.toString();
        }
        
        // Redirect with success message
        response.sendRedirect(request.getContextPath() + "/ADM/enrollStudents.jsp?classId=" + classId + 
            "&success=" + java.net.URLEncoder.encode(successMsg, "UTF-8"));
    }

    /**
     * Unenroll a student from a class
     */
    private void unenrollStudent(HttpServletRequest request, HttpServletResponse response, 
                                 PrintWriter out, String classId) throws Exception {
        String studentId = request.getParameter("studentId");
        
        if (studentId == null || studentId.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/ADM/enrollStudents.jsp?classId=" + classId + 
                "&error=Student ID is required!");
            return;
        }
        
        // Find the student
        MyStudent student = myStudentFacade.find(studentId);
        if (student == null) {
            response.sendRedirect(request.getContextPath() + "/ADM/enrollStudents.jsp?classId=" + classId + 
                "&error=Student not found!");
            return;
        }
        
        // Get student name before unenrolling
        String studentName = student.getFullName();
        
        // Unenroll the student
        student.setEnrolledClass(null);
        myStudentFacade.edit(student);
        
        // Redirect with success message
        String successMsg = studentName + " has been removed from the class";
        response.sendRedirect(request.getContextPath() + "/ADM/enrollStudents.jsp?classId=" + classId + 
            "&success=" + java.net.URLEncoder.encode(successMsg, "UTF-8"));
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
