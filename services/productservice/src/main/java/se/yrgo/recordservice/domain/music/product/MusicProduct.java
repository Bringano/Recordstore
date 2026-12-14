package se.yrgo.recordservice.domain.music.product;

import jakarta.persistence.*;
import se.yrgo.recordservice.domain.music.albums.Album;
import se.yrgo.recordservice.domain.music.RecordLabel;
import se.yrgo.recordservice.domain.Product;
import se.yrgo.recordservice.domain.music.stockitem.MusicProductStockItem;

import java.util.*;

@Entity
public class MusicProduct extends Product {

    @ManyToOne
    @JoinColumn(name = "album_id")
    private Album album;

    @Enumerated(EnumType.STRING)
    private Packaging packaging;

    @Enumerated(EnumType.STRING)
    private PackagingProperty packagingProperty;

    @Column(name = "release_year")
    private Integer releaseYear;
    private String pressing;

    @Column(unique = true)
    private Long discogsReleaseId;

    @ManyToMany
    private Set<RecordLabel> recordLabels = new HashSet<>();

    @OneToMany(mappedBy = "musicProduct")
    private Set<MusicProductStockItem> stockItems = new HashSet<>();

    private String coverImageUrl;

    @ElementCollection
    @CollectionTable(
            name = "music_product_tracks",
            joinColumns = @JoinColumn(name = "music_product_id")
    )
    @OrderColumn(name = "track_order")
    private List<Track> tracklist = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Media media;

    public MusicProduct() {
    }

    public Album getAlbum() {
        return album;
    }

    public void setAlbum(Album album) {
        this.album = album;
    }

    public Packaging getPackaging() {
        return packaging;
    }

    public void setPackaging(Packaging packaging) {
        this.packaging = packaging;
    }

    public PackagingProperty getPackagingProperty() {
        return packagingProperty;
    }

    public void setPackagingProperty(PackagingProperty packagingProperty) {
        this.packagingProperty = packagingProperty;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(Integer releaseYear) {
        this.releaseYear = releaseYear;
    }

    public String getPressing() {
        return pressing;
    }

    public void setPressing(String pressing) {
        this.pressing = pressing;
    }

    public Set<RecordLabel> getRecordLabels() {
        return recordLabels;
    }

    public void setRecordLabels(Set<RecordLabel> recordLabels) {
        this.recordLabels = recordLabels;
    }

    public Long getDiscogsReleaseId() {
        return discogsReleaseId;
    }

    public void setDiscogsReleaseId(Long discogsReleaseId) {
        this.discogsReleaseId = discogsReleaseId;
    }

    public Set<MusicProductStockItem> getStockItems() {
        return stockItems;
    }

    public void setStockItems(Set<MusicProductStockItem> stockItems) {
        this.stockItems = stockItems;
    }

    public String getCoverImageUrl() {
        return coverImageUrl;
    }

    public void setCoverImageUrl(String coverImageUrl) {
        this.coverImageUrl = coverImageUrl;
    }

    public List<Track> getTracklist() {
        return tracklist;
    }

    public void setTracklist(List<Track> tracklist) {
        this.tracklist = tracklist;
    }

    public Media getMedia() {
        return media;
    }

    public void setMedia(Media media) {
        this.media = media;
    }
}