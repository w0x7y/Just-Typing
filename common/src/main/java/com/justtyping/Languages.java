package com.justtyping;

import com.justtyping.core.DictionarySelection;
import com.justtyping.core.LanguageDictionary;
import com.justtyping.core.LanguagePacks;
import com.justtyping.core.StandardHttp;
import com.justtyping.version.Screens;
import com.mojang.serialization.JavaOps;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;

/**
 * Connects the {@link DictionarySelection} to the game: the settings, the game's language, the spell
 * checker, toasts and the log.
 */
final class Languages {
	private static final String DICTIONARIES = "/assets/justtyping/dictionaries/";
	private static final String CATALOG = "/assets/justtyping/languages.txt";
	// A download gets this long to finish, however slowly the bytes arrive.
	private static final Duration DOWNLOAD_DEADLINE = Duration.ofMinutes(2);
	// Flags as private-use characters, with the default font for everything else; see tools/make_flags.py.
	// Read from its name, because the class for names is called something else in 1.21.10.
	private static final FontDescription FLAGS = FontDescription.CODEC.parse(JavaOps.INSTANCE, JustTyping.MOD_ID + ":flags").getOrThrow();
	private static final int GLOBE = 0xE2A4;

	private static LanguagePacks packs;
	private static DictionarySelection selection;

	private Languages() {
	}

	static void init(Path downloads) {
		List<LanguagePacks.Language> catalog = List.of();
		try (InputStream in = Languages.class.getResourceAsStream(CATALOG)) {
			if (in == null) {
				throw new IOException(CATALOG + " is missing");
			}
			catalog = LanguagePacks.readCatalog(in);
		} catch (IOException e) {
			JustTyping.LOGGER.error("Couldn't read the language catalog", e);
		}
		String version = FabricLoader.getInstance().getModContainer(JustTyping.MOD_ID)
			.map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("dev");
		String userAgent = "w0x7y/Just-Typing/" + version + " (https://github.com/w0x7y/Just-Typing)";
		// Packs installed as mods are on the classpath too, so they're found like the bundled lists.
		packs = new LanguagePacks(downloads, catalog, file -> Languages.class.getResourceAsStream(DICTIONARIES + file),
			new StandardHttp(userAgent, DOWNLOAD_DEADLINE));
		selection = new DictionarySelection(packs, Executors.newCachedThreadPool(task -> {
			Thread thread = new Thread(task, "Just Typing languages");
			thread.setDaemon(true);
			return thread;
		}), task -> Minecraft.getInstance().execute(task), new Reporter());
	}

	static LanguagePacks packs() {
		return packs;
	}

	/** Brings the dictionary in step with the settings and the game's language. Cheap; game thread. */
	static void refresh() {
		selection.update(JustTyping.settings().languages, gameLanguage());
	}

	/** The settings opened or were saved: uses their languages, downloading any that's missing, even after a failure. Game thread. */
	static void choose() {
		selection.choose(JustTyping.settings().languages, gameLanguage());
	}

	/**
	 * How a choice is named in the settings: its flag, the country in its code, and its name. The flag is a
	 * character rather than a sprite, because YACL draws option names from their plain text.
	 */
	static Component name(String code) {
		return flag(code).append(" ").append(label(code));
	}

	/** Its flag alone. Text added to it is in the flags' font too. */
	static MutableComponent flag(String code) {
		LanguagePacks.Language language = packs.language(code);
		String flag = code.equals(DictionarySelection.GAME_LANGUAGE) ? Character.toString(GLOBE) : language == null ? "" : language.flag();
		return Component.literal(flag).withStyle(style -> style.withFont(FLAGS));
	}

	/** Its name alone. */
	static Component label(String code) {
		LanguagePacks.Language language = packs.language(code);
		return code.equals(DictionarySelection.GAME_LANGUAGE) ? Component.translatable("justtyping.settings.language.game")
			: Component.literal(language == null ? code : language.name());
	}

	/** Whether a choice is on, and for a ticked pack how its download stands. */
	static Component status(String code, boolean on) {
		Component download = on ? download(code) : null;
		return download == null ? CommonComponents.optionStatus(on) : download;
	}

	/** How a pack's download stands, or null when there is nothing to download. */
	static Component download(String code) {
		LanguagePacks.Language language = packs.language(code);
		if (language == null || language.pack() == null) {
			return null;
		}
		String megabytes = String.format(Locale.ROOT, "%.1f", language.pack().size() / 1_000_000.0);
		return switch (selection.status(code)) {
			case INSTALLED -> null;
			case DOWNLOADING -> Component.translatable("justtyping.settings.language.downloading");
			case FAILED -> Component.translatable("justtyping.settings.language.failed", megabytes);
			case NOT_INSTALLED -> Component.translatable("justtyping.settings.language.download", megabytes);
		};
	}

	private static String gameLanguage() {
		return Minecraft.getInstance().getLanguageManager().getSelected();
	}

	/** Shows what the selection did. */
	private static final class Reporter implements DictionarySelection.Listener {
		private static final SystemToast.SystemToastId TOAST = new SystemToast.SystemToastId();

		@Override
		public void loaded(List<LanguageDictionary> dictionaries, long millis) {
			JustTyping.checker().setLanguages(dictionaries.stream().map(LanguageDictionary::words).toList());
			JustTyping.LOGGER.info("Loaded dictionaries in {} ms: {}", millis, dictionaries.stream()
				.map(dictionary -> dictionary.language() + " (" + dictionary.words().size() + " words)").toList());
		}

		@Override
		public void skipped(String language, IOException reason) {
			JustTyping.LOGGER.warn("Couldn't load the {} dictionary: {}", language, reason.toString());
		}

		@Override
		public void downloadStarted(LanguagePacks.Language language) {
			toast("justtyping.toast.downloading", language);
		}

		@Override
		public void downloaded(LanguagePacks.Language language) {
			toast("justtyping.toast.downloaded", language);
		}

		@Override
		public void downloadFailed(LanguagePacks.Language language, IOException failure) {
			JustTyping.LOGGER.warn("Couldn't download the {} language pack", language.code(), failure);
			toast("justtyping.toast.download_failed", language);
		}

		/** Shows a toast, replacing the mod's previous one if it's still up. */
		private static void toast(String key, LanguagePacks.Language language) {
			SystemToast.addOrUpdate(Screens.toasts(Minecraft.getInstance()), TOAST, Component.translatable("justtyping.name"),
				Component.translatable(key, language.name()));
		}
	}
}
