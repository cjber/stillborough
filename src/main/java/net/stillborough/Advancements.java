package net.stillborough;

import net.minecraft.server.level.ServerPlayer;
//? if >=1.21 {
import net.minecraft.advancements.AdvancementHolder;
//?} else {
/*import net.minecraft.advancements.Advancement;
*///?}

/** Grants the advancements whose triggers live in code rather than in vanilla criteria. */
public final class Advancements {
    public static final String CLEARING_THE_WAY = "clearing_the_way";
    public static final String TIMBER = "timber";
    public static final String MIND_YOUR_STEP = "mind_your_step";
    public static final String JIMMIED = "jimmied";

    private Advancements() {
    }

    public static void grant(ServerPlayer player, String name) {
//? if >=1.21 {
        AdvancementHolder advancement = player.level().getServer().getAdvancements()
                .get(Stillborough.id("adventure/" + name));
        if (advancement != null) {
            player.getAdvancements().award(advancement, "done");
        }
//?} else {
        /*Advancement advancement = player.level().getServer().getAdvancements()
                .getAdvancement(Stillborough.id("adventure/" + name));
        if (advancement != null) {
            player.getAdvancements().award(advancement, "done");
        }
        *///?}
    }
}
