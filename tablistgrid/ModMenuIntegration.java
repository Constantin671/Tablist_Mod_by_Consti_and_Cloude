package de.tablistgrid;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import de.tablistgrid.screen.TabListConfigScreen;

/** Haengt den "Konfigurieren"-Knopf in Mod Menu an. */
public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return TabListConfigScreen::new;
    }
}
