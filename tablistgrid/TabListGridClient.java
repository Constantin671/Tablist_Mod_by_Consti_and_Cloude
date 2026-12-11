package de.tablistgrid;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TabListGridClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("tablistgrid");

    @Override
    public void onInitializeClient() {
        TabListConfig.load();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("tablist")
                .executes(ctx -> {
                    ctx.getSource().sendFeedback(Component.literal(status()));
                    return 1;
                })
                .then(ClientCommandManager.literal("rows")
                    .then(ClientCommandManager.argument("anzahl",
                            IntegerArgumentType.integer(1, TabListConfig.MAX_ROWS))
                        .executes(ctx -> {
                            TabListConfig.setRows(IntegerArgumentType.getInteger(ctx, "anzahl"));
                            ctx.getSource().sendFeedback(Component.literal(status()));
                            return 1;
                        })))
                .then(ClientCommandManager.literal("columns")
                    .then(ClientCommandManager.argument("anzahl",
                            IntegerArgumentType.integer(1, TabListConfig.MAX_COLUMNS))
                        .executes(ctx -> {
                            TabListConfig.setColumns(IntegerArgumentType.getInteger(ctx, "anzahl"));
                            ctx.getSource().sendFeedback(Component.literal(status()));
                            return 1;
                        })))
                .then(ClientCommandManager.literal("set")
                    .then(ClientCommandManager.argument("zeilen",
                            IntegerArgumentType.integer(1, TabListConfig.MAX_ROWS))
                        .then(ClientCommandManager.argument("spalten",
                                IntegerArgumentType.integer(1, TabListConfig.MAX_COLUMNS))
                            .executes(ctx -> {
                                TabListConfig.setRows(IntegerArgumentType.getInteger(ctx, "zeilen"));
                                TabListConfig.setColumns(IntegerArgumentType.getInteger(ctx, "spalten"));
                                ctx.getSource().sendFeedback(Component.literal(status()));
                                return 1;
                            }))))
                .then(ClientCommandManager.literal("reset")
                    .executes(ctx -> {
                        TabListConfig.reset();
                        ctx.getSource().sendFeedback(Component.literal("Zurückgesetzt. " + status()));
                        return 1;
                    }))));
    }

    private static String status() {
        return "Tab-Liste: " + TabListConfig.rows() + " Zeilen x " + TabListConfig.columns()
            + " Spalten (max. " + TabListConfig.maxPlayers() + " Spieler)";
    }
}
