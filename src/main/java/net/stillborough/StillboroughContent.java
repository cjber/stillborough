package net.stillborough;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
//? if >=1.21.11 {
/*import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
*///?} else if >=1.21 {
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
//?} else {
/*import net.minecraft.world.item.Tiers;
*///?}
import net.stillborough.block.RottenPlanksBlock;
import net.stillborough.block.StrongboxBlock;
import net.stillborough.compat.Compat;
import net.stillborough.item.CrowbarItem;
import net.stillborough.item.HatchetItem;
import net.stillborough.item.MacheteItem;
import net.stillborough.platform.Platform;

/** Every block, item and tag the mod adds. */
public final class StillboroughContent {
    /** Undergrowth a machete clears in one swing. */
    public static final TagKey<Block> MACHETE_CLEARABLE =
            TagKey.create(Registries.BLOCK, Stillborough.id("machete_clearable"));
    /** Soft plant blocks a machete cuts quickly. */
    public static final TagKey<Block> MACHETE_MINEABLE =
            TagKey.create(Registries.BLOCK, Stillborough.id("machete_mineable"));

    public static Supplier<Block> ROTTEN_PLANKS;
    public static Supplier<Item> ROTTEN_PLANKS_ITEM;
    public static Supplier<Item> MACHETE;
    public static Supplier<Item> HATCHET;
    public static Supplier<Block> STRONGBOX;
    public static Supplier<Item> STRONGBOX_ITEM;
    public static Supplier<Item> CROWBAR;

    private StillboroughContent() {
    }

    static void register() {
        Platform platform = Platform.get();

        ROTTEN_PLANKS = platform.registerBlock(Stillborough.id("rotten_planks"),
                () -> new RottenPlanksBlock(Compat.blockProperties(
                        withSound(BlockBehaviour.Properties.of()
                                .mapColor(MapColor.WOOD)
                                .instrument(NoteBlockInstrument.BASS)
                                .strength(0.6F)
                                .ignitedByLava(), true),
                        Stillborough.id("rotten_planks"))));
        ROTTEN_PLANKS_ITEM = platform.registerItem(Stillborough.id("rotten_planks"),
                () -> new BlockItem(ROTTEN_PLANKS.get(),
                        Compat.blockItemProperties(new Item.Properties(),
                                Stillborough.id("rotten_planks"))));

        MACHETE = platform.registerItem(Stillborough.id("machete"),
                () -> new MacheteItem(Compat.itemProperties(macheteProperties(),
                        Stillborough.id("machete"))));

        HATCHET = platform.registerItem(Stillborough.id("hatchet"),
                () -> new HatchetItem(Compat.itemProperties(hatchetProperties(),
                        Stillborough.id("hatchet"))));

        STRONGBOX = platform.registerBlock(Stillborough.id("strongbox"),
                () -> new StrongboxBlock(Compat.blockProperties(
                        withSound(BlockBehaviour.Properties.of()
                                .mapColor(MapColor.METAL)
                                .instrument(NoteBlockInstrument.IRON_XYLOPHONE)
                                .strength(4.0F, 1200.0F)
                                .noOcclusion(), false),
                        Stillborough.id("strongbox"))));
        STRONGBOX_ITEM = platform.registerItem(Stillborough.id("strongbox"),
                () -> new BlockItem(STRONGBOX.get(),
                        Compat.blockItemProperties(new Item.Properties(),
                                Stillborough.id("strongbox"))));

        CROWBAR = platform.registerItem(Stillborough.id("crowbar"),
                () -> new CrowbarItem(Compat.itemProperties(crowbarProperties(),
                        Stillborough.id("crowbar"))));
    }

    static void addToCreativeTab() {
        Platform platform = Platform.get();
        platform.modifyCreativeTab(tab("combat"),
                output -> output.addAfter(Items.IRON_SWORD, MACHETE.get()));
        platform.modifyCreativeTab(tab("tools_and_utilities"), output -> {
            output.addAfter(Items.IRON_AXE, HATCHET.get());
            output.addAfter(HATCHET.get(), CROWBAR.get());
        });
        platform.modifyCreativeTab(tab("building_blocks"),
                output -> output.addAfter(Items.DARK_OAK_PLANKS, ROTTEN_PLANKS_ITEM.get()));
        platform.modifyCreativeTab(tab("functional_blocks"),
                output -> output.addAfter(Items.CHEST, STRONGBOX_ITEM.get()));
    }

    private static ResourceKey<CreativeModeTab> tab(String path) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, Compat.id("minecraft", path));
    }

    private static BlockBehaviour.Properties withSound(BlockBehaviour.Properties properties,
            boolean wood) {
//? if >=26.4 {
        /*return properties.sound(wood
                ? net.minecraft.world.level.block.sounds.BlockSoundSets.WOOD
                : net.minecraft.world.level.block.sounds.BlockSoundSets.METAL);
        *///?} else {
        return properties.sound(wood
                ? net.minecraft.world.level.block.SoundType.WOOD
                : net.minecraft.world.level.block.SoundType.METAL);
//?}
    }

    private static Item.Properties macheteProperties() {
//? if >=1.21.11 {
        /*return new Item.Properties()
                .sword(ToolMaterial.IRON, 3.0F, -2.2F);
        *///?} else if >=1.21 {
        return new Item.Properties()
                .durability(Tiers.IRON.getUses())
                .attributes(SwordItem.createAttributes(Tiers.IRON, 3, -2.2F));
//?} else {
        /*return new Item.Properties();
        *///?}
    }

    private static Item.Properties hatchetProperties() {
//? if >=1.21.11 {
        /*return new Item.Properties().axe(ToolMaterial.IRON, 4.0F, -2.7F);
        *///?} else if >=1.21 {
        return new Item.Properties()
                .durability(Tiers.IRON.getUses())
                .attributes(DiggerItem.createAttributes(Tiers.IRON, 4.0F, -2.7F));
//?} else {
        /*return new Item.Properties();
        *///?}
    }

    private static Item.Properties crowbarProperties() {
        Item.Properties properties = new Item.Properties().durability(250);
//? if >=1.21.11 {
        /*return properties.repairable(Items.IRON_INGOT).attributes(crowbarAttributes());
        *///?} else if >=1.21 {
        return properties.attributes(crowbarAttributes());
//?} else {
        /*return properties;
        *///?}
    }

//? if >=1.21 {
    private static ItemAttributeModifiers crowbarAttributes() {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(
                        net.minecraft.world.item.Item.BASE_ATTACK_DAMAGE_ID, 3.0,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(
                        net.minecraft.world.item.Item.BASE_ATTACK_SPEED_ID, -2.6,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build();
    }
//?}
}
