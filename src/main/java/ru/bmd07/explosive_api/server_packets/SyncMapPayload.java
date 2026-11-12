package ru.bmd07.explosive_api.server_packets;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;
import ru.bmd07.explosive_api.internal.GunpowderCounter;

import java.util.HashMap;
import java.util.Map;

import static ru.bmd07.explosive_api.Explosive_api.MODID;

// Payload for EXPLOSIVE_MAP in GunpowderCounter
public record SyncMapPayload(Map<ResourceLocation, Integer> data) implements CustomPacketPayload {

    public static final Type<SyncMapPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(MODID, "sync_map"));

    public static final StreamCodec<ByteBuf, SyncMapPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(
                    HashMap::new,
                    ResourceLocation.STREAM_CODEC,
                    ByteBufCodecs.VAR_INT
            ),
            SyncMapPayload::data,
            SyncMapPayload::new
    );

    @Override
    @NotNull
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final SyncMapPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            GunpowderCounter.updateClientMap(payload.data());
        });
    }
}
