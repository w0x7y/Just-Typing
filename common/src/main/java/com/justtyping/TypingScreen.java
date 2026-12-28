package com.justtyping;

import com.justtyping.core.TypingSession;

/** Every screen carries its own typing session (added by {@code ScreenSessionMixin}), so it lives exactly as long as the screen. */
public interface TypingScreen {
	TypingSession justtyping$session();

	void justtyping$setSession(TypingSession session);
}
