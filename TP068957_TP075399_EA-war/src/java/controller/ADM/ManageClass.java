package controller.ADM;

import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.MyAcademicLeader;
import model.MyClass;
import model.MyClassFacade;
import model.MyModule;
import model.MyModuleFacade;

/**
 *
 * @author Charlotte Goh
 */
public class ManageClass extends HttpServlet {

    @EJB
    private MyModuleFacade myModuleFacade;

    @EJB
    private MyClassFacade myClassFacade;

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        
        String action = request.getParameter("action");
        
        if (action == null) {
            response.sendRedirect(request.getContextPath() + "/ADM/manageClass.jsp");
            return;
        }
        
        try (PrintWriter out = response.getWriter()) {
            try {
                switch (action) {
                    case "create":
                        createClass(request, response, out);
                        break;
                    case "update":
                        updateClass(request, response, out);
                        break;
                    case "delete":
                        deleteClass(request, response, out);
                        break;
                    default:
                        response.sendRedirect(request.getContextPath() + "/ADM/manageClass.jsp");
                        break;
                }
            } catch (Exception e) {
                request.getRequestDispatcher("/ADM/manageClass.jsp").include(request, response);
                out.println("<br><p style='color:red;'>Error: " + e.getMessage() + "</p>");
            }
        }
    }
    
    // ========== CREATE CLASS ==========
    private void createClass(HttpServletRequest request, HttpServletResponse response, PrintWriter out)
            throws Exception {
        String classId = request.getParameter("classId");
        String className = request.getParameter("className");
        String moduleId = request.getParameter("moduleId");
        String commenceDateStr = request.getParameter("commenceDate");
        Integer classSize = Integer.parseInt(request.getParameter("classSize"));

        // Check if class ID already exists
        if (myClassFacade.classIdExists(classId)) {
            request.getRequestDispatcher("/ADM/manageClass.jsp").include(request, response);
            out.println("<br><p style='color:red;'>Create failed: Class ID " + classId + " already exists!</p>");
            return;
        }

        // Validate class size
        String sizeError = myClassFacade.validateClassSize(classSize);
        if (sizeError != null) {
            request.getRequestDispatcher("/ADM/manageClass.jsp").include(request, response);
            out.println("<br><p style='color:red;'>Create failed: " + sizeError + "</p>");
            return;
        }

        // Validate module selected
        if (moduleId == null || moduleId.trim().isEmpty()) {
            request.getRequestDispatcher("/ADM/manageClass.jsp").include(request, response);
            out.println("<br><p style='color:red;'>Create failed: Please select a Module!</p>");
            return;
        }

        // Parse date
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date commenceDate = sdf.parse(commenceDateStr);

        // Create new class
        MyClass newClass = new MyClass(classId, className, commenceDate, classSize);

        // Set module
        MyModule module = myModuleFacade.find(moduleId);
        if (module != null) {
            newClass.setModule(module);
        } else {
            request.getRequestDispatcher("/ADM/manageClass.jsp").include(request, response);
            out.println("<br><p style='color:red;'>Create failed: Module not found!</p>");
            return;
        }

        myClassFacade.create(newClass);

        request.getRequestDispatcher("/ADM/manageClass.jsp").include(request, response);
        out.println("<br><p style='color:green;'>Class " + classId + " (" + className + ") created successfully!</p>");
    }

    // ========== UPDATE CLASS ==========
    private void updateClass(HttpServletRequest request, HttpServletResponse response, PrintWriter out)
            throws Exception {
        String classId = request.getParameter("classId");
        String className = request.getParameter("className");
        String moduleId = request.getParameter("moduleId");
        String commenceDateStr = request.getParameter("commenceDate");
        Integer classSize = Integer.parseInt(request.getParameter("classSize"));

        // Find existing class
        MyClass existingClass = myClassFacade.find(classId);
        if (existingClass == null) {
            request.getRequestDispatcher("/ADM/manageClass.jsp").include(request, response);
            out.println("<br><p style='color:red;'>Update failed: Class not found!</p>");
            return;
        }

        // Validate class size
        String sizeError = myClassFacade.validateClassSize(classSize);
        if (sizeError != null) {
            request.getRequestDispatcher("/ADM/manageClass.jsp?editId=" + classId).include(request, response);
            out.println("<br><p style='color:red;'>Update failed: " + sizeError + "</p>");
            return;
        }

        // Validate module selected
        if (moduleId == null || moduleId.trim().isEmpty()) {
            request.getRequestDispatcher("/ADM/manageClass.jsp?editId=" + classId).include(request, response);
            out.println("<br><p style='color:red;'>Update failed: Please select a Module!</p>");
            return;
        }

        // Parse date
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date commenceDate = sdf.parse(commenceDateStr);

        // Update class
        existingClass.setClassName(className);
        existingClass.setCommenceDate(commenceDate);
        existingClass.setClassSize(classSize);

        // Set module
        MyModule module = myModuleFacade.find(moduleId);
        if (module != null) {
            existingClass.setModule(module);
        }

        myClassFacade.edit(existingClass);

        request.getRequestDispatcher("/ADM/manageClass.jsp").include(request, response);
        out.println("<br><p style='color:green;'>Class " + classId + " updated successfully!</p>");
    }

    // ========== DELETE CLASS ==========
    private void deleteClass(HttpServletRequest request, HttpServletResponse response, PrintWriter out)
            throws Exception {
        String classId = request.getParameter("classId");

        // Find existing class
        MyClass existingClass = myClassFacade.find(classId);
        if (existingClass == null) {
            request.getRequestDispatcher("/ADM/manageClass.jsp").include(request, response);
            out.println("<br><p style='color:red;'>Delete failed: Class not found!</p>");
            return;
        }

        String className = existingClass.getClassName();

        // Delete class
        myClassFacade.remove(existingClass);

        request.getRequestDispatcher("/ADM/manageClass.jsp").include(request, response);
        out.println("<br><p style='color:green;'>Class " + classId + " (" + className + ") deleted successfully!</p>");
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
