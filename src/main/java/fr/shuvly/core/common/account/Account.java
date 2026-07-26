package fr.shuvly.core.common.account;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonSetter;
import fr.shuvly.core.common.account.io.AccountProvider;
import fr.shuvly.core.common.account.io.AccountPublisher;
import fr.shuvly.core.common.constant.Constants;
import fr.shuvly.core.common.data.redis.RedisAccess;
import fr.shuvly.core.common.rank.Rank;

import java.sql.Timestamp;

public class Account
{

    private final String uuid;
    private String username;

    private Timestamp createdAt;
    private Timestamp lastUpdate;

    private Rank rank;


    /**
     * Creates an empty account.
     *
     * @apiNote Solely used for Redis stuff. Not for public use!
     */
    public Account()
    {
        this("");
    }

    /**
     * Creates a new Account.
     * <p>
     * To set the values inside, please use the setters.
     *
     * @param   uuid    Account's UUID
     * @apiNote Should never be instantiated anywhere other than in {@link AccountProvider}.
     */
    public Account(String uuid)
    {
        final Timestamp now = new Timestamp(System.currentTimeMillis());

        this.uuid = uuid;

        this.setUsername("")
            .setCreatedAt(now)
            .setLastUpdate(now)
            .setRank(Constants.DEFAULT_RANK_UUID);
    }


    /**
     * Pushes player's account data to the Redis database.
     *
     * @param   redisAccess     Redis access
     */
    public void pushData(RedisAccess redisAccess)
    {
        /* Updating account's last update timestamp. */
        this.setLastUpdate(new Timestamp(System.currentTimeMillis()));

        new AccountPublisher(redisAccess)
            .push(this.getUsername(), this.getUuid(), this);
    }


    public String getUuid() {return this.uuid; }
    public String getUsername() { return this.username; }
    public Timestamp getCreatedAt() { return this.createdAt; }
    public Timestamp getLastUpdate() { return this.lastUpdate; }

    /**
     * @return  Account's rank's UUID
     * @apiNote Solely used for Redis access. If you're not, please use {@link Rank#getUuid()}.
     */
    @JsonGetter("rank")
    public String getRankUuid()
    {
        return this.rank.getUuid();
    }



    public Rank getRank() { return this.rank; }

    public Account setUsername(String username)
    {
        this.username = username;
        return this;
    }

    public Account setCreatedAt(Timestamp createdAt)
    {
        this.createdAt = createdAt;
        return this;
    }

    public Account setLastUpdate(Timestamp lastUpdate)
    {
        this.lastUpdate = lastUpdate;
        return this;
    }

    public Account setRank(Rank rank)
    {
        this.rank = rank;
        return this;
    }

    /**
     * @param   rankUuid    New rank's UUID
     * @return  Itself
     * @apiNote Solely used for Redis access. If you're not, please use {@link Account#setRank(Rank)}.
     */
    @JsonSetter("rank")
    public Account setRank(String rankUuid)
    {
        this.rank = new Rank(rankUuid);
        return this;
    }

}
