package de.tablistgrid.mixin;

import de.tablistgrid.TabListConfig;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Vanilla: maximal 80 Spieler (Konstante 80), und es werden so lange Spalten
 * hinzugefuegt, bis keine Spalte laenger als 20 Zeilen ist (Konstante 20).
 * Ersetzt man beide Konstanten, entsteht ein Raster mit dem gewuenschten
 * Zeilen-/Spaltenlimit: maxPlayers = Zeilen * Spalten, Spalten <= columns.
 */
@Mixin(PlayerTabOverlay.class)
public abstract class PlayerTabOverlayMixin {

    @ModifyConstant(method = "extractRenderState", constant = @Constant(intValue = 80))
    private int tablistgrid$maxPlayers(int original) {
        return TabListConfig.maxPlayers();
    }

    @ModifyConstant(method = "extractRenderState", constant = @Constant(intValue = 20))
    private int tablistgrid$maxRows(int original) {
        return TabListConfig.rows();
    }
}
