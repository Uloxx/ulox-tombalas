package com.ulox.tombalas.client;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import com.ulox.tombalas.TombalaPackets;
import com.ulox.tombalas.UloxTombalas;

public class UloxTombalasClient implements ClientModInitializer {
	private static KeyMapping openKey;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(UloxTombalas.MOD_ID, "main"));
		openKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.uloxtombalas.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, category));

		ClientPlayNetworking.registerGlobalReceiver(TombalaPackets.StatePayload.TYPE,
				(payload, context) -> ClientState.apply(payload, context.client()));
		ClientPlayNetworking.registerGlobalReceiver(TombalaPackets.WinPayload.TYPE,
				(payload, context) -> ClientState.applyWin(payload, context.client()));

		// G tusu: ekrani ac (kapatma ekranin icinden yapilir)
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openKey.consumeClick()) {
				if (client.player != null) {
					ClientState.openScreen(client);
				}
			}
		});

		ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> ClientState.reset());
	}
}
