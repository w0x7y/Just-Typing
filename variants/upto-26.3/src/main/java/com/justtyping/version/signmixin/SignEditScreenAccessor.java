package com.justtyping.version.signmixin;

import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractSignEditScreen.class)
public interface SignEditScreenAccessor {
	@Accessor("sign")
	SignBlockEntity justtyping$sign();

	@Accessor("messages")
	String[] justtyping$messages();

	@Accessor("line")
	int justtyping$line();

	@Accessor("signField")
	TextFieldHelper justtyping$signField();

	@Invoker("getSignYOffset")
	float justtyping$signYOffset();
}
