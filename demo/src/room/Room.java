import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity 
@Table(name = "rooms")
public class Room extends BaseEntity{

    @Column (nullable = false)
    private String type;

    @Column (nullable = false)
    private String roomNumber;

    @Column (nullable = false)
    private Integer capacity;
    
    @Column (nullable = false,)
    private BigDecimal pricePerNight;
}
