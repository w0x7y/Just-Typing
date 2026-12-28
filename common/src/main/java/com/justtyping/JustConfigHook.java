package com.justtyping;

import com.justconfig.JustConfig;
import com.justconfig.Page;
import com.justtyping.core.DictionarySelection;
import com.justtyping.core.KeyCombo;
import com.justtyping.core.Settings;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.input.KeyEvent;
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
				.name(Component.empty().append(Languages.flag(code)).append(" ").append(Languages.label(code)))
				.about(() -> {
					Component download = Languages.download(code);
					return download == null ? Component.empty() : download;
				});
		}
	}

	private static void shortcut(Page page, String name, KeyCombo fallback, Supplier<KeyCombo> get, Consumer<KeyCombo> set) {
		page.shortcut(KEY + "shortcut." + name, JustConfigHook::label, JustConfigHook::read, fallback, get, set)
			.locked(() -> JustTyping.settings().undoRedo ? null : Component.translatable(KEY + "undo_redo.first"));
	}

	private static KeyCombo read(KeyEvent event) {
		KeyCombo pressed = ScreenHooks.combo(event);
		// A letter or digit alone would stop the player from typing it.
		boolean typed = pressed.key().length() == 1 && !pressed.ctrl() && !pressed.alt();
		return typed || !KeyCombo.SHORTCUT_KEYS.contains(pressed.key()) ? null : pressed;
	}

	private static Component label(KeyCombo keys) {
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
		return text.append(keys.key().length() == 1 ? Component.literal(keys.key().toUpperCase(Locale.ROOT))
			: InputConstants.getKey(ScreenHooks.KEY_PREFIX + keys.key()).getDisplayName());
	}
}
