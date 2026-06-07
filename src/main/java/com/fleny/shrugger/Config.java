package com.fleny.shrugger;

import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

// An example config class. This is not required, but it's a good idea to have one to keep your config organized.
// Demonstrates how to use Neo's config APIs
public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final DeferredRegister<ArgumentTypeInfo<?, ?>> ARGUMENT_TYPES = DeferredRegister.create(Registries.COMMAND_ARGUMENT_TYPE, "shrugger");

    public static final DeferredHolder<ArgumentTypeInfo<?, ?>, SingletonArgumentInfo<MessageArgument>> MESSAGE_ARGUMENT = ARGUMENT_TYPES
        .register("message_argument", () -> SingletonArgumentInfo.contextFree(MessageArgument::new));

    static final ModConfigSpec SPEC = BUILDER.build();
}
