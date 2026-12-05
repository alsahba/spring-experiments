import jakarta.persistence.Entity;

@Entity 
public class User {
    private String username;
    private int id;
    private String email;

    // Constructor
    public User(String username, int id, String email) {
        this.username = username;
        this.id = id;
        this.email = email;
    }

    public void setUsername(String username) { this.username = username; }
    public String getUsername() {return username;}

    // Probably we set the ID somewhere else, so we don't provide a setter for it
    public int getId() { return id;}

    public void setEmail(String email) { this.email = email; }
    public String getEmail() { return email; }
}
