package fr.shuvly.core.paper.listener;

import fr.shuvly.core.common.tablist.AbstractTablistManager;
import fr.shuvly.core.paper.PCore;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.logging.Logger;

public class ListenerQuit
    implements Listener
{

    private static final PCore CORE = PCore.getInstance();
    private static final Logger LOGGER = CORE.getLogger();


    /**
     * Called when a player quits a server.
     */
    @EventHandler
    public void onQuit(PlayerQuitEvent event)
    {
        final Player player = event.getPlayer();
        final AbstractTablistManager tablistManager = CORE.getTablistManager();

        LOGGER.info("\"" + player.getName() + "\" logged out, launching logout sequence...");

        /* Push RAM-stored data to the Redis database, and then free the RAM. */
        CORE.getPlayerManagersManager()
            .removePlayerManager(player.getUniqueId().toString())
            .getAccount()
            .pushData(CORE.getRedisAccess());

        if (tablistManager != null) {
            tablistManager.removePlayer(player);
        }

        LOGGER.info("Logout sequence successfully executed for \"" + player.getName() + "\".");
    }

}
