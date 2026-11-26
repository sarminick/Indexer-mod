package com.agustinbenitez.indexer.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class BaseFilterItem extends Item {
    
    public BaseFilterItem(Properties properties) {
        super(properties);
    }
    
    @SuppressWarnings("deprecation")
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag isAdvanced) {
        tooltipAdder.accept(Component.translatable("item.indexer.base_filter.tooltip"));
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, isAdvanced);
    }
}