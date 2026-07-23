package interfaces;

import model.Person;
import enums.UserRole;

/**
 * Interface representing user authentication and profile management services.
 */
public interface AuthenticationService {
    Person login(String email, String password, UserRole role);
    boolean register(Person person);
    void logout(Person person);
    boolean forgotPassword(String email);
    boolean changePassword(String email, String oldPassword, String newPassword);
    boolean updateProfile(Person person);
}
