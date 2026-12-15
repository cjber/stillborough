package net.stillborough;

import net.fabricmc.api.ModInitializer;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class Stillborough implements ModInitializer {
    @Override
    public void onInitialize() {
        var iron = ToolMaterials.IRON;
        Registry.register(Registries.ITEM, Identifier.of("stillborough", "machete"),
                new SwordItem(iron, new Item.Settings()
                        .attributeModifiers(SwordItem.createAttributeModifiers(iron, 3, -2.2F))));
        Registry.register(Registries.ITEM, Identifier.of("stillborough", "hatchet"),
                new AxeItem(iron, new Item.Settings()
                        .attributeModifiers(AxeItem.createAttributeModifiers(iron, 4, -2.7F))));
    }
}
