package pl.antekwiertarka.yngclient.gui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import pl.antekwiertarka.yngclient.YngClient;
import pl.antekwiertarka.yngclient.module.Category;
import pl.antekwiertarka.yngclient.module.Module;
import pl.antekwiertarka.yngclient.module.ModuleManager;
import pl.antekwiertarka.yngclient.module.visuals.AmbienceModule;

import java.util.List;

public class ClickGuiScreen extends Screen {
    private final ModuleManager moduleManager;
    private Category selectedCategory = Category.VISUALS;
    private Module listeningForKeyModule = null;

    public ClickGuiScreen(ModuleManager moduleManager) {
        super(Text.literal(YngClient.CLIENT_NAME + " Menu"));
        this.moduleManager = moduleManager;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private void drawRectBorder(DrawContext context, int x, int y, int width, int height, int color) {
        context.fill(x, y, x + width, y + 1, color);
        context.fill(x, y + height - 1, x + width, y + height, color);
        context.fill(x, y, x + 1, y + height, color);
        context.fill(x + width - 1, y, x + width, y + height, color);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x88000000);

        int guiWidth = Math.min(460, this.width - 24);
        int guiHeight = Math.min(260, this.height - 24);
        int left = (this.width - guiWidth) / 2;
        int top = (this.height - guiHeight) / 2;
        int sidebarWidth = 115;

        // Główne okno GUI
        context.fill(left, top, left + guiWidth, top + guiHeight, 0xF012151E);
        drawRectBorder(context, left, top, guiWidth, guiHeight, 0xFF2A3142);

        // Lewy pasek boczny (sekcje)
        context.fill(left, top, left + sidebarWidth, top + guiHeight, 0xF50B0E14);
        context.fill(left + sidebarWidth - 1, top, left + sidebarWidth, top + guiHeight, 0xFF2A3142);

        // Watermark w lewym górnym rogu okna GUI
        context.drawTextWithShadow(this.textRenderer, YngClient.CLIENT_NAME, left + 10, top + 10, 0xFF60A5FA);
        context.drawTextWithShadow(this.textRenderer, "by " + YngClient.AUTHOR_NAME, left + 10, top + 21, 0xFF94A3B8);

        // Lista kategorii na lewym pasku
        Category[] categories = Category.values();
        int catY = top + 40;
        for (Category category : categories) {
            boolean active = category == selectedCategory;
            if (active) {
                context.fill(left + 6, catY, left + sidebarWidth - 6, catY + 20, 0x403B82F6);
                context.fill(left + 6, catY, left + 8, catY + 20, 0xFF3B82F6);
            }
            int textColor = active ? 0xFFFFFFFF : 0xFF9CA3AF;
            context.drawTextWithShadow(this.textRenderer, category.getDisplayName(), left + 14, catY + 6, textColor);
            catY += 24;
        }

        // Nagłówek wybranej sekcji po prawej stronie
        int contentLeft = left + sidebarWidth + 12;
        int contentTop = top + 10;
        context.drawTextWithShadow(this.textRenderer, selectedCategory.getDisplayName(), contentLeft, contentTop, 0xFFFFFFFF);
        context.drawTextWithShadow(this.textRenderer, "Prawy Shift: zamknij", left + guiWidth - 115, contentTop, 0xFF6B7280);

        // Moduły w wybranej sekcji
        List<Module> modules = moduleManager.getModulesByCategory(selectedCategory);
        int modY = contentTop + 18;
        int modWidth = guiWidth - sidebarWidth - 24;

        for (Module module : modules) {
            boolean isAmbience = module instanceof AmbienceModule;
            int cardHeight = isAmbience ? 46 : 32;

            int bgColor = module.isEnabled() ? 0x552563EB : 0x901B202C;
            int borderColor = module.isEnabled() ? 0xFF3B82F6 : 0xFF2D3548;

            context.fill(contentLeft, modY, contentLeft + modWidth, modY + cardHeight, bgColor);
            drawRectBorder(context, contentLeft, modY, modWidth, cardHeight, borderColor);

            String statusText = module.isEnabled() ? "ON" : "OFF";
            int statusColor = module.isEnabled() ? 0xFF4ADE80 : 0xFF9CA3AF;

            context.drawTextWithShadow(this.textRenderer, module.getName(), contentLeft + 8, modY + 6, 0xFFFFFFFF);
            context.drawTextWithShadow(this.textRenderer, "[" + statusText + "]", contentLeft + 8 + this.textRenderer.getWidth(module.getName()) + 6, modY + 6, statusColor);
            context.drawTextWithShadow(this.textRenderer, module.getDescription(), contentLeft + 8, modY + 18, 0xFF9CA3AF);

            // Przycisk Keybind po prawej stronie karty modułu
            String bindLabel = (listeningForKeyModule == module)
                ? "Bind: [...]"
                : "Bind: " + getKeyName(module.getKeyBind());
            int bindBtnWidth = Math.max(64, this.textRenderer.getWidth(bindLabel) + 10);
            int bindBtnX = contentLeft + modWidth - bindBtnWidth - 6;
            int bindBtnY = modY + 5;

            context.fill(bindBtnX, bindBtnY, bindBtnX + bindBtnWidth, bindBtnY + 15, 0xCC11141C);
            drawRectBorder(context, bindBtnX, bindBtnY, bindBtnWidth, 15, listeningForKeyModule == module ? 0xFFFACC15 : 0xFF3F4A63);
            context.drawTextWithShadow(this.textRenderer, bindLabel, bindBtnX + 5, bindBtnY + 4, listeningForKeyModule == module ? 0xFFFACC15 : 0xFFE5E7EB);

            // Dodatkowe opcje dla Ambience (Pora dnia i Pogoda)
            if (isAmbience) {
                AmbienceModule ambience = (AmbienceModule) module;
                int optY = modY + 30;
                String timeBtnText = "Pora: " + ambience.getTimeMode().getLabel();
                String weatherBtnText = "Pogoda: " + ambience.getWeatherMode().getLabel();

                int tWidth = this.textRenderer.getWidth(timeBtnText) + 10;
                int wWidth = this.textRenderer.getWidth(weatherBtnText) + 10;
                int tX = contentLeft + 8;
                int wX = tX + tWidth + 6;

                context.fill(tX, optY, tX + tWidth, optY + 12, 0xAA0F172A);
                drawRectBorder(context, tX, optY, tWidth, 12, 0xFF334155);
                context.drawTextWithShadow(this.textRenderer, timeBtnText, tX + 5, optY + 2, 0xFFBAE6FD);

                context.fill(wX, optY, wX + wWidth, optY + 12, 0xAA0F172A);
                drawRectBorder(context, wX, optY, wWidth, 12, 0xFF334155);
                context.drawTextWithShadow(this.textRenderer, weatherBtnText, wX + 5, optY + 2, 0xFFBAE6FD);
            }

            modY += cardHeight + 6;
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean bl) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();

        int guiWidth = Math.min(460, this.width - 24);
        int guiHeight = Math.min(260, this.height - 24);
        int left = (this.width - guiWidth) / 2;
        int top = (this.height - guiHeight) / 2;
        int sidebarWidth = 115;

        Category[] categories = Category.values();
        int catY = top + 40;
        for (Category category : categories) {
            if (mouseX >= left + 6 && mouseX <= left + sidebarWidth - 6 && mouseY >= catY && mouseY <= catY + 20) {
                selectedCategory = category;
                listeningForKeyModule = null;
                return true;
            }
            catY += 24;
        }

        int contentLeft = left + sidebarWidth + 12;
        int contentTop = top + 10;
        List<Module> modules = moduleManager.getModulesByCategory(selectedCategory);
        int modY = contentTop + 18;
        int modWidth = guiWidth - sidebarWidth - 24;

        for (Module module : modules) {
            boolean isAmbience = module instanceof AmbienceModule;
            int cardHeight = isAmbience ? 46 : 32;

            String bindLabel = (listeningForKeyModule == module)
                ? "Bind: [...]"
                : "Bind: " + getKeyName(module.getKeyBind());
            int bindBtnWidth = Math.max(64, this.textRenderer.getWidth(bindLabel) + 10);
            int bindBtnX = contentLeft + modWidth - bindBtnWidth - 6;
            int bindBtnY = modY + 5;

            if (button == 0 && mouseX >= bindBtnX && mouseX <= bindBtnX + bindBtnWidth && mouseY >= bindBtnY && mouseY <= bindBtnY + 15) {
                listeningForKeyModule = (listeningForKeyModule == module) ? null : module;
                return true;
            }

            if (isAmbience && button == 0) {
                AmbienceModule ambience = (AmbienceModule) module;
                int optY = modY + 30;
                String timeBtnText = "Pora: " + ambience.getTimeMode().getLabel();
                String weatherBtnText = "Pogoda: " + ambience.getWeatherMode().getLabel();
                int tWidth = this.textRenderer.getWidth(timeBtnText) + 10;
                int wWidth = this.textRenderer.getWidth(weatherBtnText) + 10;
                int tX = contentLeft + 8;
                int wX = tX + tWidth + 6;

                if (mouseX >= tX && mouseX <= tX + tWidth && mouseY >= optY && mouseY <= optY + 12) {
                    ambience.cycleTimeMode();
                    return true;
                }
                if (mouseX >= wX && mouseX <= wX + wWidth && mouseY >= optY && mouseY <= optY + 12) {
                    ambience.cycleWeatherMode();
                    return true;
                }
            }

            if (button == 0 && mouseX >= contentLeft && mouseX <= contentLeft + modWidth && mouseY >= modY && mouseY <= modY + cardHeight) {
                module.toggle();
                return true;
            }

            modY += cardHeight + 6;
        }

        return super.mouseClicked(click, bl);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int keyCode = input.key();

        if (listeningForKeyModule != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE) {
                listeningForKeyModule.setKeyBind(-1);
            } else if (keyCode != GLFW.GLFW_KEY_RIGHT_SHIFT) {
                listeningForKeyModule.setKeyBind(keyCode);
            }
            listeningForKeyModule = null;
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            this.close();
            return true;
        }

        return super.keyPressed(input);
    }

    private String getKeyName(int keyCode) {
        if (keyCode < 0) {
            return "NONE";
        }
        String name = GLFW.glfwGetKeyName(keyCode, 0);
        if (name != null && !name.isBlank()) {
            return name.toUpperCase();
        }
        return switch (keyCode) {
            case GLFW.GLFW_KEY_SPACE -> "SPACE";
            case GLFW.GLFW_KEY_TAB -> "TAB";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "LSHIFT";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "LCTRL";
            case GLFW.GLFW_KEY_LEFT_ALT -> "LALT";
            case GLFW.GLFW_KEY_INSERT -> "INS";
            default -> "KEY " + keyCode;
        };
    }
}
