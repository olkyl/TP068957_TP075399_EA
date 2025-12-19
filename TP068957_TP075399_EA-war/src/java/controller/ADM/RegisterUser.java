package controller.ADM;

import controller.UTIL.ValidationUtil;
import java.io.IOException;
import java.io.PrintWriter;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.MyAcademicLeader;
import model.MyAdmin;
import model.MyFaculty;
import model.MyFacultyFacade;
import model.MyLecturer;
import model.MyStudent;
import model.MyUser;
import model.MyUserFacade;

/**
 *
 * @author Charlotte Goh
 */
public class RegisterUser extends HttpServlet {

    @EJB
    private MyUserFacade myUserFacade;

    @EJB
    private MyFacultyFacade myFacultyFacade;

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            try {
                String email = ValidationUtil.formatEmail(request.getParameter("email"));
                String password = request.getParameter("password");
                String confirmPassword = request.getParameter("confirmPassword");
                String fullName = ValidationUtil.capitalizeFullName(request.getParameter("fullName"));
                String icNumber = ValidationUtil.formatIcNumber(request.getParameter("icNumber"));
                String gender = request.getParameter("gender");
                String phoneContact = ValidationUtil.formatPhoneNumber(request.getParameter("phoneContact"));
                String homeAddress = request.getParameter("homeAddress");
                String role = request.getParameter("role");
                String facultyId = request.getParameter("facultyId");

                // Validate required fields
                String fieldError = ValidationUtil.validateRegistrationFields(email, password, 
                        fullName, icNumber, gender, phoneContact, homeAddress);
                if (fieldError != null) {
                    throw new Exception(fieldError);
                }

                // Validate password match
                String passwordError = ValidationUtil.validatePasswordMatch(password, confirmPassword);
                if (passwordError != null) {
                    throw new Exception(passwordError);
                }

                // Validate role
                String roleError = ValidationUtil.validateRole(role);
                if (roleError != null) {
                    throw new Exception(roleError);
                }

                // Validate email exists
                String emailError = ValidationUtil.validateEmailExists(email, myUserFacade);
                if (emailError != null) {
                    throw new Exception(emailError);
                }

                // Validate IC exists
                String icError = ValidationUtil.validateIcExists(icNumber, myUserFacade);
                if (icError != null) {
                    throw new Exception(icError);
                }

                // Validate faculty required for Academic Leader / Lecturer
                String facultyError = ValidationUtil.validateFacultyRequired(role, facultyId);
                if (facultyError != null) {
                    throw new Exception(facultyError);
                }

                // Create appropriate user type
                MyUser newUser;
                String successMessage = role;

                if (role.equals("ADMIN")) {
                    newUser = new MyAdmin(email, password, fullName, icNumber, gender, phoneContact, homeAddress, "ADMIN");

                } else if (role.equals("ACADEMIC_LEADER")) {
                    MyFaculty faculty = myFacultyFacade.find(facultyId);
                    if (faculty == null) {
                        throw new Exception("Faculty not found!");
                    }

                    MyAcademicLeader existingLeader = myUserFacade.findAcademicLeaderByFacultyId(facultyId);
                    if (existingLeader != null) {
                        throw new Exception("Faculty " + faculty.getFacultyName() + " already has an Academic Leader: " + existingLeader.getFullName());
                    }

                    MyAcademicLeader leader = new MyAcademicLeader(email, password, fullName, icNumber, gender, phoneContact, homeAddress, "ACADEMIC_LEADER");
                    leader.setFaculty(faculty);
                    newUser = leader;
                    successMessage = "Academic Leader of " + faculty.getFacultyName() + " faculty";

                } else if (role.equals("LECTURER")) {
                    MyFaculty faculty = myFacultyFacade.find(facultyId);
                    if (faculty == null) {
                        throw new Exception("Faculty not found!");
                    }

                    MyLecturer lecturer = new MyLecturer(email, password, fullName, icNumber, gender, phoneContact, homeAddress, "LECTURER");
                    lecturer.setFaculty(faculty);
                    newUser = lecturer;
                    successMessage = "Lecturer in " + faculty.getFacultyName() + " faculty";

                } else if (role.equals("STUDENT")) {
                    newUser = new MyStudent(email, password, fullName, icNumber, 
                            gender, phoneContact, homeAddress, "STUDENT");

                } else {
                    throw new Exception("Invalid user type!");
                }

                // Register user
                myUserFacade.create(newUser);

                request.getRequestDispatcher("/ADM/registerUser.jsp").include(request, response);
                out.println("<br><p style='color:green;'>Congratulations! User " + fullName + " (" + email + ") has been registered successfully as " + successMessage + "!</p>");

            } catch (Exception e) {
                request.getRequestDispatcher("/ADM/registerUser.jsp").include(request, response);
                out.println("<br><p style='color:red;'>Registration failed: " + e.getMessage() + "</p>");
            }
        }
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