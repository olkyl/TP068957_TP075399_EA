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
    
}
