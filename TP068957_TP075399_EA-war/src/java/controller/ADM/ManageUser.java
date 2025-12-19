package controller.ADM;

import controller.UTIL.ValidationUtil;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.MyAcademicLeader;
import model.MyFaculty;
import model.MyFacultyFacade;
import model.MyLecturer;
import model.MyModule;
import model.MyModuleFacade;
import model.MyUser;
import model.MyUserFacade;

/**
 *
 * @author Charlotte Goh
 */
public class ManageUser extends HttpServlet {

    @EJB
    private MyModuleFacade myModuleFacade;

    @EJB
    private MyUserFacade myUserFacade;

    @EJB
    private MyFacultyFacade myFacultyFacade;

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        String action = request.getParameter("action");

        if (action == null) {
            action = "";
        }

        try (PrintWriter out = response.getWriter()) {
            try {
                switch (action) {
                    case "edit":
                        editUser(request, response);
                        break;
                    case "update":
                        updateUser(request, response, out);
                        break;
                    case "delete":
                        deleteUser(request, response, out);
                        break;
                    default:
                        response.sendRedirect(request.getContextPath() + "/ADM/manageUser.jsp");
                        break;
                }
            } catch (Exception e) {
                request.getRequestDispatcher("/ADM/manageUser.jsp").include(request, response);
                out.println("<br><p style='color:red;'>Error: " + e.getMessage() + "</p>");
            }
        }
    }

    // ========== EDIT USER (LOAD FORM) ==========
    private void editUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String userId = request.getParameter("userId");

        if (userId != null) {
            MyUser user = myUserFacade.find(userId);
            if (user != null) {
                request.setAttribute("editUser", user);

                // If Lecturer, get faculty ID
                if (user.getRole().equals("LECTURER") && user instanceof MyLecturer) {
                    MyLecturer lecturer = (MyLecturer) user;
                    if (lecturer.getFaculty() != null) {
                        request.setAttribute("editUserFacultyId", lecturer.getFaculty().getFacultyId());
                    }
                }

                // If Academic Leader, get faculty ID
                if (user.getRole().equals("ACADEMIC_LEADER") && user instanceof MyAcademicLeader) {
                    MyAcademicLeader leader = (MyAcademicLeader) user;
                    if (leader.getFaculty() != null) {
                        request.setAttribute("editUserFacultyId", leader.getFaculty().getFacultyId());
                    }
                }
            }
        }

        request.getRequestDispatcher("/ADM/manageUser.jsp").forward(request, response);
    }

    // ========== UPDATE USER ==========
    private void updateUser(HttpServletRequest request, HttpServletResponse response, PrintWriter out)
            throws ServletException, IOException {
        String userId = ValidationUtil.formatEmail(request.getParameter("userId"));
        String password = request.getParameter("password");
        String fullName = ValidationUtil.capitalizeFullName(request.getParameter("fullName"));
        String icNumber = ValidationUtil.formatIcNumber(request.getParameter("icNumber"));
        String gender = request.getParameter("gender");
        String phoneContact = ValidationUtil.formatPhoneNumber(request.getParameter("phoneContact"));
        String homeAddress = request.getParameter("homeAddress");
        String newRole = request.getParameter("role");
        String facultyId = request.getParameter("facultyId");

        MyUser user = myUserFacade.find(userId);
        if (user == null) {
            throw new RuntimeException("User not found!");
        }

        String currentRole = user.getRole();

        // ========== VALIDATION USING ValidationUtil ==========

        // Validate required profile fields
        String fieldError = ValidationUtil.validateProfileFields(fullName, icNumber, gender, phoneContact, homeAddress);
        if (fieldError != null) {
            request.getRequestDispatcher("/ADM/manageUser.jsp").include(request, response);
            out.println("<br><p style='color:red;'>Update failed: " + fieldError + "</p>");
            return;
        }

        // Validate IC uniqueness (exclude self)
        String icError = ValidationUtil.validateIcNumber(user, icNumber, myUserFacade);
        if (icError != null) {
            request.getRequestDispatcher("/ADM/manageUser.jsp").include(request, response);
            out.println("<br><p style='color:red;'>Update failed: " + icError + "</p>");
            return;
        }

        // Validate SUPERADMIN count
        String superAdminError = ValidationUtil.validateSuperAdminCount(currentRole, newRole, myUserFacade);
        if (superAdminError != null) {
            request.getRequestDispatcher("/ADM/manageUser.jsp").include(request, response);
            out.println("<br><p style='color:red;'>Update failed: " + superAdminError + "</p>");
            return;
        }

        // Validate faculty required for Academic Leader / Lecturer
        String facultyError = ValidationUtil.validateFacultyRequired(newRole, facultyId);
        if (facultyError != null) {
            request.getRequestDispatcher("/ADM/manageUser.jsp").include(request, response);
            out.println("<br><p style='color:red;'>Update failed: " + facultyError + "</p>");
            return;
        }

        // ========== UPDATE SECTION ==========

        // Update password (only if provided)
        if (password != null && !password.trim().isEmpty()) {
            user.setPassword(password);
        }

        // Update common fields
        user.setFullName(fullName);
        user.setIcNumber(icNumber);
        user.setGender(gender);
        user.setPhoneContact(phoneContact);
        user.setHomeAddress(homeAddress);
        user.setRole(newRole);

        // Update faculty for Lecturer
        if (newRole.equals("LECTURER") && user instanceof MyLecturer) {
            MyLecturer lecturer = (MyLecturer) user;
            MyFaculty faculty = myFacultyFacade.find(facultyId);
            lecturer.setFaculty(faculty);
        }

        // Update faculty for Academic Leader
        if (newRole.equals("ACADEMIC_LEADER") && user instanceof MyAcademicLeader) {
            MyAcademicLeader leader = (MyAcademicLeader) user;
            MyFaculty newFaculty = myFacultyFacade.find(facultyId);
            leader.setFaculty(newFaculty);
        }

        // Save user changes
        myUserFacade.edit(user);

        // Show success message
        request.getRequestDispatcher("/ADM/manageUser.jsp").include(request, response);
        out.println("<br><p style='color:green;'>User " + fullName + " updated successfully!</p>");
    }

    // ========== DELETE USER ==========
    private void deleteUser(HttpServletRequest request, HttpServletResponse response, PrintWriter out)
            throws ServletException, IOException {
        String userId = request.getParameter("userId");
        String adminPassword = request.getParameter("adminPassword");

        // Get current logged-in admin from session
        String currentUserId = (String) request.getSession().getAttribute("userId");

        if (currentUserId == null) {
            request.getRequestDispatcher("/ADM/manageUser.jsp").include(request, response);
            out.println("<br><p style='color:red;'>Delete failed: Session expired. Please login again.</p>");
            return;
        }

        // Get current user
        MyUser currentUser = myUserFacade.find(currentUserId);
        if (currentUser == null) {
            request.getRequestDispatcher("/ADM/manageUser.jsp").include(request, response);
            out.println("<br><p style='color:red;'>Delete failed: Current user not found!</p>");
            return;
        }

        // Validate admin password
        String passwordError = ValidationUtil.validateAdminPassword(currentUser, adminPassword);
        if (passwordError != null) {
            request.getRequestDispatcher("/ADM/manageUser.jsp").include(request, response);
            out.println("<br><p style='color:red;'>Delete failed: " + passwordError + "</p>");
            return;
        }

        // Find user to delete
        MyUser user = myUserFacade.find(userId);
        if (user == null) {
            request.getRequestDispatcher("/ADM/manageUser.jsp").include(request, response);
            out.println("<br><p style='color:red;'>Delete failed: User not found!</p>");
            return;
        }

        // Validate not deleting self
        String selfError = ValidationUtil.validateNotDeletingSelf(userId, currentUserId);
        if (selfError != null) {
            request.getRequestDispatcher("/ADM/manageUser.jsp").include(request, response);
            out.println("<br><p style='color:red;'>Delete failed: " + selfError + "</p>");
            return;
        }

        // Validate SUPERADMIN deletion
        String superAdminError = ValidationUtil.validateCanDeleteSuperAdmin(user, myUserFacade);
        if (superAdminError != null) {
            request.getRequestDispatcher("/ADM/manageUser.jsp").include(request, response);
            out.println("<br><p style='color:red;'>Delete failed: " + superAdminError + "</p>");
            return;
        }

        // ========== DELETE SECTION ==========

        String fullName = user.getFullName();

        // If Academic Leader, remove faculty relationship
        if (user instanceof MyAcademicLeader) {
            MyAcademicLeader leader = (MyAcademicLeader) user;

            // Remove leader's reference to faculty
            leader.setFaculty(null);
            myUserFacade.edit(leader);

            // Also check if any faculty points to this leader (bidirectional)
            MyFaculty faculty = myFacultyFacade.findByAcademicLeader(leader);
            if (faculty != null) {
                faculty.setCurrentAcademicLeader(null);
                myFacultyFacade.edit(faculty);
            }
        }

        // If Lecturer, remove faculty relationship and module assignments
        if (user instanceof MyLecturer) {
            MyLecturer lecturer = (MyLecturer) user;

            // Remove lecturer's reference to faculty
            lecturer.setFaculty(null);
            myUserFacade.edit(lecturer);

            // Remove lecturer from any assigned modules
            List<MyModule> assignedModules = myModuleFacade.findByLecturer(lecturer);
            for (MyModule module : assignedModules) {
                module.setAssignedLecturer(null);
                myModuleFacade.edit(module);
            }
        }

        // Delete user
        myUserFacade.remove(user);

        // Show success message
        request.getRequestDispatcher("/ADM/manageUser.jsp").include(request, response);
        out.println("<br><p style='color:green;'>User " + fullName + " deleted successfully!</p>");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
}