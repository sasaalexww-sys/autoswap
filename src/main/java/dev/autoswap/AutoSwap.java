package dev.autoswap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class AutoSwap implements ClientModInitializer {
    // Что меняем в левой руке: тотем (талисман) <-> голова (сфера)
    private static final Item FIRST = Items.TOTEM_OF_UNDYING;
    private static final Item SECOND = Items.PLAYER_HEAD;
    private static final int OFFHAND_BUTTON = 40;

    @Override
    public void onInitializeClient() {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autoswap.swap",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                KeyBinding.Category.create(Identifier.of("autoswap", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.wasPressed()) {
                swap(client);
            }
        });
    }

    // Одно нажатие = один свап
    private static void swap(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null) return;

        ItemStack offhand = client.player.getOffHandStack();
        Item wanted = offhand.isOf(FIRST) ? SECOND : FIRST;
        var handler = client.player.playerScreenHandler;

        // слоты 9-44: инвентарь и хотбар
        for (int slot = 9; slot <= 44; slot++) {
            if (handler.getSlot(slot).getStack().isOf(wanted)) {
                client.interactionManager.clickSlot(handler.syncId, slot,
                        OFFHAND_BUTTON, SlotActionType.SWAP, client.player);
                return;
            }
        }
        client.player.sendMessage(Text.literal("AutoSwap: нечего свапать"), true);
    }
}
