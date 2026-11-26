package com.agustinbenitez.indexer.util;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class ClientHooks {
    public static Runnable openManualScreen = () -> {};
    public static BiConsumer<ItemStack, Integer> openCustomTagFilterScreen = (stack, slot) -> {};
    public static BiConsumer<ItemStack, Integer> openNameFilterScreen = (stack, slot) -> {};
    public static BiConsumer<ItemStack, Integer> openAttributeFilterScreen = (stack, slot) -> {};
    public static Consumer<CustomPacketPayload> sendToServer = payload -> {};

    private ClientHooks() {}
}
