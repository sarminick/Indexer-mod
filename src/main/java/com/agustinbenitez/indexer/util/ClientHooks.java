package com.agustinbenitez.indexer.util;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class ClientHooks {
    public static Runnable openManualScreen = () -> {};
    public static BiConsumer<ItemStack, Integer> openCustomTagFilterScreen = (stack, slot) -> {};
    public static BiConsumer<ItemStack, Integer> openNameFilterScreen = (stack, slot) -> {};
    public static BiConsumer<ItemStack, Integer> openAttributeFilterScreen = (stack, slot) -> {};
    public static Consumer<CustomPacketPayload> sendToServer = payload -> {};
    public static BiConsumer<Level, BlockPos> onPipeRenderDataChanged = (level, pos) -> {};
    public static BiConsumer<Level, BlockPos> onPipeRemoved = (level, pos) -> {};

    private ClientHooks() {}
}
