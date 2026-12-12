package com.ulox.tombalas;

import java.util.List;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class TombalaCommand {
	private TombalaCommand() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("tombala")
				.executes(TombalaCommand::help)
				.then(Commands.literal("start")
						.executes(ctx -> start(ctx, 5))
						.then(Commands.argument("saniye", IntegerArgumentType.integer(1, 60))
								.executes(ctx -> start(ctx, IntegerArgumentType.getInteger(ctx, "saniye")))))
				.then(Commands.literal("stop").executes(TombalaCommand::stop))
				.then(Commands.literal("kart").executes(TombalaCommand::card))
				.then(Commands.literal("sayilar").executes(TombalaCommand::numbers)));
	}

	private static int help(CommandContext<CommandSourceStack> ctx) {
		reply(ctx, TombalaGame.text("Ulox Tombala's komutları:", ChatFormatting.GOLD, true));
		reply(ctx, TombalaGame.text("/tombala start [saniye]  - oyunu başlatır (varsayılan 5 sn)", ChatFormatting.YELLOW, false));
		reply(ctx, TombalaGame.text("/tombala kart  - kartını açar", ChatFormatting.YELLOW, false));
		reply(ctx, TombalaGame.text("/tombala sayilar  - çıkan sayıları gösterir", ChatFormatting.YELLOW, false));
		reply(ctx, TombalaGame.text("/tombala stop  - oyunu durdurur", ChatFormatting.YELLOW, false));
		return 1;
	}

	private static int start(CommandContext<CommandSourceStack> ctx, int seconds) {
		if (TombalaGame.isRunning()) {
			reply(ctx, TombalaGame.text("Oyun zaten sürüyor! Durdurmak için: /tombala stop", ChatFormatting.RED, false));
			return 0;
		}
		TombalaGame.start(ctx.getSource().getServer(), seconds);
		return 1;
	}

	private static int stop(CommandContext<CommandSourceStack> ctx) {
		if (!TombalaGame.isRunning()) {
			reply(ctx, TombalaGame.text("Şu an çalışan bir oyun yok.", ChatFormatting.RED, false));
			return 0;
		}
		TombalaGame.stop(ctx.getSource().getServer());
		return 1;
	}

	private static int card(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer player = ctx.getSource().getPlayerOrException();
		if (!TombalaGame.isRunning() && !TombalaGame.hasCard(player.getUUID())) {
			reply(ctx, TombalaGame.text("Şu an oyun yok. Başlatmak için: /tombala start", ChatFormatting.RED, false));
			return 0;
		}
		TombalaGame.openCard(player);
		return 1;
	}

	private static int numbers(CommandContext<CommandSourceStack> ctx) {
		List<Integer> drawn = TombalaGame.drawnNumbers();
		if (drawn.isEmpty()) {
			reply(ctx, TombalaGame.text("Henüz sayı çekilmedi.", ChatFormatting.GRAY, false));
			return 0;
		}
		StringBuilder sb = new StringBuilder();
		for (int n : drawn) {
			if (sb.length() > 0) {
				sb.append(", ");
			}
			sb.append(n);
		}
		reply(ctx, TombalaGame.text("Çıkan sayılar (" + drawn.size() + "/90): " + sb, ChatFormatting.YELLOW, false));
		return 1;
	}

	private static void reply(CommandContext<CommandSourceStack> ctx, Component message) {
		ctx.getSource().sendSuccess(() -> message, false);
	}
}
