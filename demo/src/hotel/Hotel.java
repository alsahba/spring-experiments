import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity // Marks it as a database-backed object
@Table(name = "hotels") // to set the table name, without it it would take the class name
public class Hotel extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String address;

    @Column(columnDefinition =  "TEXT")
    private String description;

    private Integer starRating; // Integer instead of int, because int defaults to 0, means zero rated instead of not yet rated

    protected Hotel() {
        // no-args constructor required by JPA
    }

    public Hotel(String name, String city, String address, String description, Integer starRating) {
        this.name = name;
        this.city = city;
        this.address = address;
        this.description = description;
        this.starRating = starRating;
    }

    

    // Getters and setters
}