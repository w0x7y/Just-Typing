package com.justtyping.field;

import com.justtyping.mixin.AnvilScreenAccessor;
import com.justtyping.mixin.BookEditScreenAccessor;
import com.justtyping.mixin.BookSignScreenAccessor;
import com.justtyping.mixin.ChatScreenAccessor;
import com.justtyping.core.TypingField;
import java.util.List;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.BookSignScreen;

/**
 * The text fields of a screen: all of them (for underlines) and the one being typed in. This is the only
 * place that decides which fields get spell check and autocomplete.
 */
public record ScreenFields(List<TypingField> all, TypingField focused) {
	/**
	 * Keys for chat, anvil rename and book title boxes. Their screens build a new box whenever they resize,
	 * so keying them by the box would lose their undo history.
	 */
	private enum Box { CHAT, ANVIL_NAME, BOOK_TITLE }

	/** Null when the screen has no field to help with. */
	public static ScreenFields find(Screen screen) {
		if (screen instanceof AbstractSignEditScreen sign) {
			return SignFields.find(sign);
		}
		if (screen instanceof BookEditScreen book) {
			BookEditScreenAccessor fields = (BookEditScreenAccessor) book;
			MultiLineEditBox page = fields.justtyping$page();
			if (page == null || !page.isFocused() || !page.isActive()) {
				return null;
			}
			TypingField field = new BookPageField(page, fields.justtyping$currentPage(), true);
			return new ScreenFields(List.of(field), field);
		}
		if (screen.getFocused() instanceof EditBox box && box.canConsumeInput() && box.isVisible()) {
			TypingField field = editBox(screen, box);
			return new ScreenFields(List.of(field), field);
		}
		return null;
	}

	/** Spell check and autocomplete: chat (except commands), anvil rename and book titles. Other boxes only get undo/redo. */
	private static EditBoxField editBox(Screen screen, EditBox box) {
		if (screen instanceof ChatScreen chat && ((ChatScreenAccessor) chat).justtyping$input() == box) {
			return new EditBoxField(box, Box.CHAT, !box.getValue().startsWith("/"));
		}
		if (screen instanceof AnvilScreen anvil && ((AnvilScreenAccessor) anvil).justtyping$name() == box) {
			return new EditBoxField(box, Box.ANVIL_NAME, true);
		}
		if (screen instanceof BookSignScreen bookSign && ((BookSignScreenAccessor) bookSign).justtyping$titleBox() == box) {
			return new EditBoxField(box, Box.BOOK_TITLE, true);
		}
		return new EditBoxField(box, box, false);
	}
}
