package se.yrgo.recordservice.domain.music;

import jakarta.persistence.*;

@Entity
public class RecordLabel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private Long discogsId;
    private String name;

    public RecordLabel() {
    }

    public Long getId() {
        return id;
    }

    public Long getDiscogsId() {
        return discogsId;
    }

    public void setDiscogsId(Long discogsId) {
        this.discogsId = discogsId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
