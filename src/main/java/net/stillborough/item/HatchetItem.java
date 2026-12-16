package net.stillborough.item;

import net.minecraft.item.AxeItem;
import net.minecraft.item.ToolMaterial;

/** An axe that fells a whole tree when it cuts one of its logs; see {@link TreeFeller}. */
public final class HatchetItem extends AxeItem {
    public HatchetItem(ToolMaterial material, Settings settings) {
        super(material, settings);
    }
}
