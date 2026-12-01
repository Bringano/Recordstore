package se.yrgo.recordservice.domain.music.artists;

import jakarta.persistence.*;

@Entity
public class Artist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private Long discogsId;

    private String name;

    @Enumerated(EnumType.STRING)
    private Type type;
    private String bio;

    public Artist() {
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

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }
}
