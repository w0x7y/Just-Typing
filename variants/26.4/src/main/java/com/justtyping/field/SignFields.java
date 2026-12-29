package com.justtyping.field;

import com.justtyping.core.TypingField;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;

/** From 26.4 every line of a sign is a text box of its own. */
final class SignFields {
	private SignFields() {
	}

	/** Null while the Done button has focus. */
	static ScreenFields find(AbstractSignEditScreen sign) {
		List<TypingField> lines = new ArrayList<>();
		TypingField focused = null;
		for (GuiEventListener child : sign.children()) {
			if (child instanceof EditBox box) {
				// The line's number is its key, so its undo history outlives the box.
				TypingField line = new EditBoxField(box, lines.size(), true);
				lines.add(line);
				if (box == sign.getFocused()) {
					focused = line;
				}
			}
		}
		return focused == null ? null : new ScreenFields(lines, focused);
	}
}
