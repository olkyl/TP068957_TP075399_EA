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
public class MyModuleFacade extends AbstractFacade<MyModule> {

    @PersistenceContext(unitName = "TP068957_TP075399_EA-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public MyModuleFacade() {
        super(MyModule.class);
    }
    
    // Check if module ID already exists
    public boolean moduleIdExists(String moduleId) {
        return em.find(MyModule.class, moduleId) != null;
    }

    // Get modules by faculty
    public List<MyModule> findByFaculty(MyFaculty faculty) {
        Query query = em.createQuery(
            "SELECT m FROM MyModule m WHERE m.faculty = :faculty ORDER BY m.moduleId");
        query.setParameter("faculty", faculty);
        return query.getResultList();
    }

    // Get modules by faculty ID
    public List<MyModule> findByFacultyId(String facultyId) {
        Query query = em.createQuery(
            "SELECT m FROM MyModule m WHERE m.faculty.facultyId = :facultyId ORDER BY m.moduleId");
        query.setParameter("facultyId", facultyId);
        return query.getResultList();
    }

    public List<MyModule> searchModulesByFaculty(String searchTerm, String facultyId) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return findByFacultyId(facultyId);
        }

        String searchPattern = "%" + searchTerm.toLowerCase() + "%";

        Query query = em.createQuery(
            "SELECT m FROM MyModule m WHERE m.faculty.facultyId = :facultyId " +
            "AND (LOWER(m.moduleId) LIKE :search " +
            "OR LOWER(m.moduleName) LIKE :search " +
            "OR LOWER(m.moduleDesc) LIKE :search) " +
            "ORDER BY m.moduleId");
        query.setParameter("facultyId", facultyId);
        query.setParameter("search", searchPattern);
        return query.getResultList();
    }
    
    public List<MyModule> findByLecturer(MyLecturer lecturer) {
        Query query = em.createQuery(
            "SELECT m FROM MyModule m WHERE m.assignedLecturer = :lecturer ORDER BY m.moduleId");
        query.setParameter("lecturer", lecturer);
        return query.getResultList();
    }
    
}
