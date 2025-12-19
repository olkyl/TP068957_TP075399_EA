package controller.ADM;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.MyGradingSystem;
import model.MyGradingSystemFacade;

/**
 *
 * @author Charlotte Goh
 */
public class ManageGrading extends HttpServlet {

    @EJB
    private MyGradingSystemFacade myGradingSystemFacade;
    
    // Define grade order (highest to lowest)
    private static final String[] GRADE_ORDER = {"A+", "A", "B", "C", "D", "F"};

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        
        String action = request.getParameter("action");

        if (action == null) {
            response.sendRedirect(request.getContextPath() + "/ADM/manageGrading.jsp");
            return;
        }
        
        try (PrintWriter out = response.getWriter()) {
            try {
                // Collect new minMarks in grade order
                Double[] newMinMarks = new Double[GRADE_ORDER.length];
                Double[] newPoints = new Double[GRADE_ORDER.length];

                for (int i = 0; i < GRADE_ORDER.length; i++) {
                    newMinMarks[i] = Double.parseDouble(request.getParameter("minMark_" + GRADE_ORDER[i]));
                    newPoints[i] = Double.parseDouble(request.getParameter("point_" + GRADE_ORDER[i]));
                }

                // Validate order
                String error = myGradingSystemFacade.validateGradeOrder(GRADE_ORDER, newMinMarks);
                if (error != null) {
                    request.getRequestDispatcher("/ADM/manageGrading.jsp?edit=true").include(request, response);
                    out.println("<br><p style='color:red;'>Update failed: " + error + "</p>");
                    return;
                }
                
                // Validate point order
                String pointError = myGradingSystemFacade.validatePointOrder(GRADE_ORDER, newPoints);
                if (pointError != null) {
                    request.getRequestDispatcher("/ADM/manageGrading.jsp?edit=true").include(request, response);
                    out.println("<br><p style='color:red;'>Update failed: " + pointError + "</p>");
                    return;
                }

                // Update all grades
                for (int i = 0; i < GRADE_ORDER.length; i++) {
                    MyGradingSystem grade = myGradingSystemFacade.find(GRADE_ORDER[i]);
                    if (grade != null) {
                        grade.setMinMark(newMinMarks[i]);
                        grade.setPoint(newPoints[i]);
                        myGradingSystemFacade.edit(grade);
                    }
                }

                request.getRequestDispatcher("/ADM/manageGrading.jsp").include(request, response);
                out.println("<br><p style='color:green;'>Grading system updated successfully!</p>");

            } catch (Exception e) {
                request.getRequestDispatcher("/ADM/manageGrading.jsp?edit=true").include(request, response);
                out.println("<br><p style='color:red;'>Error: " + e.getMessage() + "</p>");
            }
        }
    }
    
    // ========== UPDATE ALL GRADES ==========
    private void updateAllGrades(HttpServletRequest request, HttpServletResponse response, PrintWriter out)
            throws ServletException, IOException {

        try {
                List<MyGradingSystem> gradeList = myGradingSystemFacade.findAll();

                // First pass: Validate all minMarks
                for (MyGradingSystem grade : gradeList) {
                    String gradeName = grade.getGrade();
                    Double newMinMark = Double.parseDouble(request.getParameter("minMark_" + gradeName));

                    if (myGradingSystemFacade.minMarkExists(gradeName, newMinMark)) {
                        request.getRequestDispatcher("/ADM/manageGrading.jsp?edit=true").include(request, response);
                        out.println("<br><p style='color:red;'>Update failed: Minimum mark " + newMinMark + 
                                " already exists for another grade!</p>");
                        return;
                    }
                }
                
                // Second pass: Update all grades
                for (MyGradingSystem grade : gradeList) {
                    String gradeName = grade.getGrade();
                    Double newMinMark = Double.parseDouble(request.getParameter("minMark_" + gradeName));
                    Double newPoint = Double.parseDouble(request.getParameter("point_" + gradeName));

                    grade.setMinMark(newMinMark);
                    grade.setPoint(newPoint);
                    myGradingSystemFacade.edit(grade);
                }

                request.getRequestDispatcher("/ADM/manageGrading.jsp").include(request, response);
                out.println("<br><p style='color:green;'>Grading system updated successfully!</p>");

            } catch (Exception e) {
                request.getRequestDispatcher("/ADM/manageGrading.jsp?edit=true").include(request, response);
                out.println("<br><p style='color:red;'>Error: " + e.getMessage() + "</p>");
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
