package fr.shuvly.core.common.constant;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;

public final class TextParser
{

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();


    /**
     * Parses a MiniMessage formatted string into an Adventure Component.
     *
     * @param   text    The MiniMessage string to parse
     * @return  The parsed Component
     */
    public static Component parse(String text)
    {
        if (text == null || text.isEmpty()) {
            return Component.empty();
        }

        return MINI_MESSAGE.deserialize(text);
    }

}
