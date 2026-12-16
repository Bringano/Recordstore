package se.yrgo.recordservice.domain.campaigns;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Date;

@Entity
public class Campaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    private DiscountType defaultDiscountType;

    private Integer defaultDiscountValue;

    public Campaign() {
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public DiscountType getDefaultDiscountType() {
        return defaultDiscountType;
    }

    public void setDefaultDiscountType(DiscountType defaultDiscountType) {
        this.defaultDiscountType = defaultDiscountType;
    }

    public Integer getDefaultDiscountValue() {
        return defaultDiscountValue;
    }

    public void setDefaultDiscountValue(Integer defaultDiscountValue) {
        this.defaultDiscountValue = defaultDiscountValue;
    }
}
