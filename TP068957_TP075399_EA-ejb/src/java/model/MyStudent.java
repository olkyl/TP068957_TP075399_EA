package model;

import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

/**
 *
 * @author Charlotte Goh
 */
@Entity
@DiscriminatorValue("STUDENT")
public class MyStudent extends MyUser {
    private static final long serialVersionUID = 1L;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "CLASS_ID")
    private MyClass enrolledClass;

    public MyStudent() {
        super();
    }

    public MyStudent(String id, String password, String fullName, String icNumber, String gender, String phoneContact, String homeAddress, String role) {
        super(id, password, fullName, icNumber, gender, phoneContact, homeAddress, role);
    }
    
    public MyClass getEnrolledClass() {
        return enrolledClass;
    }

    public void setEnrolledClass(MyClass enrolledClass) {
        this.enrolledClass = enrolledClass;
    }
    
    // Get class ID or "NA" if not enrolled
    public String getClassId() {
        return (enrolledClass != null) ? enrolledClass.getClassId() : "NA";
    }
    
    // Get class name or "Not Enrolled" if not enrolled
    public String getClassName() {
        return (enrolledClass != null) ? enrolledClass.getClassName() : "Not Enrolled";
    }
    
    // Check if student is enrolled in any class
    public boolean isEnrolled() {
        return enrolledClass != null;
    }
    
}
