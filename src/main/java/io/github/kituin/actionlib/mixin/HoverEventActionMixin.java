package io.github.kituin.actionlib.mixin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import io.github.kituin.actionlib.ActionLib;
import io.github.kituin.actionlib.HoverEventActionVariant;
import io.github.kituin.actionlib.IActionRegisterApi;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.util.StringRepresentable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static io.github.kituin.actionlib.ActionLib.MOD_ID;

/**
 * Extends Minecraft's hover action enum with variants supplied through the
 * {@code actionlib} Fabric entrypoint.
 */
@Mixin(HoverEvent.Action.class)
public abstract class HoverEventActionMixin {
    @Shadow
    @Final
    @Mutable
    private static HoverEvent.Action[] $VALUES;

    @Shadow
    @Final
    @Mutable
    public static Codec<HoverEvent.Action> UNSAFE_CODEC;

    @Shadow
    @Final
    @Mutable
    public static Codec<HoverEvent.Action> CODEC;

    @Invoker("<init>")
    public static HoverEvent.Action actionlib$invokeInit(
            String internalName,
            int ordinal,
            String name,
            boolean parsable,
            MapCodec<? extends HoverEvent> codec
    ) {
        throw new AssertionError();
    }

    @Invoker("filterForSerialization")
    public static DataResult<HoverEvent.Action> actionlib$invokeFilterForSerialization(HoverEvent.Action action) {
        throw new AssertionError();
    }

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void actionlib$registerHoverEvents(CallbackInfo ci) {
        actionlib$registerAll();
        ActionLib.LOGGER.info("Register All HoverEvent Counts: {}", HoverEvent.Action.values().length);
    }

    @Unique
    private static HoverEvent.Action actionlib$addVariant(
            String internalName,
            String name,
            boolean parsable,
            MapCodec<? extends HoverEvent> codec
    ) {
        List<HoverEvent.Action> actions = new ArrayList<>(Arrays.asList($VALUES));
        HoverEvent.Action action = actionlib$invokeInit(internalName, actions.size(), name, parsable, codec);
        actions.add(action);
        $VALUES = actions.toArray(HoverEvent.Action[]::new);
        UNSAFE_CODEC = StringRepresentable.fromValues(() -> $VALUES);
        CODEC = UNSAFE_CODEC.validate(HoverEventActionMixin::actionlib$invokeFilterForSerialization);
        return action;
    }

    @Unique
    private static void actionlib$registerAll() {
        FabricLoader.getInstance().getEntrypointContainers(MOD_ID, IActionRegisterApi.class).forEach(entrypoint -> {
            ModMetadata metadata = entrypoint.getProvider().getMetadata();
            String modId = metadata.getId();
            try {
                IActionRegisterApi api = entrypoint.getEntrypoint();
                List<HoverEventActionVariant> variants = api.registerHoverEventAction();
                for (HoverEventActionVariant variant : variants) {
                    actionlib$addVariant(
                            variant.internalName(),
                            variant.name(),
                            variant.parsable(),
                            variant.codec()
                    );
                    ActionLib.LOGGER.info("Mod {} Add {} New HoverEvent", modId, variant.internalName());
                }
            } catch (Throwable throwable) {
                ActionLib.LOGGER.error(
                        "Mod {} provides a broken implementation of ActionRegisterApi",
                        modId,
                        throwable
                );
            }
        });
    }
}
