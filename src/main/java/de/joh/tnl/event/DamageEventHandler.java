package de.joh.tnl.event;

import de.joh.tnl.TomesAndLibs;
import de.joh.tnl.api.item.IDamageAdjustmentItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.concurrent.atomic.AtomicReference;

/**
 * These event handlers take care of processing damage events.
 * Functions marked with @SubscribeEvent are called by the forge event bus handler.
 * @author Joh0210
 */
@Mod.EventBusSubscriber(modid = TomesAndLibs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class DamageEventHandler {
    /**
     * Applies the {@link IDamageAdjustmentItem}s the defender and the attacker wear.
     * <br>Runs after the handlers with the default priority, so the adjustments act on the damage the other handlers
     * (including those of Dragon Magic and Relics and Factions and Curiosities) have already changed.
     */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingHurt(LivingHurtEvent event) {
        eventHandleDamageAdjustment(event);
    }

    /**
     * @return true if the event was canceled, because the adjusted damage fell below 0.5
     */
    private static boolean eventHandleDamageAdjustment(LivingHurtEvent event) {
        if (event.isCanceled()) return true;

        AtomicReference<Float> amount = new AtomicReference<>(event.getAmount());
        AtomicReference<Boolean> adjusted = new AtomicReference<>(false);

        if (event.getEntity() instanceof Player defender) {
            CuriosApi.getCuriosInventory(defender).ifPresent(curiosProvider -> curiosProvider.getCurios().forEach((identifier, stackHandler) -> {
                for (int k = 0; k < stackHandler.getSlots(); k++) {
                    ItemStack stack = stackHandler.getStacks().getStackInSlot(k);
                    if (!stack.isEmpty() && stack.getItem() instanceof IDamageAdjustmentItem damageAdjustmentItem) {
                        if (damageAdjustmentItem.canAdjustDefending(event, defender, stack)) {
                            amount.set(damageAdjustmentItem.adjustDefending(event, defender, stack, amount.get()));
                            adjusted.set(true);
                        }
                    }
                }
            }));
        }

        if (event.getSource().getEntity() instanceof Player attacker) {
            CuriosApi.getCuriosInventory(attacker).ifPresent(curiosProvider -> curiosProvider.getCurios().forEach((identifier, stackHandler) -> {
                for (int k = 0; k < stackHandler.getSlots(); k++) {
                    ItemStack stack = stackHandler.getStacks().getStackInSlot(k);
                    if (!stack.isEmpty() && stack.getItem() instanceof IDamageAdjustmentItem damageAdjustmentItem) {
                        if (damageAdjustmentItem.canAdjustAttacking(event, attacker, stack)) {
                            amount.set(damageAdjustmentItem.adjustAttacking(event, attacker, stack, amount.get()));
                            adjusted.set(true);
                        }
                    }
                }
            }));
        }

        if (adjusted.get() && amount.get() < 0.5f) {
            event.setCanceled(true);
            return true;
        }

        event.setAmount(amount.get());
        return false;
    }
}
