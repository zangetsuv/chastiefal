package dev.chastiefol.client;

import dev.chastiefol.item.ChastiefolItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public final class ChastiefolItemRenderer extends GeoItemRenderer<ChastiefolItem> {
    public ChastiefolItemRenderer() {
        super(new ChastiefolGeoModel());
    }
}
