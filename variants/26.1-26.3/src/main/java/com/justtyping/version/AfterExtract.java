package com.justtyping.version;

import com.justtyping.ScreenHooks;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.Screen;

/** Fabric's event for drawing over a screen. From 26.4 it no longer passes the mouse and the frame time. */
final class AfterExtract {
	private AfterExtract() {
	}

	static void register(Screen screen) {
		ScreenEvents.afterExtract(screen).register((s, graphics, mouseX, mouseY, delta) -> ScreenHooks.render(s, VersionBridge.canvas(graphics)));
	}
}
