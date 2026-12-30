package net.stillborough.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Version differences in the shared game code. */
public final class Compat {
    private Compat() {
    }

    public static ResourceLocation id(String namespace, String path) {
//? if >=1.21 {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
//?} else {
        /*return new ResourceLocation(namespace, path);
        *///?}
    }

    public static Item.Properties itemProperties(Item.Properties properties, ResourceLocation id) {
//? if >=1.21.11 {
        /*return properties.setId(net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.ITEM, id));
        *///?} else {
        return properties;
        //?}
    }

    /** An item that places a block takes the block's name, not an item translation key. */
    public static Item.Properties blockItemProperties(Item.Properties properties,
            ResourceLocation id) {
//? if >=1.21.11 {
        /*properties.useBlockDescriptionPrefix();
        *///?}
        return itemProperties(properties, id);
    }

    public static BlockBehaviour.Properties blockProperties(
            BlockBehaviour.Properties properties, ResourceLocation id) {
//? if >=1.21.11 {
        /*return properties.setId(net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.BLOCK, id));
        *///?} else {
        return properties;
        //?}
    }

    public static InteractionResult sidedSuccess(boolean client) {
//? if >=1.21.11 {
        /*return client ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        *///?} else {
        return InteractionResult.sidedSuccess(client);
        //?}
    }

    public static LootTable lootTable(ServerLevel level, ResourceLocation id) {
//? if >=1.21 {
        return level.getServer().reloadableRegistries().getLootTable(
                net.minecraft.resources.ResourceKey.create(
                        net.minecraft.core.registries.Registries.LOOT_TABLE, id));
//?} else {
        /*return level.getServer().getLootData().getLootTable(id);
        *///?}
    }

    public static java.util.List<ItemStack> rollLoot(
            ServerLevel level, ResourceLocation id, BlockPos pos, Player player) {
        LootTable table = lootTable(level, id);
        LootParams parameters = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withLuck(player.getLuck())
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .create(LootContextParamSets.CHEST);
        return table.getRandomItems(parameters);
    }

    public static EquipmentSlot slotForHand(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
    }

    public static void hurt(ItemStack stack, int amount, @Nullable LivingEntity entity,
            EquipmentSlot slot) {
        if (entity == null) {
            int damage = stack.getDamageValue() + amount;
            if (damage >= stack.getMaxDamage()) {
                stack.shrink(1);
            } else {
                stack.setDamageValue(damage);
            }
            return;
        }
//? if >=1.21 {
        stack.hurtAndBreak(amount, entity, slot);
//?} else {
        /*stack.hurtAndBreak(amount, entity, broken -> {
            if (broken instanceof Player player) {
                player.broadcastBreakEvent(slot);
            }
        });
        *///?}
    }

    public static void addCooldown(Player player, Item item, int ticks) {
//? if >=1.21.11 {
        /*player.getCooldowns().addCooldown(new ItemStack(item), ticks);
        *///?} else {
        player.getCooldowns().addCooldown(item, ticks);
        //?}
    }

    public static boolean onCooldown(Player player, Item item) {
//? if >=1.21.11 {
        /*return player.getCooldowns().isOnCooldown(new ItemStack(item));
        *///?} else {
        return player.getCooldowns().isOnCooldown(item);
        //?}
    }

    public static void sendMessage(Player player, net.minecraft.network.chat.Component message,
            boolean overlay) {
//? if >=26.3 {
        /*if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(message, overlay);
        } else {
            player.sendSystemMessage(message);
        }
        *///?} else {
        player.displayClientMessage(message, overlay);
        //?}
    }
}
