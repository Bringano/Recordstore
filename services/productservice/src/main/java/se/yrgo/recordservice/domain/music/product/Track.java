package se.yrgo.recordservice.domain.music.product;

import jakarta.persistence.Embeddable;

@Embeddable
public class Track {

    private String position;
    private String title;
    private String duration;
    private String type;

    public Track() {
    }

    public Track(String position, String title,
                 String duration, String type) {
        this.position = position;
        this.title = title;
        this.duration = duration;
        this.type = type;
    }

    public String getPosition() {
        return position;
    }

    public String getTitle() {
        return title;
    }

    public String getDuration() {
        return duration;
    }

    public String getType() {
        return type;
    }
}