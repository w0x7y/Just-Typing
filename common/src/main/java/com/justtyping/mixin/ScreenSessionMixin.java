package com.justtyping.mixin;

import com.justtyping.TypingScreen;
import com.justtyping.core.TypingSession;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Screen.class)
abstract class ScreenSessionMixin implements TypingScreen {
	@Unique
	private TypingSession justtyping$session;

	@Override
	public TypingSession justtyping$session() {
		return justtyping$session;
	}

	@Override
	public void justtyping$setSession(TypingSession session) {
		justtyping$session = session;
	}
}
