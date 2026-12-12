package de.joh.tnl.event;

import de.joh.tnl.TomesAndLibs;
import de.joh.tnl.api.event.DragonMagicChangeEvent;
import de.joh.tnl.api.item.CurioFamilies;
import de.joh.tnl.api.item.DragonMagicRegistry;
import de.joh.tnl.api.item.IDragonMagicItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.event.CurioChangeEvent;
import top.theillusivec4.curios.api.event.CurioEquipEvent;

/**
 * These event handlers take care of processing events which are on the server and client. (No damage events)
 * Functions marked with @SubscribeEvent are called by the forge event bus handler.
 */
@Mod.EventBusSubscriber(modid = TomesAndLibs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CommonEventHandler {
    @SubscribeEvent
    public static void onLivingEquipmentChange(LivingEquipmentChangeEvent event){
        if(event.getSlot().getType() == EquipmentSlot.Type.ARMOR){
            onEquipmentChange(event.getEntity(), event.getFrom(), event.getTo());
        }
    }

    @SubscribeEvent
    public static void onLivingEquipmentChange(CurioChangeEvent event){
        onEquipmentChange(event.getEntity(), event.getFrom(), event.getTo());
    }

    /**
     * Only one curio of each family can be worn at a time.
     * @see CurioFamilies
     */
    @SubscribeEvent
    public static void onCurioEquip(CurioEquipEvent event){
        CurioFamilies.eventHandleEquip(event);
    }

    private static void onEquipmentChange(LivingEntity entity, ItemStack from, ItemStack to){
        if(entity instanceof Player player){
            IDragonMagicItem fromDragonMagic = DragonMagicRegistry.get(from);
            if(fromDragonMagic != null){
                fromDragonMagic.onDMDiscard(from, player);
            }

            IDragonMagicItem toDragonMagic = DragonMagicRegistry.get(to);
            if(toDragonMagic != null && toDragonMagic.hasDragonMagic(player)){
                toDragonMagic.onDMEquip(to, player);
            }
        }
    }

    @SubscribeEvent
    public static void onDragonMagicChangeEvent(DragonMagicChangeEvent event) {
        Player player = event.getEntity();

        CuriosApi.getCuriosInventory(player).ifPresent(curiosProvider -> curiosProvider.getCurios().forEach((identifier, stackHandler) -> {
            for (int k = 0; k < stackHandler.getSlots(); k++) {
                onDragonMagicChange(stackHandler.getStacks().getStackInSlot(k), player, event.enabling);
            }
        }));

        for (ItemStack stack : player.getArmorSlots()) {
            onDragonMagicChange(stack, player, event.enabling);
        }
    }

    private static void onDragonMagicChange(ItemStack stack, Player player, boolean enabling){
        IDragonMagicItem dragonMagic = DragonMagicRegistry.get(stack);
        if (dragonMagic != null) {
            if (enabling) {
                dragonMagic.onDMEquip(stack, player);
            } else {
                dragonMagic.onDMDiscard(stack, player);
            }
        }
    }
}
