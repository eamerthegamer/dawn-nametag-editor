package com.dawnnametag;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Settings, mirroring the controls of the HTML icon pack maker. */
public class Config {
	public static final String[] EFFECTS = {"vert", "horz", "diag", "radial", "rainbowv", "rainbowh", "stripes", "solid", "original", "invisible"};
	public static final String[] EFFECT_NAMES = {"Gradient, top to bottom", "Gradient, left to right", "Gradient, diagonal", "Gradient, centre outwards",
		"Rainbow, top to bottom", "Rainbow, left to right", "Stripes", "Solid colour", "Original (white)", "Invisible"};
	public static final String[] ANIMS = {"none", "scroll", "pulse", "shimmer"};
	public static final String[] ANIM_NAMES = {"None (static)", "Colours flow", "Pulse", "Shimmer"};

	public boolean enabled = true;
	public String effect = "vert";
	public int colorCount = 4;
	public String[] colors = {"#ff7ab8", "#ffd36a", "#7affc8", "#6ab8ff", "#b87aff", "#ff9a56", "#ffe36a", "#8aff8a", "#6af0ff", "#6a8aff", "#b06aff", "#ff6ad5"};
	public int stripes = 8;
	public int angle = 45;
	public int opacity = 100;
	public String animation = "none";
	public float visible = 3f;
	public int hold = 50;
	public int frames = 16;
	public int ticksPerFrame = 2;
	public boolean interpolate = false;

	private static Config instance;
	/** Bumped on every edit so the renderer knows to redraw. */
	public static volatile int revision = 0;
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	public static Config get() {
		if (instance == null) load();
		return instance;
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("dawnnametag.json");
	}

	public static void load() {
		try (Reader r = Files.newBufferedReader(path())) {
			instance = GSON.fromJson(r, Config.class);
		} catch (Exception e) {
			instance = null;
		}
		if (instance == null) instance = new Config();
		instance.sanitize();
		revision++;
	}

	public static void save() {
		try (Writer w = Files.newBufferedWriter(path())) {
			GSON.toJson(get(), w);
		} catch (Exception e) {
			DawnNametagMod.LOGGER.warn("Could not save config", e);
		}
	}

	public static void changed() {
		revision++;
	}

	public int effectIndex() {
		for (int i = 0; i < EFFECTS.length; i++) if (EFFECTS[i].equals(effect)) return i;
		return 0;
	}

	public int animIndex() {
		for (int i = 0; i < ANIMS.length; i++) if (ANIMS[i].equals(animation)) return i;
		return 0;
	}

	private void sanitize() {
		String[] def = new Config().colors;
		String[] fixed = new String[12];
		for (int i = 0; i < 12; i++) fixed[i] = (colors != null && i < colors.length && colors[i] != null && colors[i].matches("#[0-9a-fA-F]{6}")) ? colors[i] : def[i];
		colors = fixed;
		colorCount = Math.max(2, Math.min(12, colorCount));
		stripes = Math.max(2, Math.min(20, stripes));
		opacity = Math.max(0, Math.min(100, opacity));
		hold = Math.max(0, Math.min(90, hold));
		frames = Math.max(4, Math.min(24, frames));
		ticksPerFrame = Math.max(1, Math.min(10, ticksPerFrame));
		visible = Math.max(1f, Math.min(12f, visible));
		if (effect == null) effect = "vert";
		if (animation == null) animation = "none";
	}

	public int rgb(int i) {
		return Integer.parseInt(colors[i].substring(1), 16);
	}
}
