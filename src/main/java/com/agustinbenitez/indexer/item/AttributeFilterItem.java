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

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;

public class AttributeFilterItem extends Item {

    public AttributeFilterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand usedHand) {
        ItemStack itemStack = player.getItemInHand(usedHand);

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
            ClientHooks.openAttributeFilterScreen.accept(itemStack, finalSlotIndex);
        }

        return InteractionResult.SUCCESS;
    }

    @SuppressWarnings("deprecation")
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context,
            TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag isAdvanced) {
        tooltipAdder.accept(Component.translatable("item.indexer.attribute_filter.tooltip"));
        tooltipAdder.accept(Component.translatable("item.indexer.attribute_filter.description"));

        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData != null) {
            CompoundTag tag = customData.copyTag();
            if (tag.contains("attribute_filter")) {
                String attribute = tag.getStringOr("attribute_filter", "");
                Component attributeComponent = Component.translatable("item.indexer.attribute_filter.current_attribute",
                        Component.literal(attribute).withStyle(style -> style.withColor(0x55FF55))); // Verde
                tooltipAdder.accept(attributeComponent);

                super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, isAdvanced);
                return;
            }
        }
        tooltipAdder.accept(Component.translatable("item.indexer.attribute_filter.no_attribute"));

        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, isAdvanced);
    }

    public String getAttribute(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData != null) {
            CompoundTag tag = customData.copyTag();
            if (tag.contains("attribute_filter")) {
                return tag.getStringOr("attribute_filter", "");
            }
        }
        return "";
    }

    public void setAttribute(ItemStack stack, String attribute) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, (tag) -> {
            tag.putString("attribute_filter", attribute);
        });
    }
}
