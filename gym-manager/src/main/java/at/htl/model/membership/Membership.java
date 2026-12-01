package at.htl.model.membership;

import at.htl.model.member.Member;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// SINGLE_TABLE: alle Unterklassen in einer Tabelle "membership", unterschieden durch membership_type
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "membership_type")
public abstract class Membership {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Member member;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal monthlyFee;

    @OneToMany(mappedBy = "membership", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Payment> payments = new ArrayList<>();

    protected Membership() {}

    protected Membership(Member member, LocalDate startDate, LocalDate endDate, BigDecimal monthlyFee) {
        this.member = member;
        this.startDate = startDate;
        this.endDate = endDate;
        this.monthlyFee = monthlyFee;
    }

    public boolean isActive(LocalDate day) {
        return !day.isBefore(startDate) && !day.isAfter(endDate);
    }

    public abstract String getType();

    public Long getId() { return id; }
    public Member getMember() { return member; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public BigDecimal getMonthlyFee() { return monthlyFee; }
    public List<Payment> getPayments() { return payments; }
}
