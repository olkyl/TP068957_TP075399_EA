package model;

import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

/**
 *
 * @author Charlotte Goh
 */
@Stateless
public class MyGradingSystemFacade extends AbstractFacade<MyGradingSystem> {

    @PersistenceContext(unitName = "TP068957_TP075399_EA-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public MyGradingSystemFacade() {
        super(MyGradingSystem.class);
    }
    
    // Get all grades ordered by minMark descending (highest first)
    public List<MyGradingSystem> displayAllGrades() {
        Query query = em.createQuery(
            "SELECT g FROM MyGradingSystem g ORDER BY g.minMark DESC");
        return query.getResultList();
    }

    // Check if a minMark already exists for another grade
    public boolean minMarkExists(String currentGrade, Double minMark) {
        Query query = em.createQuery(
            "SELECT COUNT(g) FROM MyGradingSystem g WHERE g.minMark = :minMark AND g.grade != :grade");
        query.setParameter("minMark", minMark);
        query.setParameter("grade", currentGrade);
        return ((Long) query.getSingleResult()) > 0;
    }
    
    //Validate that minMarks are in correct order (A+ highest, F lowest)
   public String validateGradeOrder(String[] gradeOrder, Double[] newMinMarks) {
       // Check each grade's minMark is higher than the next
       for (int i = 0; i < newMinMarks.length - 1; i++) {
           if (newMinMarks[i] <= newMinMarks[i + 1]) {
               return "Grade " + gradeOrder[i] + " (" + newMinMarks[i] + 
                      ") must be higher than " + gradeOrder[i + 1] + " (" + newMinMarks[i + 1] + ")!";
           }
       }
       return null; // Valid
   }
   
   //Points can be equal (e.g., A+ and A both = 4.0), but not lower than next grade
   public String validatePointOrder(String[] gradeOrder, Double[] newPoints) {
       for (int i = 0; i < newPoints.length - 1; i++) {
           if (newPoints[i] < newPoints[i + 1]) {
               return "Grade " + gradeOrder[i] + " (" + newPoints[i] + 
                      " points) cannot be lower than " + gradeOrder[i + 1] + " (" + newPoints[i + 1] + " points)!";
           }
       }
       return null;
   }

    // Get grade by grade name
    public MyGradingSystem findByGrade(String grade) {
        return em.find(MyGradingSystem.class, grade);
    }

    // Calculate CGPA from average of points
    // public Double calculateCGPA() {}
    
}
