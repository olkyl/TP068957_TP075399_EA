package model;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

/**
 *
 * @author Charlotte Goh
 */
@Entity
@Table(name = "MYMODULE")
public class MyModule implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    private String moduleId;
    private String moduleName;
    private Integer creditHours; // e.g. 3, 4
    
    @Column(length = 2000) // Allows up to ~2000 characters (~200 words)
    private String moduleDesc;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "FACULTY_ID")
    private MyFaculty faculty;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "LECTURER_ID")
    private MyLecturer assignedLecturer; // Assigned by Academic Leader

    public MyModule() {
    }
    
    public MyModule(String moduleId, String moduleName, Integer creditHours) {
        this.moduleId = moduleId;
        this.moduleName = moduleName;
        this.creditHours = creditHours;
    }
    
    public MyModule(String moduleId, String moduleName, Integer creditHours, String moduleDesc) {
        this.moduleId = moduleId;
        this.moduleName = moduleName;
        this.creditHours = creditHours;
        this.moduleDesc = moduleDesc;
    }

    public String getModuleDesc() {
        return moduleDesc;
    }

    public void setModuleDesc(String moduleDesc) {
        this.moduleDesc = moduleDesc;
    }

    public String getModuleId() {
        return moduleId;
    }

    public void setModuleId(String moduleId) {
        this.moduleId = moduleId;
    }

    public String getModuleName() {
        return moduleName;
    }

    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }

    public Integer getCreditHours() {
        return creditHours;
    }

    public void setCreditHours(Integer creditHours) {
        this.creditHours = creditHours;
    }

    public MyFaculty getFaculty() {
        return faculty;
    }

    public void setFaculty(MyFaculty faculty) {
        this.faculty = faculty;
    }

    public MyLecturer getAssignedLecturer() {
        return assignedLecturer;
    }

    public void setAssignedLecturer(MyLecturer assignedLecturer) {
        this.assignedLecturer = assignedLecturer;
    }

    // Get faculty name or "NA" if not assigned
    public String getFacultyName() {
        return (faculty != null) ? faculty.getFacultyName() : "NA";
    }

    // Get faculty ID or "NA" if not assigned
    public String getFacultyId() {
        return (faculty != null) ? faculty.getFacultyId() : "NA";
    }

    // Get lecturer name or "NA" if not assigned
    public String getLecturerName() {
        return (assignedLecturer != null) ? assignedLecturer.getFullName() : "NA";
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (moduleId != null ? moduleId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof MyModule)) {
            return false;
        }
        MyModule other = (MyModule) object;
        if ((this.moduleId == null && other.moduleId != null) || (this.moduleId != null && !this.moduleId.equals(other.moduleId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "model.MyModule[ id=" + moduleId + " ]";
    }
    
}
