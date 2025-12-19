package controller.UTIL;

import java.io.IOException;
import java.io.PrintWriter;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.MyAcademicLeader;
import model.MyLecturer;
import model.MyUser;
import model.MyUserFacade;

/**
 *
 * @author Charlotte Goh
 */
public class Login extends HttpServlet {

    @EJB
    private MyUserFacade myUserFacade;
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            try {
                String email = ValidationUtil.formatEmail(request.getParameter("email"));
                String password = request.getParameter("password");
                // Find user by email
                MyUser user = myUserFacade.find(email);

                // Check if user exists and password matches
                if (user == null || !user.getPassword().equals(password)) {
                    throw new Exception("Invalid email or password!");
                }

                // Create session and store user info
                HttpSession session = request.getSession();
                session.setAttribute("user", user);
                session.setAttribute("userId", user.getId());
                session.setAttribute("userName", user.getFullName());
                session.setAttribute("userRole", user.getRole());

                // Redirect based on role
                String role = user.getRole();
                
                if (role.equals("ADMIN") || role.equals("SUPERADMIN")) {
                    response.sendRedirect(request.getContextPath() + "/ADM/home.jsp");
                } else if (role.equals("ACADEMIC_LEADER")) {
                    if (user instanceof MyAcademicLeader) {
                        MyAcademicLeader leader = (MyAcademicLeader) user;
                        if (leader.getFaculty() != null) {
                            session.setAttribute("userFaculty", leader.getFaculty().getFacultyName());
                            session.setAttribute("userFacultyId", leader.getFaculty().getFacultyId());
                        }
                    }
                    response.sendRedirect(request.getContextPath() + "/ACL/home.jsp");
                } else if (role.equals("LECTURER")) {
                    if (user instanceof MyLecturer) {
                        MyLecturer lecturer = (MyLecturer) user;
                        if (lecturer.getFaculty() != null) {
                            session.setAttribute("userFaculty", lecturer.getFaculty().getFacultyName());
                            session.setAttribute("userFacultyId", lecturer.getFaculty().getFacultyId());
                        }
                    }
                    response.sendRedirect(request.getContextPath() + "/LECT/home.jsp");
                } else if (role.equals("STUDENT")) {
                    response.sendRedirect(request.getContextPath() + "/STU/home.jsp");
                } else {
                    throw new Exception("Unknown user role!");
                }

            } catch (Exception e) {
                request.getRequestDispatcher("/UTIL/login.jsp").include(request, response);
                out.println("<br><p style='color:red;'>Login failed: " + e.getMessage() + "</p>");
            }
        }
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
