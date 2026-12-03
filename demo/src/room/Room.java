import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity 
@Table(name = "rooms")
public class Room extends BaseEntity{

    private
    // TODO private String type;
    private Integer capacity;
    private BigDecimal pricePerNight;
}
