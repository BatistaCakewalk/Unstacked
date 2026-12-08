package dev.batista.unstacked.network;

import dev.batista.unstacked.Unstacked;
import net.minecraft.network.RegistryFriendlyByteBuf;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ConfigSyncPayload(String json) implements CustomPacketPayload {
	public static final Type<ConfigSyncPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Unstacked.MOD_ID, "config"));
	public static final StreamCodec<ByteBuf, ConfigSyncPayload> CODEC = ByteBufCodecs.STRING_UTF8
		.map(ConfigSyncPayload::new, ConfigSyncPayload::json);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
