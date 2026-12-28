package com.justtyping.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EditBox.class)
public interface EditBoxAccessor {
	@Accessor("font")
	Font justtyping$font();

	@Accessor("displayPos")
	int justtyping$displayPos();

	@Accessor("highlightPos")
	int justtyping$highlightPos();

	@Accessor("textX")
	int justtyping$textX();

	@Accessor("textY")
	int justtyping$textY();
}
