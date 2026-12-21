package net.stillborough.item;

//? if <1.21.11 {
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Tiers;
//?}
import net.minecraft.world.item.Item;

/** An axe that fells a whole tree when it cuts one of its logs; see {@link TreeFeller}. */
public final class HatchetItem extends
//? if <1.21.11 {
        AxeItem
//?} else {
        /*Item
        *///?}
{
    public HatchetItem(Item.Properties properties) {
//? if <1.21 {
        /*super(Tiers.IRON, 4.0F, -2.7F, properties);
        *///?} elif <1.21.11 {
        super(Tiers.IRON, properties);
//?} else {
        /*super(properties);
        *///?}
    }
}
