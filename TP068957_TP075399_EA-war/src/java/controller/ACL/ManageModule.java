package controller.ACL;

import java.io.IOException;
import java.io.PrintWriter;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.MyFaculty;
import model.MyFacultyFacade;
import model.MyLecturer;
import model.MyModule;
import model.MyModuleFacade;
import model.MyUserFacade;

/**
 *
 * @author Charlotte Goh
 */
public class ManageModule extends HttpServlet {

    @EJB
    private MyUserFacade myUserFacade;

    @EJB
    private MyFacultyFacade myFacultyFacade;

    @EJB
    private MyModuleFacade myModuleFacade;

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        
        String action = request.getParameter("action");

        if (action == null) {
            response.sendRedirect(request.getContextPath() + "/ACL/manageModule.jsp");
            return;
        }
        
        try (PrintWriter out = response.getWriter()) {
            try {
                switch (action) {
                    case "create":
                        createModule(request, response, out);
                        break;
                    case "update":
                        updateModule(request, response, out);
                        break;
                    case "delete":
                        deleteModule(request, response, out);
                        break;
                    default:
                        response.sendRedirect(request.getContextPath() + "/ACL/manageModule.jsp");
                        break;
                }
            } catch (Exception e) {
                request.getRequestDispatcher("/ACL/manageModule.jsp").include(request, response);
                out.println("<br><p style='color:red;'>Error: " + e.getMessage() + "</p>");
            }
        }
    }
    
    // ========== CREATE MODULE ==========
    private void createModule(HttpServletRequest request, HttpServletResponse response, PrintWriter out)
            throws Exception {
        HttpSession session = request.getSession();
        String userFacultyId = (String) session.getAttribute("userFacultyId");

        String moduleId = request.getParameter("moduleId");
        String moduleName = request.getParameter("moduleName");
        Integer creditHours = Integer.parseInt(request.getParameter("creditHours"));
        String lecturerId = request.getParameter("lecturerId");
        String moduleDesc = request.getParameter("moduleDesc");

        // Check if module ID already exists
        if (myModuleFacade.moduleIdExists(moduleId)) {
            request.getRequestDispatcher("/ACL/manageModule.jsp").include(request, response);
            out.println("<br><p style='color:red;'>Create failed: Module ID " + moduleId + " already exists!</p>");
            return;
        }

        // Get faculty
        MyFaculty faculty = myFacultyFacade.find(userFacultyId);
        if (faculty == null) {
            request.getRequestDispatcher("/ACL/manageModule.jsp").include(request, response);
            out.println("<br><p style='color:red;'>Create failed: Faculty not found!</p>");
            return;
        }
        
        // Validate word count (optional server-side validation)
        if (moduleDesc != null && !moduleDesc.trim().isEmpty()) {
            int wordCount = moduleDesc.trim().split("\\s+").length;
            if (wordCount > 200) {
                request.getRequestDispatcher("/ACL/manageModule.jsp").include(request, response);
                out.println("<br><p style='color:red;'>Create failed: Description exceeds 200 words!</p>");
                return;
            }
        }

        // Create new module
        MyModule newModule = new MyModule(moduleId, moduleName, creditHours, moduleDesc);
        newModule.setFaculty(faculty);

        // Assign lecturer if selected
        if (lecturerId != null && !lecturerId.trim().isEmpty()) {
            MyLecturer lecturer = (MyLecturer) myUserFacade.find(lecturerId);
            if (lecturer != null) {
                newModule.setAssignedLecturer(lecturer);
            }
        } else {
            newModule.setAssignedLecturer(null);
        }

        myModuleFacade.create(newModule);

        String message = "Module " + moduleId + " (" + moduleName + ") created successfully!";
        if (lecturerId != null && !lecturerId.trim().isEmpty()) {
            MyLecturer lecturer = (MyLecturer) myUserFacade.find(lecturerId);
            if (lecturer != null) {
                message += " Assigned to: " + lecturer.getFullName();
            }
        }

        request.getRequestDispatcher("/ACL/manageModule.jsp").include(request, response);
        out.println("<br><p style='color:green;'>" + message + "</p>");
    }

    // ========== UPDATE MODULE ==========
    private void updateModule(HttpServletRequest request, HttpServletResponse response, PrintWriter out)
            throws Exception {
        String moduleId = request.getParameter("moduleId");
        String moduleName = request.getParameter("moduleName");
        Integer creditHours = Integer.parseInt(request.getParameter("creditHours"));
        String lecturerId = request.getParameter("lecturerId");
        String moduleDesc = request.getParameter("moduleDesc");

        // Find existing module
        MyModule existingModule = myModuleFacade.find(moduleId);
        if (existingModule == null) {
            request.getRequestDispatcher("/ACL/manageModule.jsp").include(request, response);
            out.println("<br><p style='color:red;'>Update failed: Module not found!</p>");
            return;
        }
        
        // Validate word count
        if (moduleDesc != null && !moduleDesc.trim().isEmpty()) {
            int wordCount = moduleDesc.trim().split("\\s+").length;
            if (wordCount > 200) {
                request.getRequestDispatcher("/ACL/manageModule.jsp?editId=" + moduleId).include(request, response);
                out.println("<br><p style='color:red;'>Update failed: Description exceeds 200 words!</p>");
                return;
            }
        }

        // Update module fields
        existingModule.setModuleName(moduleName);
        existingModule.setCreditHours(creditHours);
        existingModule.setModuleDesc(moduleDesc);

        // Update assigned lecturer
        if (lecturerId != null && !lecturerId.trim().isEmpty()) {
            MyLecturer lecturer = (MyLecturer) myUserFacade.find(lecturerId);
            existingModule.setAssignedLecturer(lecturer);
        } else {
            existingModule.setAssignedLecturer(null);
        }

        myModuleFacade.edit(existingModule);

        String message = "Module " + moduleId + " updated successfully!";
        if (lecturerId != null && !lecturerId.trim().isEmpty()) {
            MyLecturer lecturer = (MyLecturer) myUserFacade.find(lecturerId);
            if (lecturer != null) {
                message += " Assigned to: " + lecturer.getFullName();
            }
        } else {
            message += " Lecturer: NA";
        }

        request.getRequestDispatcher("/ACL/manageModule.jsp").include(request, response);
        out.println("<br><p style='color:green;'>" + message + "</p>");
    }

    // ========== DELETE MODULE ==========
    private void deleteModule(HttpServletRequest request, HttpServletResponse response, PrintWriter out)
            throws Exception {
        String moduleId = request.getParameter("moduleId");

        // Find existing module
        MyModule existingModule = myModuleFacade.find(moduleId);
        if (existingModule == null) {
            request.getRequestDispatcher("/ACL/manageModule.jsp").include(request, response);
            out.println("<br><p style='color:red;'>Delete failed: Module not found!</p>");
            return;
        }

        String moduleName = existingModule.getModuleName();

        // Delete module
        myModuleFacade.remove(existingModule);

        request.getRequestDispatcher("/ACL/manageModule.jsp").include(request, response);
        out.println("<br><p style='color:green;'>Module " + moduleId + " (" + moduleName + ") deleted successfully!</p>");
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
