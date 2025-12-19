package model;

import java.io.Serializable;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import static model.MyUser_.id;

/**
 *
 * @author Charlotte Goh
 */
@Entity
@Table(name = "MYFACULTY")
public class MyFaculty implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    private String facultyId; // e.g. FAC001
    private String facultyName; // e.g. Business, Science, Art
    
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ACADEMICLEADER_ID")
    private MyAcademicLeader currentAcademicLeader;

    public MyFaculty() {
    }

    public MyFaculty(String facultyId, String facultyName) {
        this.facultyId = facultyId;
        this.facultyName = facultyName;
    }

    public String getFacultyId() {
        return facultyId;
    }

    public void setFacultyId(String facultyId) {
        this.facultyId = facultyId;
    }

    public String getFacultyName() {
        return facultyName;
    }

    public void setFacultyName(String facultyName) {
        this.facultyName = facultyName;
    }

    public MyAcademicLeader getCurrentAcademicLeader() {
        return currentAcademicLeader;
    }

    public void setCurrentAcademicLeader(MyAcademicLeader currentAcademicLeader) {
        this.currentAcademicLeader = currentAcademicLeader;
    }

    // Get academic leader name or "NA" if not assigned
    public String getAcademicLeaderName() {
        return (currentAcademicLeader != null) ? currentAcademicLeader.getFullName() : "NA";
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (facultyId != null ? facultyId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof MyFaculty)) {
            return false;
        }
        MyFaculty other = (MyFaculty) object;
        if ((this.facultyId == null && other.facultyId != null) || (this.facultyId != null && !this.facultyId.equals(other.facultyId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "model.MyFaculty[ facultyId=" + facultyId + " ]";
    }
    
}
