import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name="users")
@Getter @Setter
public class User extends BaseEntity {

    @NotBlank 
    @Column(nullable = false, unique = true, length = 128)
    private String username;

    @Email 
    @Column(nullable = false, unique = true, length = 128)
    private String email;

    @NotBlank 
    @Column(nullable = false, length = 128)
    private String password;
}
