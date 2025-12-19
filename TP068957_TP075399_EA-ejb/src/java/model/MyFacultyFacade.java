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
public class MyFacultyFacade extends AbstractFacade<MyFaculty> {

    @PersistenceContext(unitName = "TP068957_TP075399_EA-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public MyFacultyFacade() {
        super(MyFaculty.class);
    }
    
    // Check if faculty ID already exists
    public boolean facultyIdExists(String facultyId) {
        return em.find(MyFaculty.class, facultyId) != null;
    }

    // Find faculty by name
    public MyFaculty findByName(String facultyName) {
        try {
            Query query = em.createQuery(
                "SELECT f FROM MyFaculty f WHERE f.facultyName = :name");
            query.setParameter("name", facultyName);
            query.setMaxResults(1);
            List<MyFaculty> results = query.getResultList();
            return results.isEmpty() ? null : results.get(0);
        } catch (Exception e) {
            return null;
        }
    }

    // Find faculty by academic leader
    public MyFaculty findByAcademicLeader(MyAcademicLeader leader) {
        try {
            Query query = em.createQuery(
                "SELECT f FROM MyFaculty f WHERE f.currentAcademicLeader = :leader");
            query.setParameter("leader", leader);
            query.setMaxResults(1);
            List<MyFaculty> results = query.getResultList();
            return results.isEmpty() ? null : results.get(0);
        } catch (Exception e) {
            return null;
        }
    }

    // Search faculties
    public List<MyFaculty> searchFaculties(String searchTerm) {
        return searchByAnyField(searchTerm);
    }
    
}
