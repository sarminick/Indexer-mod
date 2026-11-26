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
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;

import java.util.function.Consumer;
import com.agustinbenitez.indexer.util.ClientHooks;

public class CustomTagFilterItem extends Item {

    public CustomTagFilterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);

        if (level.isClientSide()) {
            // Abrir la GUI en el cliente
            int slotIndex = player.getInventory().getSelectedSlot();
            if (hand == InteractionHand.OFF_HAND) {
                slotIndex = 40; // Slot de la mano secundaria
            }
            ClientHooks.openCustomTagFilterScreen.accept(itemStack, slotIndex);
        }

        return InteractionResult.SUCCESS;
    }

    @SuppressWarnings("deprecation")
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context,
            TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag isAdvanced) {
        tooltipAdder.accept(Component.translatable("item.indexer.custom_tag_filter.description"));

        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData != null) {
            CompoundTag tag = customData.copyTag();
            if (tag.contains("custom_tag_filter")) {
                String filter = tag.getStringOr("custom_tag_filter", "");
                Component filterComponent = Component.translatable("item.indexer.custom_tag_filter.current_filter",
                        Component.literal(filter).withStyle(style -> style.withColor(0x55FF55))); // Verde
                tooltipAdder.accept(filterComponent);
                super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, isAdvanced);
                return;
            }
        }
        tooltipAdder.accept(Component.translatable("item.indexer.custom_tag_filter.no_filter"));

        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, isAdvanced);
    }

    public String getFilter(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData != null) {
            CompoundTag tag = customData.copyTag();
            if (tag.contains("custom_tag_filter")) {
                return tag.getStringOr("custom_tag_filter", "");
            }
        }
        return "";
    }

    public void setFilter(ItemStack stack, String filter) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, (tag) -> {
            tag.putString("custom_tag_filter", filter);
        });
    }
}
