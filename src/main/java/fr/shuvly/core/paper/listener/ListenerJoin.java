package fr.shuvly.core.paper.listener;

import fr.shuvly.core.common.constant.Constants;
import fr.shuvly.core.common.player.PlayerManager;
import fr.shuvly.core.common.sidebar.SidebarManager;
import fr.shuvly.core.common.tablist.AbstractTablistManager;
import fr.shuvly.core.paper.PCore;
import fr.shuvly.core.common.message.AbstractMessageManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

import static fr.shuvly.core.common.constant.TextParser.parse;

public class ListenerJoin
    implements Listener
{

    private static final PCore CORE = PCore.getInstance();
    private static final Logger LOGGER = CORE.getLogger();


    private void assignRank(Player player, PlayerManager playerManager)
    {
        final Map<String, String> playerRanks = new HashMap<>();

        playerRanks.put("c2e540d7-5720-410b-a279-2a89f5e00b4b", "46fc28d9-5f0d-4397-a55c-079c50448dce");
        playerRanks.put("e89f35c0-6c37-4352-b7b3-64667939dbfe", "355feadb-60d5-4f81-b3b9-18119f1ea6f1");
        playerRanks.put("b436e350-0bd3-408c-9d23-cf6b3cc8bf37", "e6a9da6d-f915-4ea2-b23a-c7206f4aefd7");
        playerRanks.put("dcbaa0bc-e6dc-47ce-843b-2bca48596f04", "1f4d349a-96dc-491c-8698-9f530eead05d");
        playerRanks.put("9b1155ce-fc55-4b33-abcf-7ef5a805c1fb", "6cce36be-a5c4-4d97-bf97-31a854092e49");
        playerRanks.put("23a6ec89-800e-4506-bbe7-015868f92233", "8428ac13-a751-402c-8c40-2498ad072f25");
        playerRanks.put("5478f910-c274-4557-addd-43b47e67614d", "4e8e171c-1777-489d-8096-60d5995c070e");
        playerRanks.put("d3b6f712-7111-43fa-bb87-6716155d715b", "b3637915-caa2-4e58-a952-163b0abdcc71");

        playerManager.getAccount()
            .setRank(playerRanks.getOrDefault(player.getUniqueId().toString(), Constants.DEFAULT_RANK_UUID));
        playerManager.fetchPlayerRank(CORE.getRedisAccess());
        playerManager.getAccount().pushData(CORE.getRedisAccess());
    }

    /**
     * Called when a player joins a server.
     */
    @EventHandler
    public void onJoin(PlayerJoinEvent event)
    {
        final Player player = event.getPlayer();
        final AbstractTablistManager tablistManager = CORE.getTablistManager();
        final AbstractMessageManager messageManager = CORE.getMessageManager();
        final SidebarManager sidebarManager = CORE.getSidebarManager();

        LOGGER.info("\"" + player.getName() + "\" logged in, launching login sequence...");

        /* Create a player manager for the player (so, pull the data from Redis) and put it in the Map. */
        final PlayerManager playerManager = CORE.getPlayerManagersManager().createPlayerManager(player, CORE.getRedisAccess());

        if (playerManager.getAccount().getRank().getUuid().equals(Constants.DEFAULT_RANK_UUID)) {
            assignRank(player, playerManager);
        }

        if (tablistManager != null) {
            tablistManager.updateAllOnlinePlayers();
        }

        if (messageManager != null) {
            final String joinMessage = messageManager.getJoinMessage(player, playerManager.getAccount().getRank());

            if (joinMessage == null) {
                event.joinMessage(null);
            } else {
                event.joinMessage(parse(joinMessage));
            }
        }

        if (sidebarManager != null) {
            sidebarManager.startTracking(player);
        }

        LOGGER.info("Login sequence successfully executed for \"" + player.getName() + "\".");
    }

}
