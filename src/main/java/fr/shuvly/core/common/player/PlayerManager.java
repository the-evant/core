package fr.shuvly.core.common.player;

import fr.shuvly.core.common.account.Account;
import fr.shuvly.core.common.account.io.AccountProvider;
import fr.shuvly.core.common.account.io.AccountPublisher;
import fr.shuvly.core.common.data.redis.RedisAccess;
import fr.shuvly.core.common.exception.EntryNotFoundException;
import fr.shuvly.core.common.rank.Rank;
import fr.shuvly.core.common.rank.io.RankProvider;
import org.bukkit.entity.Player;

public class PlayerManager
{

    private final Player player;

    private Account account;

    /**
     * Creates a new PlayerManager for a player.
     *
     * @param   player  Associated player
     */
    public PlayerManager(
        Player player,
        RedisAccess redisAccess
    )
    {
        this.player = player;
        this.setPlayerAccount(player.getUniqueId().toString(), player.getName(), redisAccess);
    }


    /**
     * Fetches the account of the player from the Redis database
     * then stores it in this class.
     *
     * @param   redisAccess     Redis access
     */
    private void setPlayerAccount(
        String playerUuid,
        String playerName,
        RedisAccess redisAccess
    )
    {
        try {
            /* Try to fetch the account from the Redis database or the API. */
            this.account = new AccountProvider(redisAccess)
                .get(playerUuid);

            /* If player has changed his name, push the new one to the Redis database. */
            if (!this.account.getUsername().equals(playerName)) {
                this.account.setUsername(playerName);
                new AccountPublisher(redisAccess).push(playerName, playerUuid, this.account);
            }
        }
        catch (EntryNotFoundException exception) {
            /* If account does not exist, create it. */
            this.account = new Account(playerUuid)
                .setUsername(playerName);

            this.account.pushData(redisAccess);
        }

        /* Update primitive data. */
        this.fetchPlayerRank(redisAccess);
    }

    /**
     * At the very first state of a Rank, right after its creation,
     * only its UUID is stored in it.
     * <p>
     * What we're doing here is basically fetch the rank from the
     * Redis database and put it in the account, so that the
     * entire rank is stored, and we can access everything.
     *
     * @param   redisAccess     Redis access
     */
    public void fetchPlayerRank(RedisAccess redisAccess)
    {
        try {
            final Rank rank = new RankProvider(redisAccess)
                .get(this.account.getRank().getUuid());

            this.account.setRank(rank);
        }
        catch (EntryNotFoundException exception) {
            // TODO: Should NEVER happen but yeah log just in case
        }
    }

    /**
     * Fetches the fresh new account data from the
     * Redis database and then store it in RAM.
     *
     * @param   redisAccess     Redis access
     */
    public void refreshData(RedisAccess redisAccess)
    {
        try {
            final Account fetchedAccount = new AccountProvider(redisAccess)
                .get(this.account.getUuid());

            this.setAccount(fetchedAccount);
        }
        catch (EntryNotFoundException exception) {
            // TODO: Log?
        }
    }

    /**
     * Sends the player to a given server.
     *
     * @param   serverName  Server to connect to's name
     */
    public void sendToServer(String serverName)
    {
        // VCore.getInstance().getMessenger().sendPluginMessage(player, "Connect", serverName);
    }


    public Player getPlayer() { return this.player; }
    public Account getAccount() { return this.account; }

    public PlayerManager setAccount(Account account)
    {
        this.account = account;
        return this;
    }

}
