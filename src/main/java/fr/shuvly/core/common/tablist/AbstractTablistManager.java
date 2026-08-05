package fr.shuvly.core.common.tablist;

import fr.shuvly.core.common.rank.Rank;
import fr.shuvly.core.paper.PCore;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import static fr.shuvly.core.common.constant.TextParser.parse;

public abstract class AbstractTablistManager
{

    private static final PCore core = PCore.getInstance();

    protected final Scoreboard scoreboard;


    public AbstractTablistManager()
    {
        this.scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
    }


    protected abstract int getSortPower(Player player, Rank playerRank);
    protected abstract String getTablistNameFormat(Player player, Rank playerRank);
    protected abstract String getNametagPrefixFormat(Player player, Rank playerRank);
    protected abstract String getHeader(Player player, Rank playerRank);
    protected abstract String getFooter(Player player, Rank playerRank);


    /**
     * Completely updates a player's tablist (Name, Sorting, Header, and Footer).
     * Call this on PlayerJoinEvent or when a player's rank changes.
     */
    public void updatePlayer(Player player)
    {
        if (!player.isOnline()) {
            return;
        }

        final Component nameFormat = parse(getTablistNameFormat(player, getPlayerRank(player)));

        player.playerListName(nameFormat);
        updateSorting(player);
        updateHeaderFooter(player);
    }

    /**
     * Updates only the header and footer.
     */
    public void updateHeaderFooter(Player player)
    {
        final Rank rank = getPlayerRank(player);
        final Component header = parse(getHeader(player, rank));
        final Component footer = parse(getFooter(player, rank));

        player.sendPlayerListHeaderAndFooter(header, footer);
    }

    /**
     * Updates all online players' tablist.
     */
    public void updateAllOnlinePlayers()
    {
        for (Player player : Bukkit.getOnlinePlayers()) {
            updatePlayer(player);
        }
    }


    /**
     * Handles the alphabetical scoreboard team sorting trick.
     */
    protected void updateSorting(Player player)
    {
        final Rank rank = getPlayerRank(player);
        int power = getSortPower(player, rank);
        int weight = Math.max(0, 9999 - power); // lower weight = higher place in scoreboard

        String rankName = rank.getName();
        if (rankName == null || rankName.isEmpty()) {
            rankName = "default";
        }

        String teamName = String.format("%04d_%s_tabSort", weight, rankName);

        Team team = scoreboard.getTeam(teamName);

        if (team == null) {
            team = scoreboard.registerNewTeam(teamName);
        }

        team.prefix(parse(getNametagPrefixFormat(player, rank)));
        team.addEntry(player.getName());
    }


    /**
     * Cleans up the sorting team when a player leaves.
     *
     * @param   player  Player to remove
     * @apiNote Call this in your sub-plugin's PlayerQuitEvent.
     */
    public void removePlayer(Player player)
    {
        Team team = scoreboard.getEntryTeam(player.getName());

        if (team != null && team.getName().endsWith("_tabSort")) {
            team.removeEntry(player.getName());
        }
    }

    private Rank getPlayerRank(Player player)
    {
        return core.getPlayerManagersManager().getPlayerManager(player).getAccount().getRank();
    }

}
