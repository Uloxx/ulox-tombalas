package com.ulox.tombalas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Ulox Tombala's oyun mantigi (tek oyun, sunucu basina). */
public final class TombalaGame {
	private static final Random RANDOM = new Random();

	private static boolean running = false;
	private static int intervalTicks = 100;
	private static int ticksLeft = 0;
	private static int cinko = 0; // 0 = henuz yok, 1 = 1. cinko verildi, 2 = 2. cinko verildi

	private static final List<Integer> pool = new ArrayList<>();
	private static final List<Integer> drawnOrder = new ArrayList<>();
	private static final Set<Integer> drawn = new HashSet<>();
	private static final Map<UUID, int[][]> cards = new HashMap<>();
	private static final Map<UUID, SimpleContainer> views = new HashMap<>();

	private TombalaGame() {
	}

	// ------------------------------------------------------------------ durum

	public static boolean isRunning() {
		return running;
	}

	public static boolean hasCard(UUID id) {
		return cards.containsKey(id);
	}

	public static int drawnCount() {
		return drawnOrder.size();
	}

	public static List<Integer> drawnNumbers() {
		return Collections.unmodifiableList(drawnOrder);
	}

	public static void reset() {
		running = false;
		ticksLeft = 0;
		cinko = 0;
		pool.clear();
		drawnOrder.clear();
		drawn.clear();
		cards.clear();
		views.clear();
	}

	// ------------------------------------------------------------- baslat/durdur

	public static void start(MinecraftServer server, int seconds) {
		reset();

		for (int i = 1; i <= 90; i++) {
			pool.add(i);
		}
		Collections.shuffle(pool, RANDOM);

		intervalTicks = Math.max(1, seconds) * 20;
		ticksLeft = 60; // ilk sayidan once 3 saniye bekle
		running = true;

		broadcast(server, text("=== ULOX TOMBALA'S BAŞLADI! ===", ChatFormatting.GOLD, true));
		broadcast(server, text("Her " + seconds + " saniyede bir sayı çekilecek. Kartını görmek için: /tombala kart", ChatFormatting.YELLOW, false));
		broadcast(server, text("Ödül: 1. çinko, 2. çinko ve TOMBALA!", ChatFormatting.GRAY, false));

		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			openCard(player);
			play(player, "UI_TOAST_CHALLENGE_COMPLETE", SoundEvents.LEVER_CLICK, 0.7f, 1.0f);
		}
	}

	public static void stop(MinecraftServer server) {
		reset();
		broadcast(server, text("Tombala durduruldu.", ChatFormatting.RED, false));
	}

	// ------------------------------------------------------------------- tick

	public static void tick(MinecraftServer server) {
		if (!running) {
			return;
		}
		ticksLeft--;
		if (ticksLeft > 0) {
			return;
		}
		ticksLeft = intervalTicks;
		drawNext(server);
	}

	private static void drawNext(MinecraftServer server) {
		if (pool.isEmpty()) {
			running = false;
			broadcast(server, text("Sayılar bitti, tombala çıkmadı! Oyun sona erdi.", ChatFormatting.RED, true));
			return;
		}

		int n = pool.remove(pool.size() - 1);
		drawn.add(n);
		drawnOrder.add(n);

		broadcast(server, Component.literal("Çıkan sayı: ").withStyle(ChatFormatting.YELLOW)
				.append(Component.literal(String.valueOf(n)).withStyle(ChatFormatting.GOLD).withStyle(ChatFormatting.BOLD))
				.append(Component.literal("  (" + drawnOrder.size() + "/90)").withStyle(ChatFormatting.DARK_GRAY)));

		Component bar = Component.literal("Çıkan sayı: " + n).withStyle(ChatFormatting.GOLD).withStyle(ChatFormatting.BOLD);
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			player.sendSystemMessage(bar, true);
			play(player, "EXPERIENCE_ORB_PICKUP", SoundEvents.LEVER_CLICK, 0.8f, 1.0f);
		}

		// Acik olan kartlari guncelle
		for (Map.Entry<UUID, SimpleContainer> entry : views.entrySet()) {
			int[][] card = cards.get(entry.getKey());
			if (card != null) {
				render(entry.getValue(), card);
			}
		}

		checkWinners(server);
	}

	// ------------------------------------------------------------- kazananlar

	private static void checkWinners(MinecraftServer server) {
		List<ServerPlayer> players = server.getPlayerList().getPlayers();

		if (cinko < 1) {
			List<ServerPlayer> winners = withRows(players, 1);
			if (!winners.isEmpty()) {
				cinko = 1;
				announce(server, "1. ÇİNKO!", ChatFormatting.GREEN, winners);
				for (ServerPlayer w : winners) {
					give(w, new ItemStack(Items.GOLD_INGOT, 8));
				}
				celebrate(server, "PLAYER_LEVELUP", 1.2f);
			}
		}

		if (cinko < 2) {
			List<ServerPlayer> winners = withRows(players, 2);
			if (!winners.isEmpty()) {
				cinko = 2;
				announce(server, "2. ÇİNKO!", ChatFormatting.AQUA, winners);
				for (ServerPlayer w : winners) {
					give(w, new ItemStack(Items.DIAMOND, 4));
				}
				celebrate(server, "PLAYER_LEVELUP", 1.5f);
			}
		}

		List<ServerPlayer> tombala = withRows(players, 3);
		if (!tombala.isEmpty()) {
			running = false;
			announce(server, "TOMBALA!", ChatFormatting.LIGHT_PURPLE, tombala);
			for (ServerPlayer w : tombala) {
				give(w, new ItemStack(Items.DIAMOND, 16));
				give(w, new ItemStack(Items.NETHER_STAR, 1));
			}
			celebrate(server, "UI_TOAST_CHALLENGE_COMPLETE", 1.0f);
			broadcast(server, text("Oyun bitti! Yeni oyun için: /tombala start", ChatFormatting.GRAY, false));
		}
	}

	private static List<ServerPlayer> withRows(List<ServerPlayer> players, int minRows) {
		List<ServerPlayer> result = new ArrayList<>();
		for (ServerPlayer player : players) {
			int[][] card = cards.get(player.getUUID());
			if (card != null && completedRows(card) >= minRows) {
				result.add(player);
			}
		}
		return result;
	}

	private static int completedRows(int[][] card) {
		int rows = 0;
		for (int r = 0; r < 3; r++) {
			boolean complete = true;
			for (int c = 0; c < 9; c++) {
				int n = card[r][c];
				if (n != 0 && !drawn.contains(n)) {
					complete = false;
					break;
				}
			}
			if (complete) {
				rows++;
			}
		}
		return rows;
	}

	private static void announce(MinecraftServer server, String title, ChatFormatting color, List<ServerPlayer> winners) {
		StringBuilder names = new StringBuilder();
		for (ServerPlayer w : winners) {
			if (names.length() > 0) {
				names.append(", ");
			}
			names.append(w.getName().getString());
		}
		broadcast(server, Component.literal("*** " + title + " ").withStyle(color).withStyle(ChatFormatting.BOLD)
				.append(Component.literal(names.toString()).withStyle(ChatFormatting.WHITE)));
	}

	private static void celebrate(MinecraftServer server, String soundField, float pitch) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			play(player, soundField, SoundEvents.LEVER_CLICK, 1.0f, pitch);
		}
	}

	private static void give(ServerPlayer player, ItemStack stack) {
		// Envanter doluysa yere birakir
		player.getInventory().placeItemBackInInventory(stack);
	}

	// ------------------------------------------------------------------- kart

	public static void openCard(ServerPlayer player) {
		UUID id = player.getUUID();
		int[][] card = cards.computeIfAbsent(id, key -> makeCard());

		SimpleContainer view = new SimpleContainer(27);
		render(view, card);
		views.put(id, view);

		player.openMenu(new SimpleMenuProvider(
				(containerId, inventory, p) -> new TombalaMenu(containerId, inventory, view),
				Component.literal("Ulox Tombala's - Kartın").withStyle(ChatFormatting.GOLD).withStyle(ChatFormatting.BOLD)));
	}

	/**
	 * Gercek tombala karti: 3 satir x 9 sutun, her satirda 5 sayi (toplam 15),
	 * her sutunda en az 1 sayi, sutunlar 1-9, 10-19, ... 80-90 araliklarindan.
	 */
	private static int[][] makeCard() {
		boolean[][] used;
		while (true) {
			used = new boolean[3][9];
			for (int r = 0; r < 3; r++) {
				List<Integer> cols = new ArrayList<>();
				for (int c = 0; c < 9; c++) {
					cols.add(c);
				}
				Collections.shuffle(cols, RANDOM);
				for (int i = 0; i < 5; i++) {
					used[r][cols.get(i)] = true;
				}
			}
			boolean ok = true;
			for (int c = 0; c < 9 && ok; c++) {
				boolean any = false;
				for (int r = 0; r < 3; r++) {
					any |= used[r][c];
				}
				ok = any;
			}
			if (ok) {
				break;
			}
		}

		int[][] card = new int[3][9];
		for (int c = 0; c < 9; c++) {
			int lo = c == 0 ? 1 : c * 10;
			int hi = c == 8 ? 90 : c * 10 + 9;
			List<Integer> nums = new ArrayList<>();
			for (int n = lo; n <= hi; n++) {
				nums.add(n);
			}
			Collections.shuffle(nums, RANDOM);

			int count = 0;
			for (int r = 0; r < 3; r++) {
				if (used[r][c]) {
					count++;
				}
			}
			List<Integer> picked = new ArrayList<>(nums.subList(0, count));
			Collections.sort(picked);

			int idx = 0;
			for (int r = 0; r < 3; r++) {
				if (used[r][c]) {
					card[r][c] = picked.get(idx++);
				}
			}
		}
		return card;
	}

	private static void render(SimpleContainer view, int[][] card) {
		for (int r = 0; r < 3; r++) {
			for (int c = 0; c < 9; c++) {
				int n = card[r][c];
				ItemStack stack;
				if (n == 0) {
					stack = ItemStack.EMPTY;
				} else if (drawn.contains(n)) {
					stack = named(new ItemStack(Items.EMERALD), String.valueOf(n), ChatFormatting.GREEN);
				} else {
					stack = named(new ItemStack(Items.PAPER), String.valueOf(n), ChatFormatting.WHITE);
				}
				view.setItem(r * 9 + c, stack);
			}
		}
	}

	private static ItemStack named(ItemStack stack, String name, ChatFormatting color) {
		stack.set(DataComponents.CUSTOM_NAME, Component.literal(name)
				.withStyle(color)
				.withStyle(ChatFormatting.BOLD)
				.withStyle(style -> style.withItalic(false)));
		return stack;
	}

	// ------------------------------------------------------------ yardimcilar

	public static Component text(String message, ChatFormatting color, boolean bold) {
		MutableComponent c = Component.literal(message).withStyle(color);
		if (bold) {
			c.withStyle(ChatFormatting.BOLD);
		}
		return c;
	}

	private static void broadcast(MinecraftServer server, Component message) {
		server.getPlayerList().broadcastSystemMessage(message, false);
	}

	/**
	 * Sesi isimden bulur (SoundEvent de olsa Holder de olsa calisir). Bulunamazsa yedek sesi calar,
	 * boylece bir ses adi degisse bile mod calismaya devam eder.
	 */
	private static void play(ServerPlayer player, String field, SoundEvent fallback, float volume, float pitch) {
		player.level().playSound(null, player.blockPosition(), findSound(field, fallback), SoundSource.PLAYERS, volume, pitch);
	}

	private static SoundEvent findSound(String field, SoundEvent fallback) {
		try {
			Object value = SoundEvents.class.getField(field).get(null);
			if (value instanceof SoundEvent event) {
				return event;
			}
			if (value instanceof Holder<?> holder && holder.value() instanceof SoundEvent event) {
				return event;
			}
		} catch (ReflectiveOperationException | RuntimeException ignored) {
			// yedek sese dus
		}
		return fallback;
	}
}
