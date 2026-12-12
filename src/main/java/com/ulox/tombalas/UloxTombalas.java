package com.ulox.tombalas;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UloxTombalas implements ModInitializer {
	public static final String MOD_ID = "uloxtombalas";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		TombalaPackets.register();

		// Oyuncu ekranindan gelen istekler (durum iste, baslat, durdur)
		ServerPlayNetworking.registerGlobalReceiver(TombalaPackets.ActionPayload.TYPE, (payload, context) -> {
			var player = context.player();
			var server = player.level().getServer();
			if (server != null) {
				server.execute(() -> TombalaGame.handleAction(player, payload.action(), payload.value()));
			}
		});

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
				TombalaCommand.register(dispatcher));

		// Oyun zamanlayicisi
		ServerTickEvents.END_SERVER_TICK.register(TombalaGame::tick);

		// Dunyadan cikinca oyunu sifirla ki eski durum kalmasin
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> TombalaGame.reset());

		LOGGER.info("Ulox Tombala's yuklendi! Ekrani acmak icin oyunda G tusuna bas.");
	}
}
