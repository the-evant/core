package fr.shuvly.core.paper.command.debug;

import fr.shuvly.core.common.command.AbstractCommand;
import fr.shuvly.core.common.constant.Constants;
import fr.shuvly.core.common.data.io.AbstractPublisher;
import fr.shuvly.core.common.data.redis.RedisAccess;
import fr.shuvly.core.common.rank.Rank;
import fr.shuvly.core.paper.PCore;
import org.bukkit.command.Command;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

public class CommandRankPush
    extends AbstractCommand
{

    private static class RankPublisher
        extends AbstractPublisher<Rank>
    {

        public RankPublisher(RedisAccess redisAccess)
        {
            super(redisAccess, Constants.RANK_PREFIX_KEY);
        }

    }

    private static final PCore CORE = PCore.getInstance();


    public CommandRankPush()
    {
        super("core.debug.rank.push");
    }


    @Override
    public void execute(
        @NotNull Player player,
        @NotNull Command command,
        @NotNull String label,
        @NotNull String[] args
    )
    {
        final List<Rank> ranksToPush = Arrays.asList(
            new Rank(
                "d473626a-29f1-423e-a9ed-ce26cbf26213",
                "unverified",
                "<dark_gray>Unverified</dark_gray>",
                "<dark_gray>U</dark_gray>",
                "<dark_gray>",
                Set.of()
            )
        );

        final RankPublisher rankPublisher = new RankPublisher(CORE.getRedisAccess());

        for (Rank rank : ranksToPush) {
            rankPublisher.push(rank.getUuid(), rank);
        }

        player.sendMessage(ranksToPush.size() + " ranks pushed to Redis.");
    }

}
