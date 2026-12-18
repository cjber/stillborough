package net.stillborough;

import java.util.List;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.enums.NoteBlockInstrument;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.ToolComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.sound.BlockSoundGroup;
import net.stillborough.block.RottenPlanksBlock;
import net.stillborough.block.StrongboxBlock;
import net.stillborough.item.CrowbarItem;
import net.stillborough.item.HatchetItem;
import net.stillborough.item.MacheteItem;

/** Every block, item and tag the mod adds. */
public final class StillboroughContent {
    /** Undergrowth a machete clears in one swing. */
    public static final TagKey<Block> MACHETE_CLEARABLE = TagKey.of(RegistryKeys.BLOCK, Stillborough.id("machete_clearable"));
    /** Soft plant blocks a machete cuts quickly. */
    public static final TagKey<Block> MACHETE_MINEABLE = TagKey.of(RegistryKeys.BLOCK, Stillborough.id("machete_mineable"));

    public static final Block ROTTEN_PLANKS = Registry.register(Registries.BLOCK, Stillborough.id("rotten_planks"),
            new RottenPlanksBlock(AbstractBlock.Settings.create()
                    .mapColor(MapColor.BROWN)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(0.6F)
                    .sounds(BlockSoundGroup.WOOD)
                    .burnable()));

    public static final Item ROTTEN_PLANKS_ITEM = Registry.register(Registries.ITEM, Stillborough.id("rotten_planks"),
            new BlockItem(ROTTEN_PLANKS, new Item.Settings()));

    public static final Item MACHETE = Registry.register(Registries.ITEM, Stillborough.id("machete"),
            new MacheteItem(ToolMaterials.IRON, new Item.Settings()
                    .attributeModifiers(SwordItem.createAttributeModifiers(ToolMaterials.IRON, 3, -2.2F))));

    public static final Item HATCHET = Registry.register(Registries.ITEM, Stillborough.id("hatchet"),
            new HatchetItem(ToolMaterials.IRON, new Item.Settings()
                    .attributeModifiers(AxeItem.createAttributeModifiers(ToolMaterials.IRON, 4, -2.7F))));

    public static final Block STRONGBOX = Registry.register(Registries.BLOCK, Stillborough.id("strongbox"),
            new StrongboxBlock(AbstractBlock.Settings.create()
                    .mapColor(MapColor.IRON_GRAY)
                    .instrument(NoteBlockInstrument.IRON_XYLOPHONE)
                    .strength(4.0F, 1200.0F)
                    .sounds(BlockSoundGroup.METAL)
                    .nonOpaque()));

    public static final Item STRONGBOX_ITEM = Registry.register(Registries.ITEM, Stillborough.id("strongbox"),
            new BlockItem(STRONGBOX, new Item.Settings()));

    public static final Item CROWBAR = Registry.register(Registries.ITEM, Stillborough.id("crowbar"),
            new CrowbarItem(new Item.Settings().maxDamage(250).attributeModifiers(AttributeModifiersComponent.builder()
                    .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, new EntityAttributeModifier(
                            Item.BASE_ATTACK_DAMAGE_MODIFIER_ID, 3.0, EntityAttributeModifier.Operation.ADD_VALUE),
                            AttributeModifierSlot.MAINHAND)
                    .add(EntityAttributes.GENERIC_ATTACK_SPEED, new EntityAttributeModifier(
                            Item.BASE_ATTACK_SPEED_MODIFIER_ID, -2.6, EntityAttributeModifier.Operation.ADD_VALUE),
                            AttributeModifierSlot.MAINHAND)
                    .build())));

    private StillboroughContent() {
    }

    static void register() {
        // SwordItem writes its own cobweb-only tool rules in its constructor, so the machete's
        // wider rules replace them once the default components are built.
        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(MACHETE, builder ->
                builder.add(DataComponentTypes.TOOL, new ToolComponent(List.of(
                        ToolComponent.Rule.ofAlwaysDropping(List.of(Blocks.COBWEB), 15.0F),
                        ToolComponent.Rule.of(MACHETE_MINEABLE, 12.0F),
                        ToolComponent.Rule.of(BlockTags.SWORD_EFFICIENT, 1.5F)), 1.0F, 1))));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT)
                .register(entries -> entries.addAfter(Items.IRON_SWORD, MACHETE));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS)
                .register(entries -> entries.addAfter(Items.IRON_AXE, HATCHET));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS)
                .register(entries -> entries.addAfter(Items.DARK_OAK_PLANKS, ROTTEN_PLANKS_ITEM));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS)
                .register(entries -> entries.addAfter(HATCHET, CROWBAR));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL)
                .register(entries -> entries.addAfter(Items.CHEST, STRONGBOX_ITEM));
    }
}
