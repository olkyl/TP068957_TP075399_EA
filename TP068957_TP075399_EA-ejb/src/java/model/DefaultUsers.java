package model;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.ejb.Singleton;
import javax.ejb.Startup;

/**
 * Creates some default data on application startup
 * @author Charlotte Goh
 */
@Singleton
@Startup
public class DefaultUsers {

    @EJB
    private MyFacultyFacade myFacultyFacade;

    @EJB
    private MyGradingSystemFacade myGradingSystemFacade;

    @EJB
    private MyUserFacade myUserFacade;

    @PostConstruct
    public void init() {
        // Create superadmin if not exists
        if (!myUserFacade.userExists("admin@admin.com")) {
            MySuperAdmin superAdmin = new MySuperAdmin(
                "admin@admin.com",
                "123", // password
                "Super Admin", // full name
                "000000000000", // ic
                "Male", // gender
                "000-0000000", // phone number
                "System", // home address
                "SUPERADMIN" // role
            );
            myUserFacade.create(superAdmin);
            System.out.println("=== SUPERADMIN CREATED ===");
        }
        
        // Create default grading system if not exists
        if (myGradingSystemFacade.findAll().isEmpty()) {
            myGradingSystemFacade.create(new MyGradingSystem("A+", 90.0, 4.0));
            myGradingSystemFacade.create(new MyGradingSystem("A", 80.0, 4.0));
            myGradingSystemFacade.create(new MyGradingSystem("B", 65.0, 3.0));
            myGradingSystemFacade.create(new MyGradingSystem("C", 50.0, 2.0));
            myGradingSystemFacade.create(new MyGradingSystem("D", 40.0, 1.0));
            myGradingSystemFacade.create(new MyGradingSystem("F", 0.0, 0.0));
            System.out.println("=== DEFAULT GRADING SYSTEM CREATED ===");
        }
        
        // Create default faculties if not exists
        if (myFacultyFacade.findAll().isEmpty()) {
            myFacultyFacade.create(new MyFaculty("BSNFAC", "Business"));
            myFacultyFacade.create(new MyFaculty("SCNFAC", "Science"));
            myFacultyFacade.create(new MyFaculty("ARTFAC", "Art"));
            System.out.println("=== DEFAULT FACULTIES CREATED ===");
        }
        
        // Create academic leader if not exists
        if (!myUserFacade.userExists("acl@acl.com")) {
            MyAcademicLeader academicLeader = new MyAcademicLeader(
                "acl@acl.com",
                "123", // password
                "Test Academic Leader", // full name
                "000000000000", // ic
                "Male", // gender
                "000-0000000", // phone number
                "System", // home address
                "ACADEMIC_LEADER" // role
            );
            myUserFacade.create(academicLeader);
            System.out.println("=== TEST ACADEMIC LEADER CREATED ===");
        }
    }
}