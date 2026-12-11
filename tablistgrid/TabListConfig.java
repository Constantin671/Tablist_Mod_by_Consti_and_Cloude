package de.tablistgrid;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Speichert Zeilen und Spalten in config/tablistgrid.properties. */
public final class TabListConfig {
    public static final int VANILLA_ROWS = 20;
    public static final int VANILLA_COLUMNS = 4;
    public static final int MAX_ROWS = 200;
    public static final int MAX_COLUMNS = 20;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("tablistgrid.properties");

    private static int rows = VANILLA_ROWS;
    private static int columns = VANILLA_COLUMNS;

    private TabListConfig() {}

    public static int rows() { return rows; }
    public static int columns() { return columns; }
    /** Maximale Spielerzahl = Zeilen x Spalten (Vanilla: 20 x 4 = 80). */
    public static int maxPlayers() { return rows * columns; }

    public static void setRows(int value) { rows = clamp(value, 1, MAX_ROWS); save(); }
    public static void setColumns(int value) { columns = clamp(value, 1, MAX_COLUMNS); save(); }
    public static void reset() { rows = VANILLA_ROWS; columns = VANILLA_COLUMNS; save(); }

    private static int clamp(int v, int min, int max) { return Math.max(min, Math.min(max, v)); }

    public static void load() {
        if (!Files.exists(FILE)) { save(); return; }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            rows = clamp(Integer.parseInt(p.getProperty("rows", "20").trim()), 1, MAX_ROWS);
            columns = clamp(Integer.parseInt(p.getProperty("columns", "4").trim()), 1, MAX_COLUMNS);
        } catch (IOException | NumberFormatException e) {
            TabListGridClient.LOGGER.warn("Config unlesbar, nutze Standardwerte", e);
            rows = VANILLA_ROWS;
            columns = VANILLA_COLUMNS;
            save();
        }
    }

    private static void save() {
        Properties p = new Properties();
        p.setProperty("rows", Integer.toString(rows));
        p.setProperty("columns", Integer.toString(columns));
        try (OutputStream out = Files.newOutputStream(FILE)) {
            p.store(out, "TabList Grid - Zeilen und Spalten der Tab-Liste");
        } catch (IOException e) {
            TabListGridClient.LOGGER.warn("Config konnte nicht gespeichert werden", e);
        }
    }
}
