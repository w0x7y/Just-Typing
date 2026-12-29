package com.justconfig;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Signatures of the real class in Just Config 0.5.0. Only for the compiler, so nothing here runs. */
public final class JustConfig {
	@FunctionalInterface
	public interface Content {
		boolean draw(GuiGraphicsExtractor graphics, int x, int y, int width, int height, float opacity);
	}

	public static Page page(String mod, Runnable save) {
		throw new AssertionError();
	}
}
