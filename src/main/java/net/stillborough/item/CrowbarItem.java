package net.stillborough.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** An iron bar with a claw: it pries Strongboxes open (see StrongboxBlock) and repairs with iron ingots. */
public final class CrowbarItem extends Item {
    public CrowbarItem(Settings settings) {
        super(settings);
    }

    @Override
    public boolean canRepair(ItemStack stack, ItemStack ingredient) {
        return ingredient.isOf(Items.IRON_INGOT);
    }
}
