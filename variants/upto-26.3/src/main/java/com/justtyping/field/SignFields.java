package com.justtyping.field;

import com.justtyping.core.TypingField;
import com.justtyping.version.signmixin.SignEditScreenAccessor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;

/** Up to 26.3 the sign screen holds the four lines itself and sends every key to the current one, whatever widget has focus. */
final class SignFields {
	private SignFields() {
	}

	static ScreenFields find(AbstractSignEditScreen sign) {
		int count = ((SignEditScreenAccessor) sign).justtyping$messages().length;
		List<TypingField> lines = new ArrayList<>(count);
		for (int i = 0; i < count; i++) {
			lines.add(new SignLineField(sign, i, true));
		}
		return new ScreenFields(lines, lines.get(((SignEditScreenAccessor) sign).justtyping$line()));
	}
}
