package com.ulox.tombalas.client;

import net.minecraft.client.Minecraft;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import com.ulox.tombalas.TombalaPackets;
import com.ulox.tombalas.TombalaPackets.ActionPayload;
import com.ulox.tombalas.TombalaPackets.StatePayload;
import com.ulox.tombalas.TombalaPackets.WinPayload;

/** Sunucudan gelen son oyun durumu (sadece ekran tarafindan okunur). */
public final class ClientState {
	public static boolean running;
	public static boolean admin;
	public static boolean tombalaDone;
	public static int cinko;
	public static int colorIndex;
	public static int seconds = 5; // admin'in sectigi sure
	public static int[] drawn = new int[0];
	public static int[] card = new int[0];
	public static boolean[] flags = new boolean[91];

	public static long drawAnimStart;
	public static long winStart;
	public static int winKind;
	public static String winNames = "";

	private ClientState() {
	}

	public static boolean hasCard() {
		return card.length == 27;
	}

	public static boolean isDrawn(int n) {
		return n >= 1 && n <= 90 && flags[n];
	}

	public static int last() {
		return drawn.length == 0 ? 0 : drawn[drawn.length - 1];
	}

	public static void reset() {
		running = false;
		admin = false;
		tombalaDone = false;
		cinko = 0;
		drawn = new int[0];
		card = new int[0];
		flags = new boolean[91];
		drawAnimStart = 0;
		winStart = 0;
	}

	public static void apply(StatePayload p, Minecraft client) {
		running = p.running();
		admin = p.admin();
		cinko = p.cinko();
		colorIndex = p.colorIndex();
		drawn = p.drawn();
		card = p.card();
		flags = new boolean[91];
		for (int n : drawn) {
			if (n >= 1 && n <= 90) {
				flags[n] = true;
			}
		}

		switch (p.event()) {
			case TombalaPackets.EVENT_DRAW -> drawAnimStart = System.currentTimeMillis();
			case TombalaPackets.EVENT_STARTED -> {
				tombalaDone = false;
				winStart = 0;
				drawAnimStart = 0;
				showScreen(client);
			}
			case TombalaPackets.EVENT_STOPPED -> {
				tombalaDone = false;
				winStart = 0;
			}
			case TombalaPackets.EVENT_OPEN -> showScreen(client);
			default -> {
			}
		}
	}

	public static void applyWin(WinPayload p, Minecraft client) {
		winKind = p.kind();
		winNames = p.names();
		winStart = System.currentTimeMillis();
		if (p.kind() == 3) {
			tombalaDone = true;
		}
		showScreen(client);
	}

	/** Baska bir ekran aciksa (sohbet, envanter...) dokunmaz. */
	private static void showScreen(Minecraft client) {
		if (client.player != null && client.gui.screen() == null) {
			client.gui.setScreen(new TombalaScreen());
		}
	}

	/** G tusuna basinca: ekrani ac ve sunucudan guncel durumu iste. */
	public static void openScreen(Minecraft client) {
		if (client.gui.screen() == null) {
			client.gui.setScreen(new TombalaScreen());
		}
		sendAction(TombalaPackets.ACTION_REQUEST, 0);
	}

	public static void sendAction(int action, int value) {
		if (ClientPlayNetworking.canSend(ActionPayload.TYPE)) {
			ClientPlayNetworking.send(new ActionPayload(action, value));
		}
	}
}
