package fr.shuvly.core.common.rank.io;

import fr.shuvly.core.common.constant.Constants;
import fr.shuvly.core.common.data.io.AbstractProvider;
import fr.shuvly.core.common.data.redis.RedisAccess;
import fr.shuvly.core.common.rank.Rank;
import org.redisson.api.options.KeysScanOptions;

import java.util.ArrayList;
import java.util.List;

public class RankProvider
    extends AbstractProvider<Rank>
{

    public RankProvider(RedisAccess redisAccess)
    {
        super(redisAccess, Constants.RANK_PREFIX_KEY);
    }

    public List<Rank> getRanks()
    {
        final List<Rank> ranks = new ArrayList<>();
        final Iterable<String> keys = super.getRedissonClient().getKeys()
            .getKeys(KeysScanOptions.defaults().pattern(Constants.RANK_PREFIX_KEY + "*"));

        for (String key : keys) {
            ranks.add(super.getRedissonClient().<Rank>getBucket(key).get());
        }

        return ranks;
    }

}
