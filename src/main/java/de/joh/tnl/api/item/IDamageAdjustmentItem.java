package de.joh.tnl.api.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Interface for a special type of curios item that modifies incoming and outgoing damage based on conditions.
 * <br>The adjustments are applied by Tomes And Libs (see {@link de.joh.tnl.event.DamageEventHandler}), so an item of
 * any mod only has to implement this interface.
 * <br>They are applied before armor and shields. Hits the target ignores, because it was hurt just before, are skipped.
 * @author Joh0210
 */
public interface IDamageAdjustmentItem {

    /**
     * Defines if an item should apply it's mod on DEFENDS.
     * <br> All costs must be paid within this method.
     * @return if true apply the mod
     */
    boolean canAdjustDefending(LivingIncomingDamageEvent event, Player defender, ItemStack damageAdjustmentItem);

    /**
     * Adjustment for Defending
     * @param amount the amount of dmg before the adjustment
     * @return the amount of dmg, after the adjustment
     */
    float adjustDefending(LivingIncomingDamageEvent event, Player defender, ItemStack damageAdjustmentItem, float amount);

    /**
     * Defines if an item should apply it's mod on ATTACKS.
     * <br> All costs must be paid within this method.
     * @return if true apply the mod
     */
    boolean canAdjustAttacking(LivingIncomingDamageEvent event, Player attacker, ItemStack damageAdjustmentItem);

    /**
     * Adjustment for Attacking
     * @param amount the amount of dmg before the adjustment
     * @return the amount of dmg, after the adjustment
     */
    float adjustAttacking(LivingIncomingDamageEvent event, Player attacker, ItemStack damageAdjustmentItem, float amount);
}
