import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotBlank;

@Entity 
@Table(name = "payments")
@Getter @Setter
public class Payment {

    @NotBlank
    private BigDecimal amount;

    @NotBlank 
    private LocalDateTime paymentDate;

    @Enumerated (EnumType.STRING)
    private PaymentStatus status; // Enum, I need to create a PaymentStatus enum.

    @OneToOne
    @JoinColumn (name = "booking_id", nullable = false) // foreign key column in the payments table, must be named booking_id, nullable = false means a payment must belong to a booking
    private Booking booking;
}
