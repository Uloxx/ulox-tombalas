package com.ulox.tombalas.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Kucuk cizim yardimcilari (daire, yuvarlak dikdortgen, buyutulmus yazi, renkler). */
final class Gfx {
	private Gfx() {
	}

	static int clamp(int v) {
		return Math.max(0, Math.min(255, v));
	}

	/** Rengi koyulastirir (f < 1) ya da acar (f > 1). */
	static int shade(int rgb, float f) {
		int r = clamp((int) (((rgb >> 16) & 255) * f));
		int g = clamp((int) (((rgb >> 8) & 255) * f));
		int b = clamp((int) ((rgb & 255) * f));
		return 0xFF000000 | (r << 16) | (g << 8) | b;
	}

	static int withAlpha(int rgb, int alpha) {
		return (clamp(alpha) << 24) | (rgb & 0xFFFFFF);
	}

	/** h, s, v: 0..1 arasi. */
	static int hsv(float h, float s, float v) {
		h = h - (float) Math.floor(h);
		float hh = h * 6f;
		int i = (int) hh;
		float f = hh - i;
		float p = v * (1f - s);
		float q = v * (1f - s * f);
		float t = v * (1f - s * (1f - f));
		float r;
		float g;
		float b;
		switch (i % 6) {
			case 0 -> { r = v; g = t; b = p; }
			case 1 -> { r = q; g = v; b = p; }
			case 2 -> { r = p; g = v; b = t; }
			case 3 -> { r = p; g = q; b = v; }
			case 4 -> { r = t; g = p; b = v; }
			default -> { r = v; g = p; b = q; }
		}
		return 0xFF000000 | (clamp((int) (r * 255)) << 16) | (clamp((int) (g * 255)) << 8) | clamp((int) (b * 255));
	}

	static void circle(GuiGraphicsExtractor g, int cx, int cy, int r, int color) {
		if (r <= 0) {
			return;
		}
		for (int dy = -r; dy <= r; dy++) {
			int dx = (int) Math.round(Math.sqrt((double) r * r - (double) dy * dy));
			g.fill(cx - dx, cy + dy, cx + dx, cy + dy + 1, color);
		}
	}

	/** Koseleri hafif kesik dikdortgen. */
	static void rrect(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
		g.fill(x + 1, y, x + w - 1, y + h, color);
		g.fill(x, y + 1, x + w, y + h - 1, color);
	}

	static void border(GuiGraphicsExtractor g, int x, int y, int w, int h, int t, int color) {
		g.fill(x, y, x + w, y + t, color);
		g.fill(x, y + h - t, x + w, y + h, color);
		g.fill(x, y + t, x + t, y + h - t, color);
		g.fill(x + w - t, y + t, x + w, y + h - t, color);
	}

	/** Yaziyi (cx, cy) merkezli ve scale kadar buyutulmus cizer. */
	static void centered(GuiGraphicsExtractor g, Font font, String s, float cx, float cy, float scale, int color) {
		g.pose().pushMatrix();
		g.pose().translate(cx, cy);
		g.pose().scale(scale);
		g.text(font, s, -font.width(s) / 2, -font.lineHeight / 2, color);
		g.pose().popMatrix();
	}

	/** Yaziyi (x, y) sol-ust kosesinden baslayarak buyutulmus cizer. */
	static void scaled(GuiGraphicsExtractor g, Font font, String s, float x, float y, float scale, int color) {
		g.pose().pushMatrix();
		g.pose().translate(x, y);
		g.pose().scale(scale);
		g.text(font, s, 0, 0, color);
		g.pose().popMatrix();
	}
}
