package de.joh.tnl.networking.packet;

import de.joh.tnl.RLoc;
import de.joh.tnl.capabilities.ClientCurioBoost;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record ToggleCurioBoostEnabledS2CPacket(boolean isEnabled) implements CustomPacketPayload {
    public static final Type<ToggleCurioBoostEnabledS2CPacket> TYPE = new Type<>(RLoc.create("toggle_curio_boost_enabled"));
    public static final StreamCodec<ByteBuf, ToggleCurioBoostEnabledS2CPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, ToggleCurioBoostEnabledS2CPacket::isEnabled,
            ToggleCurioBoostEnabledS2CPacket::new);

    @Override
    public @NotNull Type<ToggleCurioBoostEnabledS2CPacket> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        ClientCurioBoost.setEnabled(isEnabled);
    }
}
