package model;

import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;

/**
 *
 * @author Charlotte Goh
 */
@Entity
@DiscriminatorValue("ADMIN")
public class MyAdmin extends MyUser {
    private static final long serialVersionUID = 1L;

    public MyAdmin() {
        super();
    }

    public MyAdmin(String id, String password, String fullName, String icNumber, String gender, String phoneContact, String homeAddress, String role) {
        super(id, password, fullName, icNumber, gender, phoneContact, homeAddress, role);
    }
    
}
