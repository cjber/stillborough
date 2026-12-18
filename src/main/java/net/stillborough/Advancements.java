package net.stillborough;

import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.server.network.ServerPlayerEntity;

/** Grants the advancements whose triggers live in code rather than in vanilla criteria. */
public final class Advancements {
    public static final String CLEARING_THE_WAY = "clearing_the_way";
    public static final String TIMBER = "timber";
    public static final String MIND_YOUR_STEP = "mind_your_step";
    public static final String JIMMIED = "jimmied";

    private Advancements() {
    }

    public static void grant(ServerPlayerEntity player, String name) {
        AdvancementEntry advancement = player.server.getAdvancementLoader().get(Stillborough.id("adventure/" + name));
        if (advancement != null) {
            player.getAdvancementTracker().grantCriterion(advancement, "done");
        }
    }
}
