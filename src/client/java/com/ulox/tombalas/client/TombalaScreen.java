package com.ulox.tombalas.client;

import org.lwjgl.glfw.GLFW;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import com.ulox.tombalas.TombalaPackets;

/** Tombala ekrani: renkli kagit kart, cikan sayi topu, sayi tahtasi, admin paneli ve kazanan animasyonu. */
public class TombalaScreen extends Screen {
	// Kagit renkleri (sari, pembe, turuncu, mavi, yesil, turkuaz, kirmizi, mor, kahve, lime, acik pembe, amber)
	private static final int[] CARD_COLORS = {
			0xFFEB3B, 0xE91E63, 0xFF9800, 0x29B6F6, 0x8BC34A, 0x26C6DA,
			0xEF5350, 0xAB47BC, 0xA1887F, 0xCDDC39, 0xF06292, 0xFBC02D
	};
	// Top renkleri (1-9, 10-19, ... 80-90)
	private static final int[] BALL_COLORS = {
			0xE53935, 0xFB8C00, 0xFDD835, 0x43A047, 0x00ACC1, 0x1E88E5, 0x5E35B1, 0xD81B60, 0x6D4C41
	};
	private static final long WIN_MS = 7000;

	private Button minusBtn;
	private Button plusBtn;
	private Button startBtn;
	private Button stopBtn;
	private int secLabelX;
	private int secLabelY;

	public TombalaScreen() {
		super(Component.literal("Ulox Tombala's"));
	}

	// ------------------------------------------------------------------ yapi

	@Override
	protected void init() {
		int bh = 20;
		int y = this.height - bh - 4;
		int total = 20 + 44 + 20 + 8 + 72 + 4 + 72;
		int x = this.width - total - 6;

		this.minusBtn = this.addRenderableWidget(Button.builder(Component.literal("-"),
				b -> ClientState.seconds = Math.max(1, ClientState.seconds - 1))
				.pos(x, y).size(20, bh).build());
		this.secLabelX = x + 20 + 22;
		this.secLabelY = y + bh / 2;
		this.plusBtn = this.addRenderableWidget(Button.builder(Component.literal("+"),
				b -> ClientState.seconds = Math.min(30, ClientState.seconds + 1))
				.pos(x + 20 + 44, y).size(20, bh).build());
		this.startBtn = this.addRenderableWidget(Button.builder(Component.literal("BAŞLAT"),
				b -> ClientState.sendAction(TombalaPackets.ACTION_START, ClientState.seconds))
				.pos(x + 20 + 44 + 20 + 8, y).size(72, bh).build());
		this.stopBtn = this.addRenderableWidget(Button.builder(Component.literal("DURDUR"),
				b -> ClientState.sendAction(TombalaPackets.ACTION_STOP, 0))
				.pos(x + 20 + 44 + 20 + 8 + 72 + 4, y).size(72, bh).build());
	}

	// Tek kisilik dunyada ekran acikken oyun durmasin (sayilar cekilmeye devam etsin)
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == GLFW.GLFW_KEY_G) {
			this.onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	// ---------------------------------------------------------------- cizim

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		long now = System.currentTimeMillis();
		int w = this.width;
		int h = this.height;

		g.fillGradient(0, 0, w, h, 0xFF1A1033, 0xFF080818);
		drawStars(g, now, w, h);

		float ts = Math.max(1.5f, Math.min(3f, h / 120f));
		int titleH = (int) (ts * this.font.lineHeight) + 8;
		drawTitle(g, now, w, titleH, ts);

		int m = Math.max(5, w / 60);
		int bottomH = 28;
		int top = titleH + m / 2;
		int areaH = h - bottomH - top - m / 2;

		int leftW = (int) (w * 0.60f) - m;
		drawCardArea(g, now, m, top, leftW, areaH);

		int rx = m + leftW + m;
		drawRightArea(g, now, rx, top, w - m - rx, areaH);

		drawBottom(g, w, h, m);

		// Admin paneli sadece admin'e gorunur
		boolean admin = ClientState.admin;
		this.minusBtn.visible = admin;
		this.plusBtn.visible = admin;
		this.startBtn.visible = admin;
		this.stopBtn.visible = admin;
		this.startBtn.active = !ClientState.running;
		this.stopBtn.active = ClientState.running;
		if (admin) {
			Gfx.centered(g, this.font, ClientState.seconds + " sn", this.secLabelX, this.secLabelY, 1f, 0xFFFFE082);
		}

		super.extractRenderState(g, mouseX, mouseY, delta);

		drawWin(g, now, w, h);
	}

	private void drawStars(GuiGraphicsExtractor g, long now, int w, int h) {
		for (int i = 0; i < 60; i++) {
			int sx = (int) ((i * 7919L) % Math.max(1, w));
			int sy = (int) ((i * 104729L) % Math.max(1, h));
			double tw = 0.5 + 0.5 * Math.sin(now / 450.0 + i);
			int alpha = 30 + (int) (90 * tw);
			int size = (i % 5 == 0) ? 2 : 1;
			g.fill(sx, sy, sx + size, sy + size, Gfx.withAlpha(0xFFFFFF, alpha));
		}
	}

	private void drawTitle(GuiGraphicsExtractor g, long now, int w, int titleH, float ts) {
		String title = "ULOX TOMBALA'S";
		float total = 0;
		for (int i = 0; i < title.length(); i++) {
			total += this.font.width(String.valueOf(title.charAt(i))) * ts;
		}
		float cx = (w - total) / 2f;
		for (int i = 0; i < title.length(); i++) {
			String ch = String.valueOf(title.charAt(i));
			float cw = this.font.width(ch) * ts;
			float hue = ((now / 25) % 360 + i * 22) / 360f;
			Gfx.centered(g, this.font, ch, cx + cw / 2f, titleH / 2f + 1f, ts, Gfx.hsv(hue, 0.65f, 1f));
			cx += cw;
		}
		g.fill(Math.max(5, w / 60), titleH - 1, w - Math.max(5, w / 60), titleH, 0x66FFD54F);
	}

	// ------------------------------------------------------------------ kart

	private void drawCardArea(GuiGraphicsExtractor g, long now, int x, int y, int w, int h) {
		int pillH = Math.max(14, h / 12);
		int pillGap = Math.max(6, h / 30);
		int availH = h - pillH - pillGap;
		int pad = Math.max(4, w / 36);
		int gap = Math.max(2, w / 150);
		int cellW = (w - 2 * pad - 8 * gap) / 9;
		// Gercek tombala kagidi gibi biraz dikdortgen hucreler
		int cellH = Math.min((int) (cellW * 1.25f), (availH - 2 * pad - 2 * gap) / 3);
		if (cellW < 6 || cellH < 6) {
			return;
		}
		int cardW = 2 * pad + 9 * cellW + 8 * gap;
		int cardH = 2 * pad + 3 * cellH + 2 * gap;
		int cardX = x + (w - cardW) / 2;
		// kagit + cinko etiketleri tek grup olarak dikeyde ortalanir
		int groupH = cardH + pillGap + pillH;
		int cardY = y + Math.max(0, (h - groupH) / 2);
		if (ClientState.hasCard()) {
			drawCard(g, now, cardX, cardY, cardW, cardH, pad, gap, cellW, cellH);
		} else {
			drawNoCard(g, now, cardX, cardY, cardW, cardH);
		}
		drawPills(g, cardX, cardY + cardH + pillGap, cardW, pillH);
	}

	private void drawCard(GuiGraphicsExtractor g, long now, int cardX, int cardY, int cardW, int cardH,
			int pad, int gap, int cellW, int cellH) {
		int rgb = CARD_COLORS[Math.floorMod(ClientState.colorIndex, CARD_COLORS.length)];
		int base = 0xFF000000 | rgb;

		g.fill(cardX + 3, cardY + 3, cardX + cardW + 3, cardY + cardH + 3, 0x66000000);
		Gfx.rrect(g, cardX, cardY, cardW, cardH, Gfx.shade(rgb, 0.7f));
		Gfx.rrect(g, cardX + 2, cardY + 2, cardW - 4, cardH - 4, base);

		// kagidin kenarindaki noktali cizgi
		for (int px = cardX + 6; px < cardX + cardW - 6; px += 5) {
			g.fill(px, cardY + 3, px + 2, cardY + 4, 0xCCFFFFFF);
			g.fill(px, cardY + cardH - 4, px + 2, cardY + cardH - 3, 0xCCFFFFFF);
		}

		float numScale = Math.max(1f, cellH / 15f);
		long animT = now - ClientState.drawAnimStart;
		int lastNum = ClientState.last();

		for (int r = 0; r < 3; r++) {
			int cy = cardY + pad + r * (cellH + gap);
			boolean rowComplete = true;
			for (int c = 0; c < 9; c++) {
				int cx = cardX + pad + c * (cellW + gap);
				int n = ClientState.card[r * 9 + c];
				if (n == 0) {
					g.fill(cx, cy, cx + cellW, cy + cellH, Gfx.shade(rgb, 0.86f));
					continue;
				}
				g.fill(cx, cy, cx + cellW, cy + cellH, 0xFFFFFFFF);
				float ccx = cx + cellW / 2f;
				float ccy = cy + cellH / 2f;
				if (ClientState.isDrawn(n)) {
					int rad = Math.min(cellW, cellH) / 2 - 1;
					if (n == lastNum && ClientState.drawAnimStart > 0 && animT < 700) {
						rad += (int) (rad * 0.35 * Math.sin(Math.PI * animT / 700.0));
					}
					Gfx.circle(g, (int) ccx, (int) ccy, rad, 0xFFB71C1C);
					Gfx.circle(g, (int) ccx, (int) ccy, Math.max(1, rad - 2), 0xFFE53935);
					Gfx.centered(g, this.font, String.valueOf(n), ccx, ccy + 0.5f, numScale, 0xFFFFFFFF);
				} else {
					rowComplete = false;
					Gfx.centered(g, this.font, String.valueOf(n), ccx, ccy + 0.5f, numScale, 0xFF212121);
				}
			}
			if (rowComplete) {
				int glow = Gfx.withAlpha(0xFFD54F, 170 + (int) (85 * Math.sin(now / 160.0)));
				Gfx.border(g, cardX + pad - 2, cy - 2, 9 * cellW + 8 * gap + 4, cellH + 4, 2, glow);
			}
		}
	}

	private void drawNoCard(GuiGraphicsExtractor g, long now, int x, int y, int w, int h) {
		g.fill(x + 3, y + 3, x + w + 3, y + h + 3, 0x66000000);
		Gfx.rrect(g, x, y, w, h, 0xFF1B1540);
		for (int px = x + 4; px < x + w - 4; px += 6) {
			g.fill(px, y + 3, px + 3, y + 4, 0xFFFFD54F);
			g.fill(px, y + h - 4, px + 3, y + h - 3, 0xFFFFD54F);
		}
		float s = Math.max(1f, Math.min(2f, w / 220f));
		String line1;
		String line2;
		if (ClientState.running) {
			line1 = "Kartın hazırlanıyor...";
			line2 = "Bir saniye bekle";
		} else if (ClientState.drawn.length > 0) {
			line1 = "Oyun bitti";
			line2 = "Yeni oyunu admin başlatacak";
		} else {
			line1 = "Oyun başlamadı";
			line2 = ClientState.admin ? "Süreyi seç, BAŞLAT'a bas" : "Admin başlatınca kartın burada çıkacak";
		}
		Gfx.centered(g, this.font, line1, x + w / 2f, y + h / 2f - 6 * s, s * 1.3f, 0xFFFFD54F);
		float s2 = Math.min(s, (w - 12f) / Math.max(1, this.font.width(line2)));
		Gfx.centered(g, this.font, line2, x + w / 2f, y + h / 2f + 8 * s, s2, 0xFFB8B0E0);
	}

	private void drawPills(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		String[] labels = {"1. ÇİNKO", "2. ÇİNKO", "TOMBALA"};
		boolean[] on = {ClientState.cinko >= 1, ClientState.cinko >= 2, ClientState.tombalaDone};
		int gap = 4;
		int pw = (w - 2 * gap) / 3;
		float s = Math.max(0.8f, Math.min(1.4f, h / 12f));
		for (int i = 0; i < 3; i++) {
			int px = x + i * (pw + gap);
			Gfx.rrect(g, px, y, pw, h, on[i] ? 0xFFFFC107 : 0xFF2A2250);
			Gfx.centered(g, this.font, labels[i], px + pw / 2f, y + h / 2f + 0.5f, s, on[i] ? 0xFF3E2723 : 0xFF8A83B5);
		}
	}

	// ----------------------------------------------------- top ve sayi tahtasi

	private static int ballIndex(int n) {
		return n >= 90 ? 8 : Math.max(0, n / 10);
	}

	private void drawBall(GuiGraphicsExtractor g, int cx, int cy, int r, int n) {
		if (r < 3) {
			return;
		}
		int base = n == 0 ? 0x607D8B : BALL_COLORS[ballIndex(n)];
		Gfx.circle(g, cx + 1, cy + 2, r, 0x55000000);
		Gfx.circle(g, cx, cy, r, Gfx.shade(base, 0.7f));
		Gfx.circle(g, cx, cy, r - Math.max(1, r / 10), 0xFF000000 | base);
		Gfx.circle(g, cx, cy, (int) (r * 0.62f), 0xFFFFFFFF);
		Gfx.circle(g, cx - (int) (r * 0.66f), cy - (int) (r * 0.66f), Math.max(1, r / 8), 0x88FFFFFF);
		String s = n == 0 ? "?" : String.valueOf(n);
		Gfx.centered(g, this.font, s, cx, cy + 0.5f, Math.max(0.6f, r / 11f), 0xFF212121);
	}

	private void drawRightArea(GuiGraphicsExtractor g, long now, int x, int y, int w, int h) {
		int ballR = Math.max(8, (int) Math.min(w * 0.22f, h * 0.17f));
		int bcx = x + ballR + 4;
		int bcy = y + ballR + 4;

		// Yeni sayi cikinca top "pat" diye buyuyup oturur
		float f = 1f;
		long t = now - ClientState.drawAnimStart;
		if (ClientState.drawAnimStart > 0 && t >= 0 && t < 700) {
			double u = t / 700.0;
			f = (float) ((0.25 + 0.75 * Math.min(1.0, u * 3.0)) * (1.0 + 0.25 * Math.sin(u * Math.PI * 3) * (1 - u)));
		}
		drawBall(g, bcx, bcy, (int) (ballR * f), ClientState.last());

		// Yanindaki yazi ve onceki toplar
		int rx0 = bcx + ballR + 10;
		int rw0 = x + w - rx0;
		Gfx.scaled(g, this.font, "SON ÇIKAN SAYI", rx0, y + 4, 1f, 0xFFFFD54F);
		Gfx.scaled(g, this.font, "Çıkan: " + ClientState.drawn.length + "/90", rx0, y + 16, 1f, 0xFFB8B0E0);
		int hr = Math.max(5, (int) (ballR * 0.38f));
		int count = Math.max(0, Math.min(5, rw0 / (2 * hr + 3)));
		int hy = y + 26 + hr;
		for (int i = 0; i < count; i++) {
			int idx = ClientState.drawn.length - 2 - i;
			if (idx < 0) {
				break;
			}
			drawBall(g, rx0 + hr + i * (2 * hr + 3), hy, hr, ClientState.drawn[idx]);
		}

		// Sayi tahtasi: 1-90 (her satir 10 sayi)
		int boardTop = bcy + ballR + 10;
		int availBH = y + h - boardTop;
		int cell = Math.min(w / 10, availBH / 9);
		if (cell < 7) {
			return;
		}
		int bx = x + (w - cell * 10) / 2;
		int by = boardTop;
		Gfx.rrect(g, bx - 3, by - 3, cell * 10 + 6, cell * 9 + 6, 0xFF120B2B);
		Gfx.border(g, bx - 3, by - 3, cell * 10 + 6, cell * 9 + 6, 1, 0xFFFFD54F);
		float ns = Math.max(0.55f, Math.min(1.2f, cell / 15f));
		int last = ClientState.last();
		for (int n = 1; n <= 90; n++) {
			int col = (n - 1) % 10;
			int row = (n - 1) / 10;
			int cx = bx + col * cell;
			int cy = by + row * cell;
			boolean drawn = ClientState.isDrawn(n);
			int bg = drawn ? (0xFF000000 | BALL_COLORS[ballIndex(n)]) : 0xFF241B45;
			g.fill(cx + 1, cy + 1, cx + cell - 1, cy + cell - 1, bg);
			Gfx.centered(g, this.font, String.valueOf(n), cx + cell / 2f, cy + cell / 2f + 0.5f, ns,
					drawn ? 0xFFFFFFFF : 0xFF6F68A0);
			if (n == last) {
				int pulse = Gfx.withAlpha(0xFFFFFF, 170 + (int) (85 * Math.sin(now / 130.0)));
				Gfx.border(g, cx, cy, cell, cell, 1, pulse);
			}
		}
	}

	private void drawBottom(GuiGraphicsExtractor g, int w, int h, int m) {
		String state = ClientState.running ? "Oyun devam ediyor"
				: (ClientState.drawn.length > 0 ? "Oyun bitti" : "Oyun başlamadı");
		String s = state + " | Çıkan: " + ClientState.drawn.length + "/90";
		if (ClientState.hasCard()) {
			s += " | Satırın: " + completedRows() + "/3";
		}
		g.text(this.font, s, m, h - 18, 0xFFDDD6FF);
	}

	private int completedRows() {
		int rows = 0;
		for (int r = 0; r < 3; r++) {
			boolean complete = true;
			for (int c = 0; c < 9; c++) {
				int n = ClientState.card[r * 9 + c];
				if (n != 0 && !ClientState.isDrawn(n)) {
					complete = false;
				}
			}
			if (complete) {
				rows++;
			}
		}
		return rows;
	}

	// ---------------------------------------------------- kazanan animasyonu

	private void drawWin(GuiGraphicsExtractor g, long now, int w, int h) {
		if (ClientState.winStart == 0) {
			return;
		}
		long t = now - ClientState.winStart;
		if (t < 0 || t > WIN_MS) {
			return;
		}
		float fade = t < 300 ? t / 300f : (t > WIN_MS - 600 ? Math.max(0f, (WIN_MS - t) / 600f) : 1f);

		// karartma
		g.fill(0, 0, w, h, (int) (0xB0 * fade) << 24);

		// konfeti
		int confetti = Gfx.clamp((int) (255 * fade));
		for (int i = 0; i < 110; i++) {
			float speed = 45f + (i * 37) % 80;
			float px = (float) ((i * 7919L) % Math.max(1, w)) + (float) Math.sin(t / 320.0 + i) * 14f;
			float py = ((t / 1000f) * speed + (i * 131L) % Math.max(1, h)) % (h + 20) - 10;
			int size = 2 + i % 3;
			int col = Gfx.withAlpha(Gfx.hsv((i * 0.07f) % 1f, 0.8f, 1f), confetti);
			g.fill((int) px, (int) py, (int) px + size, (int) py + size + 1, col);
		}

		// bant
		String title = ClientState.winKind == 3 ? "TOMBALA!" : ClientState.winKind + ". ÇİNKO!";
		int cy = h / 2 - h / 10;
		int band = Math.max(30, h / 4);
		g.fill(0, cy - band / 2, w, cy + band / 2, Gfx.withAlpha(0x000000, (int) (150 * fade)));
		g.fill(0, cy - band / 2, w, cy - band / 2 + 2, Gfx.withAlpha(0xFFD54F, confetti));
		g.fill(0, cy + band / 2 - 2, w, cy + band / 2, Gfx.withAlpha(0xFFD54F, confetti));

		// buyuk baslik: renk renk, nabiz gibi atan
		float baseScale = Math.min(h / 56f, w * 0.7f / Math.max(1, this.font.width(title)));
		float scale = baseScale * (1f + 0.07f * (float) Math.sin(t / 110.0));
		float total = 0;
		for (int i = 0; i < title.length(); i++) {
			total += this.font.width(String.valueOf(title.charAt(i))) * scale;
		}
		float lx = (w - total) / 2f;
		for (int i = 0; i < title.length(); i++) {
			String ch = String.valueOf(title.charAt(i));
			float cw = this.font.width(ch) * scale;
			float bounce = (float) Math.sin(t / 150.0 + i * 0.6) * scale * 0.7f;
			Gfx.centered(g, this.font, ch, lx + cw / 2f, cy + bounce, scale,
					Gfx.withAlpha(Gfx.hsv((t / 700f) + i * 0.09f, 0.7f, 1f), confetti));
			lx += cw;
		}

		// kazananin ismi asagidan kayarak gelir
		float slide = Math.min(1f, t / 700f);
		float ny = cy + band / 2f + 14 + (1f - slide) * 40f;
		Gfx.centered(g, this.font, "KAZANAN", w / 2f, ny, Math.max(1f, h / 110f), Gfx.withAlpha(0xFFD54F, confetti));
		String names = ClientState.winNames;
		float ns = Math.max(1f, Math.min(h / 70f, (w * 0.85f) / Math.max(1, this.font.width(names))));
		Gfx.centered(g, this.font, names, w / 2f, ny + 12 + ns * 5, ns, Gfx.withAlpha(0xFFFFFF, confetti));
	}
}
