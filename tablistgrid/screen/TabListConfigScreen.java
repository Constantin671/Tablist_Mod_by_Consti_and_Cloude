package de.tablistgrid.screen;

import de.tablistgrid.TabListConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Einstellungsmenue: Slider fuer Zeilen und Spalten, Reset, Fertig. */
public class TabListConfigScreen extends Screen {
    private static final int W = 200;
    private static final int H = 20;

    private final Screen parent;
    private IntSlider rowsSlider;
    private IntSlider columnsSlider;

    public TabListConfigScreen(Screen parent) {
        super(Component.literal("TabList Grid"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = this.width / 2 - W / 2;
        int y = this.height / 4 + 10;

        rowsSlider = new IntSlider(x, y, "Zeilen", 1, TabListConfig.MAX_ROWS, TabListConfig.rows(),
            TabListConfig::setRows);
        columnsSlider = new IntSlider(x, y + 28, "Spalten", 1, TabListConfig.MAX_COLUMNS, TabListConfig.columns(),
            TabListConfig::setColumns);
        this.addRenderableWidget(rowsSlider);
        this.addRenderableWidget(columnsSlider);

        this.addRenderableWidget(Button.builder(Component.literal("Zurücksetzen (20 x 4)"), b -> {
            TabListConfig.reset();
            this.rebuildWidgets(); // baut die Slider mit den neuen Werten neu auf
        }).bounds(x, y + 62, W, H).build());

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose())
            .bounds(x, y + 90, W, H).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int y = this.height / 4 + 10;
        graphics.text(this.font, this.title.getString(), cx - this.font.width(this.title) / 2, y - 24, 0xFFFFFFFF);
        String info = TabListConfig.rows() + " x " + TabListConfig.columns()
            + " = max. " + TabListConfig.maxPlayers() + " Spieler";
        graphics.text(this.font, info, cx - this.font.width(info) / 2, y + 118, 0xFFAAAAAA);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }

    /** Ganzzahl-Slider, speichert bei jeder Aenderung sofort. */
    private static final class IntSlider extends AbstractSliderButton {
        private final String label;
        private final int min;
        private final int max;
        private final java.util.function.IntConsumer onChange;

        IntSlider(int x, int y, String label, int min, int max, int current,
                  java.util.function.IntConsumer onChange) {
            super(x, y, W, H, Component.empty(), (current - min) / (double) (max - min));
            this.label = label;
            this.min = min;
            this.max = max;
            this.onChange = onChange;
            updateMessage();
        }

        private int intValue() {
            return min + (int) Math.round(this.value * (max - min));
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(label + ": " + intValue()));
        }

        @Override
        protected void applyValue() {
            onChange.accept(intValue());
        }
    }
}
