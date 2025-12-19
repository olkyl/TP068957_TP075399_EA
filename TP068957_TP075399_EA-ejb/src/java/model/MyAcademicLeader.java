package model;

import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;

/**
 *
 * @author Charlotte Goh
 */
@Entity
@DiscriminatorValue("ACADEMIC_LEADER")
public class MyAcademicLeader extends MyUser{
    private static final long serialVersionUID = 1L;
    
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "FACULTY_ID")
    private MyFaculty faculty;

    public MyAcademicLeader() {
        super();
    }

    public MyAcademicLeader(String id, String password, String fullName, String icNumber, String gender, String phoneContact, String homeAddress, String role) {
        super(id, password, fullName, icNumber, gender, phoneContact, homeAddress, role);
    }

    public MyFaculty getFaculty() {
        return faculty;
    }

    public void setFaculty(MyFaculty faculty) {
        this.faculty = faculty;
    }

    // Get faculty name or "NA" if not assigned
    public String getFacultyName() {
        return (faculty != null) ? faculty.getFacultyName() : "NA";
    }

    // Get faculty ID or "NA" if not assigned
    public String getFacultyId() {
        return (faculty != null) ? faculty.getFacultyId() : "NA";
    }
    
}
