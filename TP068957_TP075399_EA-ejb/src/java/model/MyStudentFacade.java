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
public class MyStudentFacade extends AbstractFacade<MyStudent> {

    @PersistenceContext(unitName = "TP068957_TP075399_EA-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public MyStudentFacade() {
        super(MyStudent.class);
    }
    
    /**
     * Find all students enrolled in a specific class
     */
    public List<MyStudent> findStudentsByClass(String classId) {
        Query query = em.createQuery(
            "SELECT s FROM MyStudent s WHERE s.enrolledClass.classId = :classId ORDER BY s.fullName");
        query.setParameter("classId", classId);
        return query.getResultList();
    }
    
    /**
     * Find all students NOT enrolled in any class (available for enrollment)
     */
    public List<MyStudent> findUnenrolledStudents() {
        Query query = em.createQuery(
            "SELECT s FROM MyStudent s WHERE s.enrolledClass IS NULL ORDER BY s.fullName");
        return query.getResultList();
    }
    
    /**
     * Find all students (for admin view)
     */
    public List<MyStudent> findAllStudents() {
        Query query = em.createQuery(
            "SELECT s FROM MyStudent s ORDER BY s.fullName");
        return query.getResultList();
    }
    
    /**
     * Count students enrolled in a specific class
     */
    public int countStudentsByClass(String classId) {
        Query query = em.createQuery(
            "SELECT COUNT(s) FROM MyStudent s WHERE s.enrolledClass.classId = :classId");
        query.setParameter("classId", classId);
        Long count = (Long) query.getSingleResult();
        return count.intValue();
    }
    
    /**
     * Enroll a student in a class
     */
    public void enrollStudent(String studentId, MyClass myClass) {
        MyStudent student = em.find(MyStudent.class, studentId);
        if (student != null) {
            student.setEnrolledClass(myClass);
            em.merge(student);
        }
    }
    
    /**
     * Unenroll a student from their class
     */
    public void unenrollStudent(String studentId) {
        MyStudent student = em.find(MyStudent.class, studentId);
        if (student != null) {
            student.setEnrolledClass(null);
            em.merge(student);
        }
    }
    
    /**
     * Search students by name or email
     */
    public List<MyStudent> searchStudents(String searchTerm) {
        Query query = em.createQuery(
            "SELECT s FROM MyStudent s WHERE " +
            "LOWER(s.id) LIKE :term OR " +
            "LOWER(s.fullName) LIKE :term " +
            "ORDER BY s.fullName");
        query.setParameter("term", "%" + searchTerm.toLowerCase() + "%");
        return query.getResultList();
    }
    
    /**
     * Search unenrolled students by name or email
     */
    public List<MyStudent> searchUnenrolledStudents(String searchTerm) {
        Query query = em.createQuery(
            "SELECT s FROM MyStudent s WHERE s.enrolledClass IS NULL AND " +
            "(LOWER(s.id) LIKE :term OR LOWER(s.fullName) LIKE :term) " +
            "ORDER BY s.fullName");
        query.setParameter("term", "%" + searchTerm.toLowerCase() + "%");
        return query.getResultList();
    }
    
}
