package com.agustinbenitez.indexer.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;
import com.agustinbenitez.indexer.util.ClientHooks;

public class NameFilterItem extends Item {

    public NameFilterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);

        if (level.isClientSide()) {
            // Obtener el índice del slot del item en el inventario
            int slotIndex = -1;
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                if (player.getInventory().getItem(i) == itemStack) {
                    slotIndex = i;
                    break;
                }
            }

            final int finalSlotIndex = slotIndex;
            ClientHooks.openNameFilterScreen.accept(itemStack, finalSlotIndex);
        }

        return InteractionResult.SUCCESS;
    }

    @SuppressWarnings("deprecation")
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context,
            TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag isAdvanced) {
        tooltipAdder.accept(Component.translatable("item.indexer.name_filter.tooltip"));
        tooltipAdder.accept(Component.translatable("item.indexer.name_filter.description"));

        net.minecraft.world.item.component.CustomData customData = stack
                .get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        if (customData != null) {
            CompoundTag tag = customData.copyTag();
            if (tag.contains("custom_name")) {
                String customName = tag.getStringOr("custom_name", "");
                if (!customName.isEmpty()) {
                    tooltipAdder.accept(Component.literal("§eNombre configurado: " + customName));
                    return;
                }
            }
        }
        tooltipAdder.accept(Component.literal("§7Haz clic derecho para configurar"));
    }

    /**
     * Obtiene el nombre personalizado configurado en el filtro
     */
    public String getCustomName(ItemStack stack) {
        net.minecraft.world.item.component.CustomData customData = stack
                .get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        if (customData != null) {
            CompoundTag tag = customData.copyTag();
            if (tag.contains("custom_name")) {
                return tag.getStringOr("custom_name", "");
            }
        }
        return "";
    }

    /**
     * Establece el nombre personalizado en el filtro
     */
    public void setCustomName(ItemStack stack, String customName) {
        net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                stack, (tag) -> {
                    tag.putString("custom_name", customName);
                });
    }
}
