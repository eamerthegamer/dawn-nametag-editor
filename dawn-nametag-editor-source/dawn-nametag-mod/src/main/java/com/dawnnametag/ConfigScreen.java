package com.dawnnametag;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/** Mod Menu config screen: three tabs (Style, Animation, Colours) plus a live preview. */
public class ConfigScreen extends Screen {
	private static int savedTab = 0;
	private final Screen parent;
	private final Config c = Config.get();
	private int tab = savedTab;
	private int presetIdx = -1;
	private final int[] swatchX = new int[12], swatchY = new int[12];
	private int swatchCount = 0;

	public ConfigScreen(Screen parent) {
		super(Component.literal("Dawn Nametag Editor"));
		this.parent = parent;
	}

	private static final String[] TABS = {"Style", "Animation", "Colours"};

	@Override
	protected void init() {
		int left = this.width / 2 - 210;
		int w = 200;
		swatchCount = 0;

		for (int i = 0; i < 3; i++) {
			final int t = i;
			Button b = Button.builder(Component.literal(i == tab ? "[" + TABS[i] + "]" : TABS[i]), x -> {
				tab = t;
				savedTab = t;
				this.rebuildWidgets();
			}).bounds(left + i * 67, 28, 64, 20).build();
			addRenderableWidget(b);
		}

		int y = 54, step = 24;
		if (tab == 0) {
			addRenderableWidget(Button.builder(Component.literal("Enabled: " + (c.enabled ? "ON" : "OFF")), b -> {
				c.enabled = !c.enabled; Config.changed();
				b.setMessage(Component.literal("Enabled: " + (c.enabled ? "ON" : "OFF")));
			}).bounds(left, y, w, 20).build());
			y += step;
			addRenderableWidget(Button.builder(Component.literal("Effect: " + Config.EFFECT_NAMES[c.effectIndex()]), b -> {
				c.effect = Config.EFFECTS[(c.effectIndex() + 1) % Config.EFFECTS.length]; Config.changed();
				b.setMessage(Component.literal("Effect: " + Config.EFFECT_NAMES[c.effectIndex()]));
			}).bounds(left, y, w, 20).build());
			y += step;
			addRenderableWidget(Button.builder(Component.literal("Colours: " + c.colorCount), b -> {
				c.colorCount = c.colorCount >= 12 ? 2 : c.colorCount + 1; Config.changed();
				b.setMessage(Component.literal("Colours: " + c.colorCount));
			}).bounds(left, y, w, 20).build());
			y += step;
			addRenderableWidget(Button.builder(Component.literal("Preset: " + (presetIdx < 0 ? "(click to browse)" : Presets.name(presetIdx))), b -> {
				presetIdx = (presetIdx + 1) % Presets.ALL.length;
				String[] pc = Presets.colors(presetIdx);
				c.colorCount = pc.length;
				for (int i = 0; i < pc.length; i++) c.colors[i] = pc[i];
				boolean dir = false;
				for (String d : new String[]{"vert", "horz", "diag", "radial", "stripes"}) if (d.equals(c.effect)) dir = true;
				if (!dir) c.effect = "vert";
				Config.changed();
				this.rebuildWidgets();
			}).bounds(left, y, w, 20).build());
			y += step;
			addRenderableWidget(new Slide(left, y, w, "Angle", 0, 360, 1, c.angle, "\u00b0", v -> c.angle = v.intValue()));
			y += step;
			addRenderableWidget(new Slide(left, y, w, "Stripe count", 2, 20, 1, c.stripes, "", v -> c.stripes = v.intValue()));
			y += step;
			addRenderableWidget(new Slide(left, y, w, "Opacity", 0, 100, 1, c.opacity, "%", v -> c.opacity = v.intValue()));
		} else if (tab == 1) {
			addRenderableWidget(Button.builder(Component.literal("Animation: " + Config.ANIM_NAMES[c.animIndex()]), b -> {
				c.animation = Config.ANIMS[(c.animIndex() + 1) % Config.ANIMS.length]; Config.changed();
				b.setMessage(Component.literal("Animation: " + Config.ANIM_NAMES[c.animIndex()]));
			}).bounds(left, y, w, 20).build());
			y += step;
			addRenderableWidget(new Slide(left, y, w, "Colours visible at once", 1, 12, 0.5, c.visible, "", v -> c.visible = v.floatValue()));
			y += step;
			addRenderableWidget(new Slide(left, y, w, "Colour hold", 0, 90, 5, c.hold, "%", v -> c.hold = v.intValue()));
			y += step;
			addRenderableWidget(new Slide(left, y, w, "Frames", 4, 24, 1, c.frames, "", v -> c.frames = v.intValue()));
			y += step;
			addRenderableWidget(new Slide(left, y, w, "Ticks per frame", 1, 10, 1, c.ticksPerFrame, "", v -> c.ticksPerFrame = v.intValue()));
			y += step;
			addRenderableWidget(Button.builder(Component.literal("Smooth blending: " + (c.interpolate ? "ON" : "OFF")), b -> {
				c.interpolate = !c.interpolate; Config.changed();
				b.setMessage(Component.literal("Smooth blending: " + (c.interpolate ? "ON" : "OFF")));
			}).bounds(left, y, w, 20).build());
		} else {
			int n = c.colorCount;
			for (int i = 0; i < n; i++) {
				final int idx = i;
				int col = i / 6, row = i % 6;
				int bx = left + col * 104 + 20, by = y + row * step;
				swatchX[i] = bx - 18;
				swatchY[i] = by + 1;
				swatchCount++;
				EditBox eb = new EditBox(this.font, bx, by, 80, 18, Component.literal("Colour " + (i + 1)));
				eb.setMaxLength(7);
				eb.setValue(c.colors[i]);
				eb.setResponder(s -> {
					String t = s.startsWith("#") ? s : "#" + s;
					if (t.matches("#[0-9a-fA-F]{6}")) { c.colors[idx] = t.toLowerCase(); Config.changed(); }
				});
				addRenderableWidget(eb);
			}
		}

		addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
			.bounds(this.width / 2 - 100, this.height - 28, 200, 20).build());
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
		super.render(g, mouseX, mouseY, partial);
		g.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xFFFFFFFF);
		for (int i = 0; i < swatchCount; i++) {
			int rgb = c.rgb(i);
			g.fill(swatchX[i] - 1, swatchY[i] - 1, swatchX[i] + 17, swatchY[i] + 17, 0xFFFFFFFF);
			g.fill(swatchX[i], swatchY[i], swatchX[i] + 16, swatchY[i] + 16, 0xFF000000 | rgb);
		}
		int px = this.width / 2 + 30, py = 54;
		g.fill(px - 6, py - 6, px + 126, py + 124, 0xFF1D1930);
		g.blit(RenderPipelines.GUI_TEXTURED, IconRenderer.TARGET, px + 15, py, 0f, 0f, 90, 100, IconRenderer.W, IconRenderer.H, IconRenderer.W, IconRenderer.H);
		// nametag-style preview
		int ty = py + 106;
		g.fill(px - 2, ty - 3, px + 94, ty + 14, 0x73000000);
		g.blit(RenderPipelines.GUI_TEXTURED, IconRenderer.TARGET, px + 2, ty, 0f, 0f, 9, 10, IconRenderer.W, IconRenderer.H, IconRenderer.W, IconRenderer.H);
		g.drawString(this.font, "Steve", px + 15, ty + 1, 0xFFFFFFFF, true);
		if (tab == 2 && c.colorCount > 0) {
			g.drawString(this.font, "Hex colours, e.g. #ff7ab8", this.width / 2 - 190, 54 + 6 * 24, 0xFFAAAAAA, false);
		}
	}

	@Override
	public void removed() {
		Config.save();
	}

	@Override
	public void onClose() {
		Config.save();
		this.minecraft.setScreen(parent);
	}

	private static String fmt(double v) {
		return v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(v);
	}

	private static class Slide extends AbstractSliderButton {
		private final String label, suffix;
		private final double min, max, step;
		private final Consumer<Double> setter;

		Slide(int x, int y, int w, String label, double min, double max, double step, double cur, String suffix, Consumer<Double> setter) {
			super(x, y, w, 20, Component.empty(), (Math.max(min, Math.min(max, cur)) - min) / (max - min));
			this.label = label; this.suffix = suffix; this.min = min; this.max = max; this.step = step; this.setter = setter;
			updateMessage();
		}

		private double val() {
			double v = min + this.value * (max - min);
			return Math.max(min, Math.min(max, Math.round(v / step) * step));
		}

		@Override
		protected void updateMessage() {
			setMessage(Component.literal(label + ": " + fmt(val()) + suffix));
		}

		@Override
		protected void applyValue() {
			setter.accept(val());
			Config.changed();
		}
	}
}
