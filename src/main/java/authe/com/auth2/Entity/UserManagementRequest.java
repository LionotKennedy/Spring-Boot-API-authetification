package authe.com.auth2.Entity;

import lombok.Data;

@Data
public class UserManagementRequest {
    private Boolean enabled;
    private String role;
    private String email;
    private String firstName;
    private String lastName;
}