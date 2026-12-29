package com.justtyping;

import com.justconfig.JustConfig;
import com.justconfig.Page;
import com.justtyping.core.DictionarySelection;
import com.justtyping.core.KeyCombo;
import com.justtyping.core.Settings;
import com.justtyping.core.TextState;
import com.justtyping.core.TypingField;
import com.justtyping.core.TypingSession;
import com.justtyping.version.VersionBridge;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Lists every setting in Just Config's menu, where a change applies at once. Loads only when Just Config is installed. */
final class JustConfigHook {
	private static final String KEY = "justtyping.settings.";

	private JustConfigHook() {
	}

	static void register() {
		Settings settings = JustTyping.settings();
		Settings defaults = new Settings();
		Page page = JustConfig.page(JustTyping.MOD_ID, () -> {
				Languages.choose();
				JustTyping.saveSettings();
			})
			.category(KEY + "category")
			.preview((graphics, x, y, width, height, opacity) -> {
				if (opacity < 1) {
					return true;
				}
				// Three suggestions are taller than the strip. Whole pixels keep the letters sharp.
				int pixels = Minecraft.getInstance().getWindow().getGuiScale();
				float scale = Math.max(1, (int) (pixels * height / (float) Preview.HEIGHT)) / (float) pixels;
				graphics.pose().pushMatrix();
				graphics.pose().translate(x, y);
				graphics.pose().scale(scale, scale);
				Preview.draw(VersionBridge.canvas(graphics), (int) (width / scale), (int) (height / scale));
				graphics.pose().popMatrix();
				return true;
			})
			.onOff(() -> settings.enabled, on -> settings.enabled = on)
			.toggle(KEY + "spell_check", defaults.spellCheck, () -> settings.spellCheck, on -> settings.spellCheck = on)
			.toggle(KEY + "autocomplete", defaults.autocomplete, () -> settings.autocomplete, on -> settings.autocomplete = on)
			.words(KEY + "personal_dictionary", JustTyping.checker()::personalWords, JustTyping.checker()::setPersonalWords)
			.gap()
			.toggle(KEY + "undo_redo", defaults.undoRedo, () -> settings.undoRedo, on -> settings.undoRedo = on);
		shortcut(page, "undo", defaults.undoKey, () -> settings.undoKey, keys -> settings.undoKey = keys);
		shortcut(page, "redo", defaults.redoKey, () -> settings.redoKey, keys -> settings.redoKey = keys);
		shortcut(page, "redo_alt", defaults.redoAltKey, () -> settings.redoAltKey, keys -> settings.redoAltKey = keys);
		page.gap();
		for (String code : SettingsScreen.languageChoices(settings)) {
			page.toggle(KEY + "languages", code.equals(DictionarySelection.GAME_LANGUAGE), () -> settings.languages.contains(code),
					on -> SettingsScreen.useLanguage(settings, code, on))
				.name(code, Component.empty().append(Languages.flag(code)).append(" ").append(Languages.label(code)))
				.about(() -> {
					Component download = Languages.download(code);
					return download == null ? Component.empty() : download;
				});
		}
	}

	/** A chat line with a mistake and a word that is not finished, drawn by the code that draws on the real one. */
	private record Preview(TextState state, int y) implements TypingField {
		/** Three suggestions, in the pixels of the chat. */
		static final int HEIGHT = 36;
		private static final int X = 4;

		static void draw(Canvas canvas, int width, int height) {
			String text = I18n.get(KEY + "preview");
			int y = (height - 8) / 2;
			canvas.fill(0, y - 2, width, y + 10, 0x80000000);
			canvas.text(Minecraft.getInstance().font, text, X, y, 0xFFE0E0E0);
			Settings settings = JustTyping.settings();
			if (!settings.enabled) {
				return;
			}
			// Suggestions only come up while someone types, so the last letter comes after the rest.
			TypingSession session = new TypingSession(JustTyping.checker(), settings);
			Preview before = new Preview(TextState.of(text.substring(0, text.length() - 1), text.length() - 1), y);
			session.overlay(List.of(before), before, 0);
			Preview after = new Preview(TextState.of(text, text.length()), y);
			ScreenHooks.draw(canvas, session.overlay(List.of(after), after, 0), width, height);
		}

		@Override
		public Object key() {
			return KEY;
		}

		@Override
		public boolean assist() {
			return true;
		}

		@Override
		public void apply(TextState state) {
		}

		@Override
		public List<Line> lines() {
			return List.of(new Line(0, state.text().length(), X, y, 1));
		}

		@Override
		public int textWidth(String text) {
			return Minecraft.getInstance().font.width(text);
		}
	}

	private static void shortcut(Page page, String name, KeyCombo fallback, Supplier<KeyCombo> get, Consumer<KeyCombo> set) {
		page.shortcut(KEY + "shortcut." + name, JustConfigHook::label, JustConfigHook::read, fallback.toString(), () -> get.get().toString(), text -> {
				if (KeyCombo.isShortcut(text)) {
					set.accept(KeyCombo.parse(text));
				}
			})
			.locked(() -> JustTyping.settings().undoRedo ? null : Component.translatable(KEY + "undo_redo.first"));
	}

	private static String read(KeyEvent event) {
		String pressed = ScreenHooks.combo(event).toString();
		return KeyCombo.isShortcut(pressed) ? pressed : null;
	}

	private static Component label(String shortcut) {
		KeyCombo keys = KeyCombo.parse(shortcut);
		MutableComponent text = Component.empty();
		if (keys.ctrl()) {
			text.append(Component.translatable(KEY + "shortcut.ctrl")).append("+");
		}
		if (keys.shift()) {
			text.append(Component.translatable(KEY + "shortcut.shift")).append("+");
		}
		if (keys.alt()) {
			text.append(Component.translatable(KEY + "shortcut.alt")).append("+");
		}
		// Someone who edits the file can write a key that does not exist.
		return text.append(keys.key().length() == 1 || !KeyCombo.SHORTCUT_KEYS.contains(keys.key()) ? Component.literal(keys.key().toUpperCase(Locale.ROOT))
			: InputConstants.getKey(ScreenHooks.KEY_PREFIX + keys.key()).getDisplayName());
	}
}
