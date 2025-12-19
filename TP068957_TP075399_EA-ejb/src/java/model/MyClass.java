package model;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import static model.MyUser_.id;

/**
 *
 * @author Charlotte Goh
 */
@Entity
@Table(name = "MYCLASS")
public class MyClass implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    private String classId; // e.g. CLS001
    private String className; // e.g. Morning Class A
    
    @Temporal(TemporalType.DATE)
    private Date commenceDate;
    
    private Integer classSize; // min 1, max 10
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MODULE_ID")
    private MyModule module;
    

    public MyClass() {
    }

    public MyClass(String classId, String className, Date commenceDate, Integer classSize) {
        this.classId = classId;
        this.className = className;
        this.commenceDate = commenceDate;
        this.classSize = classSize;
    }

    public String getClassId() {
        return classId;
    }

    public void setClassId(String classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Date getCommenceDate() {
        return commenceDate;
    }

    public void setCommenceDate(Date commenceDate) {
        this.commenceDate = commenceDate;
    }

    public Integer getClassSize() {
        return classSize;
    }

    public void setClassSize(Integer classSize) {
        this.classSize = classSize;
    }

    public MyModule getModule() {
        return module;
    }

    public void setModule(MyModule module) {
        this.module = module;
    }

    // Get module name or "NA" if not assigned
    public String getModuleName() {
        return (module != null) ? module.getModuleName() : "NA";
    }

    // Get module ID or "NA" if not assigned
    public String getModuleIdDisplay() {
        return (module != null) ? module.getModuleId() : "NA";
    }

    // Get faculty name through module or "NA"
    public String getFacultyName() {
        return (module != null && module.getFaculty() != null) ? module.getFaculty().getFacultyName() : "NA";
    }

    // Get lecturer name through module or "NA"
    public String getLecturerName() {
        return (module != null && module.getAssignedLecturer() != null) ? module.getAssignedLecturer().getFullName() : "NA";
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (classId != null ? classId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof MyClass)) {
            return false;
        }
        MyClass other = (MyClass) object;
        if ((this.classId == null && other.classId != null) ||
            (this.classId != null && !this.classId.equals(other.classId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "model.MyClass[ classId=" + classId + " ]";
    }
}
