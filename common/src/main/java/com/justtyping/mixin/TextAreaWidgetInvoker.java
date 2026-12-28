package com.justtyping.mixin;

import net.minecraft.client.gui.components.AbstractTextAreaWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractTextAreaWidget.class)
public interface TextAreaWidgetInvoker {
	@Invoker("getInnerLeft")
	int justtyping$innerLeft();

	@Invoker("getInnerTop")
	int justtyping$innerTop();
}
