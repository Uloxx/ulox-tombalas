package com.ulox.tombalas;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UloxTombalas implements ModInitializer {
	public static final String MOD_ID = "uloxtombalas";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
				TombalaCommand.register(dispatcher));

		// Oyun zamanlayicisi
		ServerTickEvents.END_SERVER_TICK.register(TombalaGame::tick);

		// Dunyadan cikinca (tek kisilik) oyunu sifirla ki eski durum kalmasin
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> TombalaGame.reset());

		LOGGER.info("Ulox Tombala's yuklendi! Oyunu baslatmak icin: /tombala start");
	}
}
