package se.yrgo.recordservice.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String articleNumber;

    private int minPackDays;
    private int maxPackDays;

    protected Product() {
    }

    protected Product(String articleNumber) {
        this.articleNumber = articleNumber;
    }

    public Long getId() {
        return id;
    }

    public String getArticleNumber() {
        return articleNumber;
    }

    public void setArticleNumber(String articleNumber) {
        this.articleNumber = articleNumber;
    }

    public int getMinPackDays() {
        return minPackDays;
    }

    public void setMinPackDays(int minPackDays) {
        this.minPackDays = minPackDays;
    }

    public int getMaxPackDays() {
        return maxPackDays;
    }

    public void setMaxPackDays(int maxPackDays) {
        this.maxPackDays = maxPackDays;
    }
}