package fr.shuvly.core.paper.listener;

import fr.shuvly.core.common.sidebar.SidebarManager;
import fr.shuvly.core.common.tablist.AbstractTablistManager;
import fr.shuvly.core.common.message.AbstractMessageManager;
import fr.shuvly.core.common.player.PlayerManager;
import fr.shuvly.core.paper.PCore;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.logging.Logger;

import static fr.shuvly.core.common.constant.TextParser.parse;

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
        final AbstractMessageManager messageManager = CORE.getMessageManager();
        final SidebarManager sidebarManager = CORE.getSidebarManager();

        LOGGER.info("\"" + player.getName() + "\" logged out, launching logout sequence...");

        /* Push RAM-stored data to the Redis database, and then free the RAM. */
        PlayerManager playerManager = CORE.getPlayerManagersManager().getPlayerManager(player);

        if (messageManager != null) {
            final String quitMessage = messageManager.getQuitMessage(player, playerManager.getAccount().getRank());

            if (quitMessage == null) {
                event.quitMessage(null);
            } else {
                event.quitMessage(parse(quitMessage));
            }
        }

        CORE.getPlayerManagersManager()
            .removePlayerManager(player.getUniqueId().toString())
            .getAccount()
            .pushData(CORE.getRedisAccess());

        if (tablistManager != null) {
            tablistManager.removePlayer(player);
        }

        if (sidebarManager != null) {
            sidebarManager.stopTracking(player.getUniqueId());
        }

        LOGGER.info("Logout sequence successfully executed for \"" + player.getName() + "\".");
    }

}
