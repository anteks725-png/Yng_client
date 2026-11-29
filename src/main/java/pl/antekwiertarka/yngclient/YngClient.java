package pl.antekwiertarka.yngclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.antekwiertarka.yngclient.gui.ClickGuiScreen;
import pl.antekwiertarka.yngclient.module.Module;
import pl.antekwiertarka.yngclient.module.ModuleManager;

public class YngClient implements ClientModInitializer {
    public static final String MOD_ID = "yngclient";
    public static final String CLIENT_NAME = "Yng Client";
    public static final String AUTHOR_NAME = "AntekWiertarka";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static YngClient instance;
    private ModuleManager moduleManager;

    @Override
    public void onInitializeClient() {
        instance = this;
        LOGGER.info("Inicjalizacja {} autorstwa {}...", CLIENT_NAME, AUTHOR_NAME);

        this.moduleManager = new ModuleManager();
        this.moduleManager.init();

        HudRenderCallback.EVENT.register(this::renderWatermark);
    }

    private void renderWatermark(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null || client.options.hudHidden) {
            return;
        }
        if (client.currentScreen instanceof ClickGuiScreen) {
            return;
        }

        String watermark = CLIENT_NAME + " §7| §f1.21.11";
        context.fill(6, 6, 12 + client.textRenderer.getWidth(watermark), 20, 0x90101218);
        context.fill(6, 6, 8, 20, 0xFF3B82F6);
        context.drawTextWithShadow(client.textRenderer, watermark, 11, 9, 0xFFFFFFFF);
    }

    public void onKeyPress(int keyCode, int action) {
        if (keyCode < 0) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) {
            return;
        }

        // GLFW_PRESS = 1, Prawy Shift = 344
        if (action == 1 && keyCode == 344) {
            if (client.currentScreen instanceof ClickGuiScreen) {
                client.setScreen(null);
            } else if (client.currentScreen == null && client.player != null) {
                client.setScreen(new ClickGuiScreen(this.moduleManager));
            }
            return;
        }

        if (client.currentScreen == null && action == 1 && moduleManager != null) {
            for (Module module : moduleManager.getModules()) {
                if (module.getKeyBind() == keyCode) {
                    module.toggle();
                }
            }
        }
    }

    public static YngClient getInstance() {
        return instance;
    }

    public ModuleManager getModuleManager() {
        return moduleManager;
    }
}
