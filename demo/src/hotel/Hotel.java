import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Entity // Marks it as a database-backed object
@Table(name = "hotels") // to set the table name, without it it would take the class name
@Getter @Setter
public class Hotel extends BaseEntity {

    @NotBlank
    @Column(nullable = false, length = 128)
    private String name;

    @NotBlank 
    @Column(nullable = false, length = 128)
    private String city;

    @NotBlank
    @Column(nullable = false, length = 256)
    private String address;

    @Column(columnDefinition =  "TEXT")
    private String description;

    private Integer starRating; // Integer instead of int, because int defaults to 0, means zero rated instead of not yet rated

    @OneToMany (mappedBy = "hotel") // mappedBy = "hotel" means the hotel field in the Room class is the owner of the relationship, so we don't need a join table, and we don't need to specify a join column
    private List<Room> rooms = new ArrayList<>(); // One hotel can have many rooms, but a room can only belong to one hotel, so we don't need a list of hotels in the Room class

}