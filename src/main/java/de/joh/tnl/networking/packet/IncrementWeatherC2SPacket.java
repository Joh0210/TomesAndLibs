package de.joh.tnl.networking.packet;

import de.joh.tnl.RLoc;
import de.joh.tnl.api.item.ScrollableItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record IncrementWeatherC2SPacket(boolean inverted) implements CustomPacketPayload {
    public static final Type<IncrementWeatherC2SPacket> TYPE = new Type<>(RLoc.create("increment_weather"));
    public static final StreamCodec<ByteBuf, IncrementWeatherC2SPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, IncrementWeatherC2SPacket::inverted,
            IncrementWeatherC2SPacket::new);

    @Override
    public @NotNull Type<IncrementWeatherC2SPacket> type() {
        return TYPE;
    }

    /**
     * Processing of the event on the SERVER SIDE!
     */
    public void handle(IPayloadContext context){
        Player player = context.player();
        if(player.getItemBySlot(EquipmentSlot.MAINHAND).getItem() instanceof ScrollableItem staff){
            staff.incrementIterator(player.getItemBySlot(EquipmentSlot.MAINHAND), inverted, player);
        }
    }
}
