package net.stillborough.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** An iron bar with a claw: it pries Strongboxes open and repairs with iron ingots. */
public final class CrowbarItem extends Item {
    public CrowbarItem(Item.Properties properties) {
        super(properties);
    }

//? if <1.21.11 {
    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack ingredient) {
        return ingredient.is(Items.IRON_INGOT);
    }
//?}

//? if <1.21 {
    /*@Override
    @SuppressWarnings("deprecation")
    public com.google.common.collect.Multimap<net.minecraft.world.entity.ai.attributes.Attribute,
            net.minecraft.world.entity.ai.attributes.AttributeModifier> getDefaultAttributeModifiers(
            net.minecraft.world.entity.EquipmentSlot slot) {
        var modifiers = com.google.common.collect.ImmutableMultimap
                .<net.minecraft.world.entity.ai.attributes.Attribute,
                        net.minecraft.world.entity.ai.attributes.AttributeModifier>builder()
                .putAll(super.getDefaultAttributeModifiers(slot));
        if (slot == net.minecraft.world.entity.EquipmentSlot.MAINHAND) {
            modifiers.put(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE,
                    new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                            BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", 3.0,
                            net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
            modifiers.put(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED,
                    new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                            BASE_ATTACK_SPEED_UUID, "Weapon modifier", -2.6,
                            net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
        }
        return modifiers.build();
    }
    *///?}
}
