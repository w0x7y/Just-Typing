package com.justconfig;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/** Signatures of the real class in Just Config 0.5.0. Only for the compiler, so nothing here runs. */
public final class Page {
	public Page onOff(Supplier<Boolean> get, Consumer<Boolean> set) {
		throw new AssertionError();
	}

	public Page category(String key) {
		throw new AssertionError();
	}

	public Page preview(JustConfig.Content preview) {
		throw new AssertionError();
	}

	public Page toggle(String key, boolean start, Supplier<Boolean> get, Consumer<Boolean> set) {
		throw new AssertionError();
	}

	public Page name(String id, Component name) {
		throw new AssertionError();
	}

	public Page about(Supplier<Component> about) {
		throw new AssertionError();
	}

	public Page locked(Supplier<Component> reason) {
		throw new AssertionError();
	}

	public Page gap() {
		throw new AssertionError();
	}

	public Page shortcut(String key, Function<String, Component> label, Function<KeyEvent, String> read, String start, Supplier<String> get,
			Consumer<String> set) {
		throw new AssertionError();
	}

	public Page words(String key, Supplier<List<String>> get, Consumer<List<String>> set) {
		throw new AssertionError();
	}
}
