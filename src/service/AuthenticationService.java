package service;

import model.Person;
import model.Customer;
import enums.UserRole;
import repository.CustomerRepository;
import repository.RepositoryFactory;

/**
 * Service implementation for managing user accounts and active logins.
 */
public class AuthenticationService implements interfaces.AuthenticationService {

    private static Person currentUser; // Session state
    private final CustomerRepository customerRepo;

    public AuthenticationService() {
        this.customerRepo = RepositoryFactory.getCustomerRepository();
    }

    /**
     * Gets the currently logged-in user session.
     */
    public static Person getCurrentUser() {
        return currentUser;
    }

    /**
     * Sets the active user session.
     */
    public static void setCurrentUser(Person user) {
        currentUser = user;
    }

    @Override
    public Person login(String email, String password, UserRole role) {
        Person person = customerRepo.findByEmail(email);
        if (person != null && person.getPassword().equals(password) && person.getRole() == role) {
            currentUser = person;
            System.out.println("User logged in successfully: " + person.getName() + " (" + person.getRole() + ")");
            return person;
        }
        return null;
    }

    @Override
    public boolean register(Person person) {
        if (person == null || customerRepo.findByEmail(person.getEmail()) != null) {
            return false; // Email already registered or invalid
        }
        return customerRepo.save(person);
    }

    @Override
    public void logout(Person person) {
        if (currentUser != null && currentUser.equals(person)) {
            System.out.println("User logged out: " + currentUser.getName());
            currentUser = null;
        }
    }

    @Override
    public boolean forgotPassword(String email) {
        Person p = customerRepo.findByEmail(email);
        if (p != null) {
            // Demo reset password fallback logic
            System.out.println("Recovery requested for: " + email + ". Password reset link printed to console.");
            return true;
        }
        return false;
    }

    @Override
    public boolean changePassword(String email, String oldPassword, String newPassword) {
        Person p = customerRepo.findByEmail(email);
        if (p != null && p.getPassword().equals(oldPassword)) {
            p.setPassword(newPassword);
            return customerRepo.update(p);
        }
        return false;
    }

    @Override
    public boolean updateProfile(Person person) {
        if (person == null) return false;
        boolean updated = customerRepo.update(person);
        if (updated && currentUser != null && currentUser.getId() == person.getId()) {
            currentUser = person; // Sync active session
        }
        return updated;
    }
}
