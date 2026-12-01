package at.htl.model.membership;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Membership membership;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDateTime paidAt;

    protected Payment() {}

    public Payment(Membership membership, BigDecimal amount) {
        this.membership = membership;
        this.amount = amount;
        this.paidAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Membership getMembership() { return membership; }
    public BigDecimal getAmount() { return amount; }
    public LocalDateTime getPaidAt() { return paidAt; }
}
