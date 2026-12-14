package se.yrgo.recordservice.domain.music.stockitem;

import jakarta.persistence.*;
import se.yrgo.recordservice.domain.stockitem.StockItem;
import se.yrgo.recordservice.domain.music.product.MusicProduct;

@Entity
public class MusicProductStockItem extends StockItem {

    @ManyToOne
    @JoinColumn(name = "music_product_id", nullable = false)
    private MusicProduct musicProduct;

    @Enumerated(EnumType.STRING)
    private Condition mediaCondition;

    @Enumerated(EnumType.STRING)
    private Condition sleeveCondition;

    public MusicProductStockItem() {
    }

    public MusicProduct getMusicProduct() {
        return musicProduct;
    }

    public void setMusicProduct(MusicProduct musicProduct) {
        this.musicProduct = musicProduct;
    }

    public Condition getMediaCondition() {
        return mediaCondition;
    }

    public void setMediaCondition(Condition mediaCondition) {
        this.mediaCondition = mediaCondition;
    }

    public Condition getSleeveCondition() {
        return sleeveCondition;
    }

    public void setSleeveCondition(Condition sleeveCondition) {
        this.sleeveCondition = sleeveCondition;
    }
}
