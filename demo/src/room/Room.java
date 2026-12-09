import java.math.BigDecimal;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Table(name = "rooms")
@Getter @Setter
public class Room extends BaseEntity{

    @ManyToOne(optional = false) // Many rooms can belong to one hotel, optional = false means a room must belong to a hotel
    @JoinColumn (name = "hotel_id", nullable = false) // foreign key column in the rooms table, must be named hotel_id, nullable = false means a room must belong to a hotel
    private Hotel hotel;

    @NotBlank
    @Column (nullable = false)
    private String type;

    @Column (nullable = false)
    private String roomNumber;

    @NotBlank 
    @Column (nullable = false)
    private Integer capacity;
    
    @NotBlank 
    @Column (nullable = false)
    private BigDecimal pricePerNight;
}
