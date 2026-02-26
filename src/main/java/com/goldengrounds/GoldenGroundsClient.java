package com.goldengrounds;

import com.goldengrounds.screen.GoldenGroundsScreen;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

/**
 * GoldenGroundsClient — Client entrypoint for the Golden Grounds mod.
 *
 * Keybind: H key → opens Golden Grounds menu
 * Commands:
 *   /goldengrounds       → opens menu
 *   /goldengrounds reset → wipes save data
 */
public class GoldenGroundsClient implements ClientModInitializer {

    public static final String MOD_ID = "goldengrounds";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        LOGGER.info("[GoldenGrounds] Client initializing...");

        // ── Register hotkey (default: H) ─────────────────────────────
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.goldengrounds.open_menu",
                GLFW.GLFW_KEY_H,
                KeyBinding.Category.MISC
        ));

        // ── Register /goldengrounds client command ───────────────────
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(
                literal("goldengrounds")
                    .executes(context -> {
                        MinecraftClient.getInstance().execute(() ->
                            MinecraftClient.getInstance().setScreen(new GoldenGroundsScreen())
                        );
                        return 1;
                    })
                    .then(literal("reset").executes(context -> {
                        GoldenGroundsScreen.resetAll();
                        context.getSource().sendFeedback(
                                Text.literal("\u00A7a\u2618 Golden Grounds data reset! Open /goldengrounds to start fresh."));
                        return 1;
                    }))
            );
        });

        // ── Background tick: crop growth + mining progress + notifications ──
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Hotkey check
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new GoldenGroundsScreen());
                }
            }

            // Background ticking
            String notification = GoldenGroundsScreen.tickOffscreen();
            if (notification != null && client.player != null) {
                client.player.sendMessage(
                        Text.literal("\u00A7a" + notification), true);
                client.player.sendMessage(
                        Text.literal("\u00A76\u00A7l[Golden Grounds] \u00A7r\u00A7a" + notification), false);
                client.player.playSound(
                        net.minecraft.sound.SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                        0.5f, 1.4f);
            }
        });

        LOGGER.info("[GoldenGrounds] Client initialized — press H or use /goldengrounds to open.");
    }
}
