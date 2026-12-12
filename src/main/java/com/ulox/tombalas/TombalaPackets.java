package com.ulox.tombalas;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

/** Sunucu <-> oyuncu ekrani arasindaki paketler. */
public final class TombalaPackets {
	// ActionPayload.action degerleri
	public static final int ACTION_REQUEST = 0;
	public static final int ACTION_START = 1;
	public static final int ACTION_STOP = 2;

	// StatePayload.event degerleri
	public static final int EVENT_UPDATE = 0;
	public static final int EVENT_STARTED = 1;
	public static final int EVENT_DRAW = 2;
	public static final int EVENT_STOPPED = 3;
	public static final int EVENT_OPEN = 4;

	private TombalaPackets() {
	}

	public static void register() {
		PayloadTypeRegistry.clientboundPlay().register(StatePayload.TYPE, StatePayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(WinPayload.TYPE, WinPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(ActionPayload.TYPE, ActionPayload.CODEC);
	}

	private static void writeInts(RegistryFriendlyByteBuf buf, int[] values) {
		buf.writeVarInt(values.length);
		for (int v : values) {
			buf.writeVarInt(v);
		}
	}

	private static int[] readInts(RegistryFriendlyByteBuf buf) {
		int[] values = new int[buf.readVarInt()];
		for (int i = 0; i < values.length; i++) {
			values[i] = buf.readVarInt();
		}
		return values;
	}

	/** Sunucu -> oyuncu: oyunun son hali (oyuncunun kendi karti dahil). */
	public record StatePayload(boolean running, boolean admin, int cinko, int colorIndex, int event,
			int[] drawn, int[] card) implements CustomPacketPayload {
		public static final CustomPacketPayload.Type<StatePayload> TYPE =
				new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(UloxTombalas.MOD_ID, "state"));
		public static final StreamCodec<RegistryFriendlyByteBuf, StatePayload> CODEC =
				CustomPacketPayload.codec(StatePayload::write, StatePayload::new);

		public StatePayload(RegistryFriendlyByteBuf buf) {
			this(buf.readBoolean(), buf.readBoolean(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
					readInts(buf), readInts(buf));
		}

		public void write(RegistryFriendlyByteBuf buf) {
			buf.writeBoolean(this.running);
			buf.writeBoolean(this.admin);
			buf.writeVarInt(this.cinko);
			buf.writeVarInt(this.colorIndex);
			buf.writeVarInt(this.event);
			writeInts(buf, this.drawn);
			writeInts(buf, this.card);
		}

		@Override
		public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Sunucu -> oyuncu: kazanan animasyonu (kind: 1 = 1. cinko, 2 = 2. cinko, 3 = tombala). */
	public record WinPayload(int kind, String names) implements CustomPacketPayload {
		public static final CustomPacketPayload.Type<WinPayload> TYPE =
				new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(UloxTombalas.MOD_ID, "win"));
		public static final StreamCodec<RegistryFriendlyByteBuf, WinPayload> CODEC =
				CustomPacketPayload.codec(WinPayload::write, WinPayload::new);

		public WinPayload(RegistryFriendlyByteBuf buf) {
			this(buf.readVarInt(), buf.readUtf());
		}

		public void write(RegistryFriendlyByteBuf buf) {
			buf.writeVarInt(this.kind);
			buf.writeUtf(this.names);
		}

		@Override
		public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Oyuncu -> sunucu: durum iste / oyunu baslat / oyunu durdur. */
	public record ActionPayload(int action, int value) implements CustomPacketPayload {
		public static final CustomPacketPayload.Type<ActionPayload> TYPE =
				new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(UloxTombalas.MOD_ID, "action"));
		public static final StreamCodec<RegistryFriendlyByteBuf, ActionPayload> CODEC =
				CustomPacketPayload.codec(ActionPayload::write, ActionPayload::new);

		public ActionPayload(RegistryFriendlyByteBuf buf) {
			this(buf.readVarInt(), buf.readVarInt());
		}

		public void write(RegistryFriendlyByteBuf buf) {
			buf.writeVarInt(this.action);
			buf.writeVarInt(this.value);
		}

		@Override
		public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}
}
