package model;

import java.io.Serializable;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

/**
 *
 * @author Charlotte Goh
 */
@Entity
public class MyGradingSystem implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    private String grade; // A*, A, B, C, D, E
    private Double minMark; // 80.0, 76.0...
    private Double point; // 1.0, 2.0...

    public MyGradingSystem() {
    }

    public MyGradingSystem(String grade, Double minMark, Double point) {
        this.grade = grade;
        this.minMark = minMark;
        this.point = point;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public Double getMinMark() {
        return minMark;
    }

    public void setMinMark(Double minMark) {
        this.minMark = minMark;
    }

    public Double getPoint() {
        return point;
    }

    public void setPoint(Double point) {
        this.point = point;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (grade != null ? grade.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof MyGradingSystem)) {
            return false;
        }
        MyGradingSystem other = (MyGradingSystem) object;
        if ((this.grade == null && other.grade != null) || (this.grade != null && !this.grade.equals(other.grade))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "model.MyGradingSystem[ id=" + grade + " ]";
    }
    
}
