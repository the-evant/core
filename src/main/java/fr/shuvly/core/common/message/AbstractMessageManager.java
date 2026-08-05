package fr.shuvly.core.common.message;

import fr.shuvly.core.common.rank.Rank;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractMessageManager
{

    /**
     * Gets the join message format for a player.
     * Returning null will result in no join message being broadcast.
     *
     * @param   player      The player joining
     * @param   playerRank  The player's rank
     * @return  The MiniMessage formatted string, or null
     */
    @Nullable
    public abstract String getJoinMessage(@NotNull Player player, @NotNull Rank playerRank);

    /**
     * Gets the quit message format for a player.
     * Returning null will result in no quit message being broadcast.
     *
     * @param   player      The player quitting
     * @param   playerRank  The player's rank
     * @return  The MiniMessage formatted string, or null
     */
    @Nullable
    public abstract String getQuitMessage(@NotNull Player player, @NotNull Rank playerRank);

    /**
     * Gets the fully formatted chat message for a player.
     *
     * @param   player      The player sending the message
     * @param   playerRank  The player's rank
     * @param   message     The original message content as a Component
     * @return  The formatted Component to broadcast
     */
    @NotNull
    public abstract Component getChatFormat(@NotNull Player player, @NotNull Rank playerRank, @NotNull Component message);

}
