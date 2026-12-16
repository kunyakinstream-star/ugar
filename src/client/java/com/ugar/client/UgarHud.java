package com.ugar.client;

import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

/** Шкала «Угар» справа + психоделический оверлей и «бред» на экране во время трипа. */
public final class UgarHud {
	private static final String[] PHRASES = {
			"ВСЁ ПЛЫВЁТ...", "ПОЛ ЖИВОЙ", "КТО ЭТО?!", "Я ЛЕЧУ", "ГДЕ Я?", "ТОШНИТ", "ДИЕВ ИДЁТ", "ЕЩЁ ПО ОДНОЙ?",
	};

	private UgarHud() {
	}

	public static void extract(GuiGraphicsExtractor g, DeltaTracker delta) {
		float level = UgarClientState.level;
		boolean trip = UgarClientState.tripping();
		if (level <= 0.05F && !trip) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		int w = mc.getWindow().getGuiScaledWidth();
		int h = mc.getWindow().getGuiScaledHeight();
		long ms = Util.getMillis();
		float k = UgarClientState.intensity();

		// --- цветной туман, который перетекает по радуге
		if (k > 0.05F) {
			float hue = (ms % 9000L) / 9000.0F;
			float pulse = 0.6F + 0.4F * (float) Math.sin(ms / 700.0);
			int alpha = (int) (k * (trip ? 85.0F : 40.0F) * pulse);
			g.fill(0, 0, w, h, (alpha << 24) | hsv(hue, 0.75F, 1.0F));

			// --- виньетка («туннельное зрение»)
			int steps = 14;
			int vig = (int) (k * (trip ? 200.0F : 110.0F));
			for (int i = 0; i < steps; i++) {
				int a = (int) (vig * (1.0F - i / (float) steps));
				int col = a << 24;
				g.fill(i * 6, 0, i * 6 + 6, h, col);
				g.fill(w - i * 6 - 6, 0, w - i * 6, h, col);
				g.fill(0, i * 5, w, i * 5 + 5, col);
				g.fill(0, h - i * 5 - 5, w, h - i * 5, col);
			}
		}

		// --- бред на экране
		if (trip) {
			long slot = ms / 3000L;
			long within = ms % 3000L;
			if (within < 1500L) {
				String phrase = PHRASES[(int) (slot % PHRASES.length)];
				int px = (int) (((slot * 7919L) % 100L) / 100.0F * Math.max(1, w - 140)) + 20;
				int py = (int) (((slot * 104729L) % 100L) / 100.0F * Math.max(1, h - 60)) + 20;
				int a = (int) (255.0F * Mth.clamp(1.0F - Math.abs(within - 750L) / 750.0F, 0.0F, 1.0F));
				g.text(mc.font, phrase, px, py, (a << 24) | 0xFFFF55, true);
			}
		}

		// --- шкала Угар (справа по центру)
		int bx = w - 22;
		int by = h / 2 - 50;
		g.fill(bx - 2, by - 2, bx + 12, by + 102, 0xFF000000);
		g.fill(bx, by, bx + 10, by + 100, 0xFF2A2A2A);
		int fillH = Mth.clamp((int) level, 0, 100);
		int r;
		int gr;
		if (level < 50.0F) {
			r = (int) (level / 50.0F * 255.0F);
			gr = 200;
		} else {
			r = 255;
			gr = (int) (200.0F * (1.0F - (level - 50.0F) / 50.0F));
		}
		int color = 0xFF000000 | (Mth.clamp(r, 0, 255) << 16) | (Mth.clamp(gr, 0, 255) << 8) | 0x30;
		if (trip && (ms / 250L) % 2L == 0L) {
			color = 0xFFFF2020;
		}
		g.fill(bx, by + 100 - fillH, bx + 10, by + 100, color);
		g.text(mc.font, "УГАР", bx - 18, by - 14, 0xFFFFFFFF, true);
		g.text(mc.font, (int) level + "%", bx - 4, by + 106, 0xFFFFFFFF, true);
	}

	private static int hsv(float hue, float sat, float val) {
		float hh = (hue - (float) Math.floor(hue)) * 6.0F;
		int i = (int) hh;
		float f = hh - i;
		float p = val * (1.0F - sat);
		float q = val * (1.0F - sat * f);
		float t = val * (1.0F - sat * (1.0F - f));
		float r;
		float g;
		float b;
		switch (i) {
			case 0 -> { r = val; g = t; b = p; }
			case 1 -> { r = q; g = val; b = p; }
			case 2 -> { r = p; g = val; b = t; }
			case 3 -> { r = p; g = q; b = val; }
			case 4 -> { r = t; g = p; b = val; }
			default -> { r = val; g = p; b = q; }
		}
		return ((int) (r * 255.0F) << 16) | ((int) (g * 255.0F) << 8) | (int) (b * 255.0F);
	}
}
