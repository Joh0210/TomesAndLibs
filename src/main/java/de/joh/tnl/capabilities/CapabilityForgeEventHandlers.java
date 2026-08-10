package de.joh.tnl.capabilities;


import de.joh.tnl.RLoc;
import de.joh.tnl.TomesAndLibs;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TomesAndLibs.MOD_ID,bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CapabilityForgeEventHandlers {
    public CapabilityForgeEventHandlers() {
    }

    @SubscribeEvent
    public static void attachEntityCapability(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            event.addCapability(RLoc.create("curio_boost"), new CurioBoostProvider());
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        Player player = event.getEntity();
        Player original = event.getOriginal();
        original.reviveCaps();
        player.getCapability(CurioBoostProvider.CURIO_BOOST).ifPresent(
                (magic) -> original.getCapability(CurioBoostProvider.CURIO_BOOST).ifPresent(
                        (oldMagic) -> magic.copyFrom(oldMagic, player)));
        event.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.register(CurioBoost.class);
    }
}
