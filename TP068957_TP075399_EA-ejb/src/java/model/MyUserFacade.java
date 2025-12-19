package model;

import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

/**
 *
 * @author Charlotte Goh
 */
@Stateless
public class MyUserFacade extends AbstractFacade<MyUser> {

    @PersistenceContext(unitName = "TP068957_TP075399_EA-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public MyUserFacade() {
        super(MyUser.class);
    }
    
    // Check if user ID (email) is already registered
   public boolean userExists(String userId) {
       return em.find(MyUser.class, userId) != null;
   }

   // Check if IC number is already registered
   public boolean icExists(String icNumber) {
       try {
           Query query = em.createQuery(
               "SELECT u FROM MyUser u WHERE u.icNumber = :ic");
           query.setParameter("ic", icNumber);
           query.getSingleResult();
           return true;
       } catch (NoResultException e) {
           return false;
       }
   }
    
    // Search users by any string field except password (partial match)
    public List<MyUser> searchUsers(String searchTerm) {
        return searchByAnyField(searchTerm, "password", "homeAddress");
    }
    
    // Get number of users from that role find
    public int countUsersByRole(String role) {
        Query query = em.createQuery(
            "SELECT COUNT(u) FROM MyUser u WHERE u.role = :role");
        query.setParameter("role", role);
        return ((Long) query.getSingleResult()).intValue();
    }
    
    // Get Academic Leaders by faculty ID
    public MyAcademicLeader findAcademicLeaderByFacultyId(String facultyId) {
        try {
            Query query = em.createQuery(
                "SELECT a FROM MyAcademicLeader a WHERE a.faculty.facultyId = :facultyId");
            query.setParameter("facultyId", facultyId);
            query.setMaxResults(1);
            List<MyAcademicLeader> results = query.getResultList();
            return results.isEmpty() ? null : results.get(0);
        } catch (Exception e) {
            return null;
        }
    }
    
    // Get Lecturers by faculty ID
    public List<MyLecturer> findLecturersByFacultyId(String facultyId) {
        Query query = em.createQuery(
            "SELECT l FROM MyLecturer l WHERE l.faculty.facultyId = :facultyId ORDER BY l.fullName");
        query.setParameter("facultyId", facultyId);
        return query.getResultList();
    }

}
