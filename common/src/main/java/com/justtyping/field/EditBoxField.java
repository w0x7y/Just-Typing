package com.justtyping.field;

import com.justtyping.core.TextState;
import com.justtyping.core.TypingField;
import com.justtyping.mixin.EditBoxAccessor;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;

/**
 * A single-line text box: chat, anvil rename, book title and every other {@link EditBox}. The key is
 * chosen by {@link ScreenFields}.
 */
record EditBoxField(EditBox box, Object key, boolean assist) implements TypingField {
	@Override
	public TextState state() {
		return new TextState(box.getValue(), box.getCursorPosition(), ((EditBoxAccessor) box).justtyping$highlightPos());
	}

	/** Replaces the text as typing over it would, so a box that refuses text too wide for it, like a sign's, still does. */
	@Override
	public void apply(TextState state) {
		box.moveCursorToStart(false);
		box.moveCursorToEnd(true);
		box.insertText(state.text());
		box.moveCursorTo(state.anchor(), false);
		box.moveCursorTo(state.cursor(), true);
	}

	/** The part of the text that fits in the box, from where it's scrolled to. */
	@Override
	public List<Line> lines() {
		EditBoxAccessor fields = (EditBoxAccessor) box;
		String value = box.getValue();
		int displayPos = Math.min(fields.justtyping$displayPos(), value.length());
		String shown = font().plainSubstrByWidth(value.substring(displayPos), box.getInnerWidth());
		return List.of(new Line(displayPos, displayPos + shown.length(), fields.justtyping$textX(), fields.justtyping$textY(), 1));
	}

	/** Chat draws with a font that hides suspicious characters, so it's measured with the box's own font. */
	@Override
	public int textWidth(String text) {
		return font().width(text);
	}

	private Font font() {
		return ((EditBoxAccessor) box).justtyping$font();
	}
}
