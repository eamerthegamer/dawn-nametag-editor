package com.dawnnametag;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Paints the Dawn nametag icon on the CPU and keeps it registered as feather:textures/gui/dawn_icon.png.
 * Because Dawn sees ONE normal 522x577 texture that changes over time (not a frame sheet), animations work.
 */
public final class IconRenderer {
	public static final int W = 522, H = 577;
	public static final Identifier TARGET = Identifier.fromNamespaceAndPath("feather", "textures/gui/dawn_icon.png");

	private static final int[] RAINBOW = {0xff4d4d, 0xffa64d, 0xffe94d, 0x5ce65c, 0x4dc3ff, 0x7a5cff, 0xe65cff};
	private static final float[] RAINBOW_POS = {0f, .17f, .34f, .5f, .67f, .84f, 1f};
	private static final int LUT_SIZE = 2048;

	private static int[] opaqueIdx;   // pixel indices (y*W+x) where the icon has alpha
	private static int[] baseArgb;    // original icon pixels
	private static DynamicTexture texture;
	private static int lastRevision = -1;
	private static long lastFrameKey = Long.MIN_VALUE;

	private interface Painter { int rgbAt(int x, int y); }

	private IconRenderer() {}

	private static void loadBase() {
		if (baseArgb != null) return;
		try {
			BufferedImage bi = ImageIO.read(IconRenderer.class.getResourceAsStream("/assets/dawnnametag/icon_base.png"));
			baseArgb = new int[W * H];
			bi.getRGB(0, 0, W, H, baseArgb, 0, W);
			int n = 0;
			for (int p : baseArgb) if ((p >>> 24) != 0) n++;
			opaqueIdx = new int[n];
			n = 0;
			for (int i = 0; i < baseArgb.length; i++) if ((baseArgb[i] >>> 24) != 0) opaqueIdx[n++] = i;
		} catch (Exception e) {
			DawnNametagMod.LOGGER.error("Could not load base icon", e);
			baseArgb = new int[W * H];
			opaqueIdx = new int[0];
		}
	}

	/** Called every client tick. */
	public static void tick(Minecraft mc) {
		TextureManager tm = mc.getTextureManager();
		if (tm == null) return;
		loadBase();
		boolean dirty = false;
		// (Re)register our texture if missing, or if a resource reload replaced it with Dawn's static PNG.
		AbstractTexture current = tm.getTexture(TARGET);
		if (texture == null || current != texture) {
			NativeImage img = new NativeImage(W, H, true);
			texture = new DynamicTexture(() -> "dawnnametag icon", img);
			tm.register(TARGET, texture);
			dirty = true;
		}

		Config c = Config.get();
		boolean animated = c.enabled && !c.animation.equals("none") && !c.effect.equals("invisible");
		double phase = 0;
		long key;
		if (animated) {
			long period = (long) c.frames * c.ticksPerFrame * 50L;
			double x = (System.currentTimeMillis() % period) / (double) period;
			if (c.interpolate) {
				phase = x;
				key = System.nanoTime(); // always redraw
			} else {
				int f = (int) Math.floor(x * c.frames);
				phase = f / (double) c.frames;
				key = f;
			}
		} else {
			key = -1;
		}
		if (!dirty && lastRevision == Config.revision && key == lastFrameKey) return;
		lastRevision = Config.revision;
		lastFrameKey = key;
		paint(texture.getPixels(), c, phase);
		texture.upload();
	}

	private static void paint(NativeImage img, Config c, double phase) {
		boolean on = c.enabled;
		String fx = on ? c.effect : "original";
		String an = on ? c.animation : "none";
		if (fx.equals("invisible")) {
			for (int i : opaqueIdx) img.setPixel(i % W, i / W, 0);
			return;
		}
		double alphaMul = on ? c.opacity / 100.0 : 1.0;
		if (an.equals("pulse")) alphaMul *= 0.35 + 0.65 * (0.5 - 0.5 * Math.cos(2 * Math.PI * phase));

		int n = fx.equals("solid") ? 1 : c.colorCount;
		int[] cols = new int[Math.max(n, 2)];
		for (int i = 0; i < cols.length; i++) cols[i] = c.rgb(Math.min(i, 11));
		boolean scroll = an.equals("scroll");
		double ang = Math.toRadians(c.angle);
		double cx = W / 2.0, cy = H / 2.0;

		Painter painter;
		if (fx.equals("original")) {
			painter = null;
		} else if (fx.equals("solid")) {
			int col = cols[0];
			painter = (x, y) -> col;
		} else if (fx.equals("stripes")) {
			int bn = c.stripes;
			double L = Math.hypot(W, H), bw = L / bn;
			double sh = scroll ? phase * n * bw : 0;
			double cs = Math.cos(ang), sn = Math.sin(ang);
			final int nn = n;
			painter = (x, y) -> {
				double dx = x + 0.5 - cx, dy = y + 0.5 - cy;
				double ly = -dx * sn + dy * cs;
				int idx = (int) Math.floor((ly + L / 2 - sh) / bw);
				return cols[((idx % nn) + nn) % nn];
			};
		} else if (fx.equals("radial")) {
			int[] lut = lut(evenStops(cols, n));
			double R = Math.hypot(W, H) / 2;
			painter = (x, y) -> sample(lut, Math.hypot(x + 0.5 - cx, y + 0.5 - cy) / R);
		} else {
			boolean rb = fx.startsWith("rainbow");
			int[] pat = rb ? RAINBOW : java.util.Arrays.copyOf(cols, n);
			int m = pat.length;
			double a = (fx.equals("vert") || fx.equals("rainbowv")) ? Math.PI / 2 : (fx.equals("horz") || fx.equals("rainbowh")) ? 0 : ang;
			double ux = Math.cos(a), uy = Math.sin(a);
			double r = Math.abs(ux) * W / 2 + Math.abs(uy) * H / 2, L = 2 * r;
			double sx = cx - ux * r, sy = cy - uy * r;
			double x0, y0, x1, y1;
			List<float[]> stops = new ArrayList<>();
			if (scroll) {
				double S = Math.max(1, m / Math.min(c.visible, m));
				x0 = sx - ux * L * S; y0 = sy - uy * L * S;
				x1 = sx + 3 * L * S * ux; y1 = sy + 3 * L * S * uy;
				double hd = c.hold / 100.0;
				for (int k = -1; k <= 1; k++) for (int i = 0; i < m; i++) {
					double u0 = (i + .5 - hd / 2) / m, u1 = (i + .5 + hd / 2) / m;
					stops.add(new float[]{(float) ((k + phase + u0 + 1) / 4), pat[i]});
					stops.add(new float[]{(float) ((k + phase + u1 + 1) / 4), pat[i]});
				}
			} else {
				x0 = sx; y0 = sy; x1 = sx + ux * L; y1 = sy + uy * L;
				if (rb) for (int i = 0; i < m; i++) stops.add(new float[]{RAINBOW_POS[i], RAINBOW[i]});
				else stops = evenStops(cols, n);
			}
			int[] lut = lut(stops);
			double dx = x1 - x0, dy = y1 - y0, dd = dx * dx + dy * dy;
			final double fx0 = x0, fy0 = y0;
			painter = (x, y) -> sample(lut, ((x + 0.5 - fx0) * dx + (y + 0.5 - fy0) * dy) / dd);
		}

		// shimmer: white band sweeping diagonally
		boolean shimmer = an.equals("shimmer");
		double sux = 0, suy = 0, smx = 0, smy = 0, shw = 1;
		if (shimmer) {
			double q = Math.PI / 4;
			sux = Math.cos(q); suy = Math.sin(q);
			double r = Math.abs(sux) * W / 2 + Math.abs(suy) * H / 2, L = 2 * r;
			double p = phase * 1.6 - 0.3;
			smx = cx - sux * r + sux * L * p; smy = cy - suy * r + suy * L * p;
			shw = L * 0.16;
		}

		for (int i : opaqueIdx) {
			int x = i % W, y = i / W;
			int base = baseArgb[i];
			int rgb = painter == null ? (base & 0xFFFFFF) : painter.rgbAt(x, y);
			if (shimmer) {
				double s = (((x + 0.5 - (smx - sux * shw)) * sux + (y + 0.5 - (smy - suy * shw)) * suy) / (2 * shw));
				double sa = 0;
				if (s > 0 && s < 1) sa = 0.85 * (s <= 0.5 ? s / 0.5 : (1 - s) / 0.5);
				if (sa > 0) {
					int rr = (int) Math.round(((rgb >> 16) & 255) * (1 - sa) + 255 * sa);
					int gg = (int) Math.round(((rgb >> 8) & 255) * (1 - sa) + 255 * sa);
					int bb = (int) Math.round((rgb & 255) * (1 - sa) + 255 * sa);
					rgb = (rr << 16) | (gg << 8) | bb;
				}
			}
			int al = (int) Math.round((base >>> 24) * alphaMul);
			img.setPixel(x, y, (al << 24) | (rgb & 0xFFFFFF));
		}
	}

	private static List<float[]> evenStops(int[] cols, int n) {
		List<float[]> s = new ArrayList<>();
		for (int i = 0; i < n; i++) s.add(new float[]{n == 1 ? 0f : i / (float) (n - 1), cols[i]});
		return s;
	}

	private static int sample(int[] lut, double t) {
		if (!(t > 0)) return lut[0];
		if (t >= 1) return lut[LUT_SIZE - 1];
		return lut[(int) (t * (LUT_SIZE - 1))];
	}

	/** Canvas-style gradient lookup table. Equal offsets give a hard edge (later stop wins). */
	private static int[] lut(List<float[]> stops) {
		List<float[]> s = new ArrayList<>(stops);
		s.sort(Comparator.comparingDouble(a -> a[0])); // stable
		int[] out = new int[LUT_SIZE];
		for (int i = 0; i < LUT_SIZE; i++) {
			float t = i / (float) (LUT_SIZE - 1);
			int k = -1;
			for (int j = 0; j < s.size(); j++) if (s.get(j)[0] <= t) k = j; else break;
			if (k < 0) { out[i] = (int) s.get(0)[1]; continue; }
			if (k == s.size() - 1) { out[i] = (int) s.get(k)[1]; continue; }
			float[] a = s.get(k), b = s.get(k + 1);
			float f = (t - a[0]) / (b[0] - a[0]);
			int ca = (int) a[1], cb = (int) b[1];
			int r = Math.round(((ca >> 16) & 255) * (1 - f) + ((cb >> 16) & 255) * f);
			int g = Math.round(((ca >> 8) & 255) * (1 - f) + ((cb >> 8) & 255) * f);
			int bl = Math.round((ca & 255) * (1 - f) + (cb & 255) * f);
			out[i] = (r << 16) | (g << 8) | bl;
		}
		return out;
	}
}
