package fr.shuvly.core.paper.listener;

import fr.shuvly.core.common.message.AbstractMessageManager;
import fr.shuvly.core.common.player.PlayerManager;
import fr.shuvly.core.paper.PCore;
import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class ListenerChat
    implements Listener
{

    private static final PCore CORE = PCore.getInstance();

    /**
     * Called when a player sends a chat message.
     */
    @EventHandler
    public void onChat(AsyncChatEvent event)
    {
        final AbstractMessageManager messageManager = CORE.getMessageManager();

        if (messageManager == null) {
            return;
        }

        final Player player = event.getPlayer();
        final PlayerManager playerManager = CORE.getPlayerManagersManager().getPlayerManager(player);

        if (playerManager == null || playerManager.getAccount() == null) {
            return;
        }

        event.renderer((source, sourceDisplayName, message, viewer) ->
            messageManager.getChatFormat(player, playerManager.getAccount().getRank(), message)
        );
    }

}
