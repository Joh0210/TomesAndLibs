package de.joh.tnl.networking.packet;

import de.joh.tnl.RLoc;
import de.joh.tnl.capabilities.ClientCurioBoost;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record ToggleCurioBoostStringS2CPacket(String id, boolean isBlacklisted) implements CustomPacketPayload {
    public static final Type<ToggleCurioBoostStringS2CPacket> TYPE = new Type<>(RLoc.create("toggle_curio_boost_string"));
    public static final StreamCodec<ByteBuf, ToggleCurioBoostStringS2CPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ToggleCurioBoostStringS2CPacket::id,
            ByteBufCodecs.BOOL, ToggleCurioBoostStringS2CPacket::isBlacklisted,
            ToggleCurioBoostStringS2CPacket::new);

    @Override
    public @NotNull Type<ToggleCurioBoostStringS2CPacket> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        if (isBlacklisted) {
            ClientCurioBoost.blacklistID(id);
        } else {
            ClientCurioBoost.whitelistID(id);
        }
    }
}
