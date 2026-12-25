package de.joh.tnl.networking;

import de.joh.tnl.TomesAndLibs;
import de.joh.tnl.networking.packet.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Communication between client and server with packages of this mod.
 * @author Joh0210
 */
@EventBusSubscriber(modid = TomesAndLibs.MOD_ID)
public class ModMessages {
    private static final String PROTOCOL_VERSION = "1.0";

    /**
     * The handlers are called on the main thread.
     */
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event){
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);

        registrar.playToClient(ToggleCurioBoostEnabledS2CPacket.TYPE, ToggleCurioBoostEnabledS2CPacket.STREAM_CODEC, ToggleCurioBoostEnabledS2CPacket::handle);
        registrar.playToClient(ToggleCurioBoostStringS2CPacket.TYPE, ToggleCurioBoostStringS2CPacket.STREAM_CODEC, ToggleCurioBoostStringS2CPacket::handle);
        registrar.playToServer(IncrementWeatherC2SPacket.TYPE, IncrementWeatherC2SPacket.STREAM_CODEC, IncrementWeatherC2SPacket::handle);
    }

    public static void sendToServer(CustomPacketPayload message){
        PacketDistributor.sendToServer(message);
    }

    public static void sendToPlayer(CustomPacketPayload message, ServerPlayer player){
        PacketDistributor.sendToPlayer(player, message);
    }
}
