package com.agustinbenitez.indexer.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class ToolsFilterItem extends Item {
    
    public ToolsFilterItem(Properties properties) {
        super(properties);
    }
    
    @SuppressWarnings("deprecation")
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag isAdvanced) {
        tooltipAdder.accept(Component.translatable("item.indexer.tools_filter.tooltip"));
        tooltipAdder.accept(Component.translatable("item.indexer.tools_filter.description"));
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, isAdvanced);
    }
}
