package repository;

import model.Person;
import model.Customer;
import model.Admin;
import model.RestaurantOwner;
import model.DeliveryPartner;
import enums.UserRole;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mock implementation of CustomerRepository for demo/testing mode without MySQL.
 */
public class MockCustomerRepository implements CustomerRepository {
    private static final Map<Integer, Person> users = new HashMap<>();
    private static int nextId = 8;

    static {
        // Pre-populate mock users
        users.put(1, new Admin(1, "System Admin", "admin@zomato.com", "9999999999", "admin123"));
        
        users.put(2, new RestaurantOwner(2, "Mario Rossi", "mario@pasta.com", "9876543210", "owner123"));
        users.put(3, new RestaurantOwner(3, "John Chen", "john@dragon.com", "8765432109", "owner123"));
        
        users.put(4, new DeliveryPartner(4, "Rider Amit", "amit@rider.com", "7654321098", "rider123", "DL-3C-AB-1234"));
        users.put(5, new DeliveryPartner(5, "Rider Suresh", "suresh@rider.com", "6543210987", "rider123", "DL-3C-CD-5678"));
        
        Customer c1 = new Customer(6, "Aditya Kumar", "kumar.adi7987@gmail.com", "9988776655", "cust123");
        c1.getWallet().setBalance(1500.00);
        users.put(6, c1);
        
        Customer c2 = new Customer(7, "Sarah Jenkins", "sarah@gmail.com", "8877665544", "cust123");
        c2.getWallet().setBalance(50.00);
        users.put(7, c2);
    }

    @Override
    public Person findById(int id) {
        return users.get(id);
    }

    @Override
    public Person findByEmail(String email) {
        if (email == null) return null;
        for (Person p : users.values()) {
            if (email.equalsIgnoreCase(p.getEmail())) {
                return p;
            }
        }
        return null;
    }

    @Override
    public synchronized boolean save(Person person) {
        if (person == null) return false;
        if (person.getId() == 0) {
            person.setId(nextId++);
        }
        users.put(person.getId(), person);
        return true;
    }

    @Override
    public synchronized boolean update(Person person) {
        if (person == null || !users.containsKey(person.getId())) return false;
        users.put(person.getId(), person);
        return true;
    }

    @Override
    public synchronized boolean delete(int id) {
        return users.remove(id) != null;
    }

    @Override
    public List<Person> findAll() {
        return new ArrayList<>(users.values());
    }
}
