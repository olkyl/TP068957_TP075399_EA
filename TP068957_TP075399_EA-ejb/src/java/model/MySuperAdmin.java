package model;

import java.io.Serializable;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;

/**
 *
 * @author Charlotte Goh
 */
@Entity
@DiscriminatorValue("SUPERADMIN")
public class MySuperAdmin extends MyUser implements Serializable {

    public MySuperAdmin() {
    }

    public MySuperAdmin(String id, String password, String fullName, String icNumber, String gender, String phoneContact, String homeAddress, String role) {
        super(id, password, fullName, icNumber, gender, phoneContact, homeAddress, role);
    }
    
}
