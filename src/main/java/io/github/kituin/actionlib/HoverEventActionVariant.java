package io.github.kituin.actionlib;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.HoverEvent;

/**
 * Description of a dynamically registered {@link HoverEvent.Action} variant.
 *
 * @param internalName enum constant name used by {@link Enum#valueOf(Class, String)}
 * @param name serialized hover action name
 * @param parsable whether the action may be decoded from server-provided text
 * @param codec codec for the concrete hover event payload
 */
public record HoverEventActionVariant(
        String internalName,
        String name,
        boolean parsable,
        MapCodec<? extends HoverEvent> codec
) {
}
