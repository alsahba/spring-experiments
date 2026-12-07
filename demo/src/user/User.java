import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
@Table(name="users")
@Getter @Setter
public class User extends BaseEntity {

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 100)
    private String password;

    // no args constructor, apparently I need one
    protected  User() {

    }

    // Constructor
    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
    }
}
