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
public class MyClassFacade extends AbstractFacade<MyClass> {

    @PersistenceContext(unitName = "TP068957_TP075399_EA-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public MyClassFacade() {
        super(MyClass.class);
    }
    
    //Check if class ID already exists
    public boolean classIdExists(String classId) {
        return em.find(MyClass.class, classId) != null;
    }

    // Search classes by any field (partial match)
    public List<MyClass> searchClasses(String searchTerm) {
        return searchByAnyField(searchTerm);
    }

    // Validate class size (1-10)
    public String validateClassSize(Integer classSize) {
        if (classSize == null) {
            return "Class size is required!";
        }
        if (classSize < 1) {
            return "Class size must be at least 1!";
        }
        if (classSize > 10) {
            return "Class size cannot exceed 10!";
        }
        return null; // Valid
    }
    
    /**
     * Count students currently enrolled in a class
     */
    public int countEnrolledStudents(String classId) {
        Query query = em.createQuery(
            "SELECT COUNT(s) FROM MyStudent s WHERE s.enrolledClass.classId = :classId");
        query.setParameter("classId", classId);
        Long count = (Long) query.getSingleResult();
        return count.intValue();
    }
    
    /**
     * Check if class has available slots
     */
    public boolean hasAvailableSlots(String classId) {
        MyClass myClass = em.find(MyClass.class, classId);
        if (myClass == null) {
            return false;
        }
        int enrolled = countEnrolledStudents(classId);
        return enrolled < myClass.getClassSize();
    }
    
    /**
     * Get available slots count
     */
    public int getAvailableSlots(String classId) {
        MyClass myClass = em.find(MyClass.class, classId);
        if (myClass == null) {
            return 0;
        }
        int enrolled = countEnrolledStudents(classId);
        return myClass.getClassSize() - enrolled;
    }
    
}
