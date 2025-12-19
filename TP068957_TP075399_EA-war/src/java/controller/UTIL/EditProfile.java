package controller.UTIL;

import java.io.IOException;
import java.io.PrintWriter;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.MyUser;
import model.MyUserFacade;

/**
 *
 * @author Charlotte Goh
 */
public class EditProfile extends HttpServlet {

    @EJB
    private MyUserFacade myUserFacade;

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        
        HttpSession session = request.getSession();
        String userRole = (String) session.getAttribute("userRole");
        
        // Determine JSP path based on role
        String jspPath = "/UTIL/editProfile.jsp";
        String homePath = getHomePath(userRole, request);

        String action = request.getParameter("action");

        if (action == null) {
            response.sendRedirect(request.getContextPath() + jspPath);
            return;
        }

        try (PrintWriter out = response.getWriter()) {
            try {
                if (action.equals("update")) {
                    updateProfile(request, response, out, jspPath);
                } else {
                    response.sendRedirect(request.getContextPath() + jspPath);
                }
            } catch (Exception e) {
                request.getRequestDispatcher(jspPath).include(request, response);
                out.println("<br><p style='color:red;'>Error: " + e.getMessage() + "</p>");
            }
        }
    }
    
    private void updateProfile(HttpServletRequest request, HttpServletResponse response, 
            PrintWriter out, String jspPath) throws Exception {
        
        HttpSession session = request.getSession();
        String userId = (String) session.getAttribute("userId");

        // Get form parameters
        String fullName = ValidationUtil.capitalizeFullName(request.getParameter("fullName"));
        String icNumber = ValidationUtil.formatIcNumber(request.getParameter("icNumber"));
        String gender = request.getParameter("gender");
        String phoneContact = ValidationUtil.formatPhoneNumber(request.getParameter("phoneContact"));
        String homeAddress = request.getParameter("homeAddress");
        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        // Find current user (works for any subclass)
        MyUser user = myUserFacade.find(userId);
        if (user == null) {
            throw new Exception("User not found!");
        }

        // Validate required fields
        String fieldError = ValidationUtil.validateProfileFields(fullName, icNumber, gender, phoneContact, homeAddress);
        if (fieldError != null) {
            throw new Exception(fieldError);
        }

        // Validate IC number uniqueness
        String icError = ValidationUtil.validateIcNumber(user, icNumber, myUserFacade);
        if (icError != null) {
            throw new Exception(icError);
        }

        // Validate password change (if attempting to change)
        String passwordError = ValidationUtil.validatePasswordChange(user, currentPassword, newPassword, confirmPassword);
        if (passwordError != null) {
            throw new Exception(passwordError);
        }

        // Update password if provided
        if (newPassword != null && !newPassword.trim().isEmpty()) {
            user.setPassword(newPassword);
        }

        // Update profile fields
        user.setFullName(fullName);
        user.setIcNumber(icNumber);
        user.setGender(gender);
        user.setPhoneContact(phoneContact);
        user.setHomeAddress(homeAddress);

        // Save changes
        myUserFacade.edit(user);

        // Update session with new name
        session.setAttribute("userName", fullName);

        request.getRequestDispatcher(jspPath).include(request, response);
        out.println("<br><p style='color:green;'>Profile updated successfully!</p>");
    }

    /**
     * Get home path based on user role
     */
    private String getHomePath(String userRole, HttpServletRequest request) {
        String contextPath = request.getContextPath();
        
        if ("ACADEMIC_LEADER".equals(userRole)) {
            return contextPath + "/ACL/home.jsp";
        } else if ("LECTURER".equals(userRole)) {
            return contextPath + "/LECT/home.jsp";
        } else if ("STUDENT".equals(userRole)) {
            return contextPath + "/STU/home.jsp";
        }
        return contextPath + "/UTIL/login.jsp";
    }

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
