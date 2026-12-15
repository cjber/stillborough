package net.stillborough.test;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public final class StillboroughTests implements FabricGameTest {
    @GameTest(templateName = "stillborough:city")
    public void cityContainsMachete(TestContext test) {
        ItemStack machete = findWeapon(test, "city", "machete");
        test.assertTrue(machete.getItem() instanceof SwordItem && machete.isIn(ItemTags.SWORDS),
                "The city machete must support sword use and enchantments");
        test.assertTrue(machete.getMiningSpeedMultiplier(Blocks.COBWEB.getDefaultState()) > 1,
                "The machete must cut cobwebs");
        test.complete();
    }

    @GameTest(templateName = "stillborough:farm")
    public void farmContainsHatchet(TestContext test) {
        ItemStack hatchet = findWeapon(test, "farm", "hatchet");
        test.assertTrue(hatchet.getItem() instanceof AxeItem && hatchet.isIn(ItemTags.AXES),
                "The farm hatchet must support axe use and enchantments");
        test.assertTrue(hatchet.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState()) > 1,
                "The hatchet must chop logs");
        test.complete();
    }

    private static ItemStack findWeapon(TestContext test, String place, String weapon) {
        var id = Identifier.of("stillborough", place);
        var registries = test.getWorld().getRegistryManager();
        var set = registries.get(RegistryKeys.STRUCTURE_SET).getOrThrow(RegistryKey.of(RegistryKeys.STRUCTURE_SET, id));
        var structure = registries.get(RegistryKeys.STRUCTURE).getOrThrow(RegistryKey.of(RegistryKeys.STRUCTURE, id));
        test.assertTrue(set.structures().stream().anyMatch(entry -> entry.structure().value() == structure),
                place + " must be enabled for world generation");

        // GameTest places the first template layer one block above its structure block.
        var container = test.getBlockEntity(new BlockPos(4, 3, 4));
        test.assertTrue(container instanceof BarrelBlockEntity, "Missing tool barrel in " + place);
        var barrel = (BarrelBlockEntity) container;
        var item = Registries.ITEM.getOrThrow(RegistryKey.of(RegistryKeys.ITEM, Identifier.of("stillborough", weapon)));
        for (int slot = 0; slot < barrel.size(); slot++) {
            ItemStack stack = barrel.getStack(slot);
            if (stack.isOf(item)) {
                var modifiers = stack.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS,
                        AttributeModifiersComponent.DEFAULT);
                test.assertTrue(modifiers.modifiers().stream().anyMatch(modifier ->
                        modifier.slot() == AttributeModifierSlot.MAINHAND
                                && modifier.attribute().equals(EntityAttributes.GENERIC_ATTACK_DAMAGE)
                                && modifier.modifier().value() > 0),
                        weapon + " must increase main-hand attack damage");
                return stack;
            }
        }
        throw new AssertionError("Missing " + weapon + " in the " + place + " barrel");
    }
}
