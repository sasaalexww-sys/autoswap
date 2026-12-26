package dev.autoswap;

import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class AutoSwap implements ClientModInitializer {
    private static final Item[] ITEMS = {Items.TOTEM_OF_UNDYING, Items.PLAYER_HEAD};
    private static final String[] NAMES = {"Тотем", "Сфера"};
    private static int first = 0;
    private static int second = 1;

    @Override
    public void onInitializeClient() {
        load();
        KeyBinding.Category category =
                KeyBinding.Category.create(Identifier.of("autoswap", "main"));
        KeyBinding swapKey = register("key.autoswap.swap", GLFW.GLFW_KEY_R, category);
        KeyBinding menuKey = register("key.autoswap.menu", GLFW.GLFW_KEY_P, category);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (swapKey.wasPressed()) swap(client);
            while (menuKey.wasPressed()) client.setScreen(new Menu());
        });
    }

    private static KeyBinding register(String name, int code, KeyBinding.Category category) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyBinding(name, InputUtil.Type.KEYSYM, code, category));
    }

    private static void swap(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null) return;
        boolean hasFirst = client.player.getOffHandStack().isOf(ITEMS[first]);
        Item wanted = ITEMS[hasFirst ? second : first];
        var handler = client.player.playerScreenHandler;

        for (int slot = 9; slot <= 44; slot++) {
            if (handler.getSlot(slot).getStack().isOf(wanted)) {
                client.interactionManager.clickSlot(handler.syncId, slot,
                        40, SlotActionType.SWAP, client.player);
                return;
            }
        }
        client.player.sendMessage(Text.literal("AutoSwap: нечего свапать"), true);
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("autoswap.txt");
    }

    private static void load() {
        try {
            String[] parts = Files.readString(file()).trim().split(",");
            int a = Integer.parseInt(parts[0]);
            int b = Integer.parseInt(parts[1]);
            if (a >= 0 && a < ITEMS.length && b >= 0 && b < ITEMS.length) {
                first = a;
                second = b;
            }
        } catch (Exception ignored) {
            // конфига ещё нет
        }
    }

    private static void save() {
        try {
            Files.writeString(file(), first + "," + second);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static class Menu extends Screen {
        Menu() {
            super(Text.literal("AutoSwap"));
        }

        @Override
        protected void init() {
            int x = width / 2 - 100;
            int y = height / 2 - 30;
            addDrawableChild(ButtonWidget.builder(Text.literal("Предмет 1: " + NAMES[first]), b -> {
                first = (first + 1) % ITEMS.length;
                b.setMessage(Text.literal("Предмет 1: " + NAMES[first]));
                save();
            }).dimensions(x, y, 200, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Предмет 2: " + NAMES[second]), b -> {
                second = (second + 1) % ITEMS.length;
                b.setMessage(Text.literal("Предмет 2: " + NAMES[second]));
                save();
            }).dimensions(x, y + 25, 200, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close())
                    .dimensions(x, y + 55, 200, 20).build());
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            super.render(context, mouseX, mouseY, delta);
            context.drawCenteredTextWithShadow(textRenderer, title,
                    width / 2, height / 2 - 55, 0xFFFFFFFF);
        }
    }
}
