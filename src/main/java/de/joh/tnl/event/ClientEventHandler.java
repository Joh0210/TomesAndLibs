package de.joh.tnl.event;


import de.joh.tnl.TomesAndLibs;
import de.joh.tnl.api.item.ScrollableItem;
import de.joh.tnl.networking.ModMessages;
import de.joh.tnl.networking.packet.IncrementWeatherC2SPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * These event handlers take care of processing events which are on client side only.
 * Functions marked with @SubscribeEvent are called by the forge event bus handler.
 */
public class ClientEventHandler {
    @Mod.EventBusSubscriber(modid = TomesAndLibs.MOD_ID, value = Dist.CLIENT)
    public static class ClientForgeEvents{
        @SubscribeEvent
        public static void onMouseScroll(InputEvent.MouseScrollingEvent event){
            if (Minecraft.getInstance().player != null
                    && Minecraft.getInstance().player.getItemBySlot(EquipmentSlot.MAINHAND).getItem() instanceof ScrollableItem staff
                    && Minecraft.getInstance().player.isShiftKeyDown())
            {
                ModMessages.sendToServer(new IncrementWeatherC2SPacket(event.getScrollDelta() < 0));
                staff.incrementIterator(Minecraft.getInstance().player.getItemBySlot(EquipmentSlot.MAINHAND), event.getScrollDelta() < 0, Minecraft.getInstance().player);
                event.setCanceled(true);
            }
        }
    }
}
