package fr.shuvly.core.common.sidebar;

import org.bukkit.entity.Player;

import java.util.List;

/**
 * Interface for classes providing sidebar data for a specific player.
 */
public interface SidebarProvider
{

    /**
     * The title of the scoreboard.
     */
    String getTitle(Player player);

    /**
     * The lines of the scoreboard, from top to bottom.
     * Return an empty list if the board should be hidden.
     */
    List<String> getLines(Player player);

}
