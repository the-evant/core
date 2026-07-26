package fr.shuvly.core.paper.command.debug;

import fr.shuvly.core.common.account.Account;
import fr.shuvly.core.common.account.io.AccountProvider;
import fr.shuvly.core.common.command.AbstractCommand;
import fr.shuvly.core.common.constant.Regexes;
import fr.shuvly.core.common.exception.EntryNotFoundException;
import fr.shuvly.core.common.player.PlayerManager;
import fr.shuvly.core.common.rank.Rank;
import fr.shuvly.core.common.rank.io.RankProvider;
import fr.shuvly.core.common.tablist.AbstractTablistManager;
import fr.shuvly.core.paper.PCore;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class CommandRankSet
    extends AbstractCommand
{

    private static final PCore CORE = PCore.getInstance();


    public CommandRankSet()
    {
        super("core.debug.rank.set");
    }


    @Override
    public void execute(
        @NotNull Player player,
        @NotNull Command command,
        @NotNull String label,
        @NotNull String[] args
    )
    {
        if (args.length != 2) {
            player.sendMessage(
                Component.text("Wrong syntax")
                    .color(NamedTextColor.RED)
            );
            return;
        }

        final String targetName = args[0];
        final String rankUuid = args[1];

        if (!Regexes.matches(Regexes.USERNAME_REGEX, targetName)) {
            player.sendMessage(
                Component.text("Wrong UUID")
                    .color(NamedTextColor.RED)
            );
            return;
        }

        if (!Regexes.matches(Regexes.UUID_REGEX, rankUuid)) {
            player.sendMessage(
                Component.text("Wrong UUID")
                    .color(NamedTextColor.RED)
            );
            return;
        }

        final Account targetAccount;
        final Player target = Bukkit.getPlayerExact(targetName);

        if (target == null) { // if offline, manipulate redis cache directly
            try {
                final AccountProvider accountProvider = new AccountProvider(CORE.getRedisAccess());
                targetAccount = accountProvider.get(accountProvider.getUuidFromUsername(targetName));
            }
            catch (EntryNotFoundException exception) {
                player.sendMessage(
                    Component.text("This player doesn't exist or never connected to this server.")
                        .color(NamedTextColor.RED)
                );
                return;
            }
        } else { // otherwise u can directly edit the account lol
            targetAccount = CORE.getPlayerManagersManager().getPlayerManager(target).getAccount();
        }

        final RankProvider rankProvider = new RankProvider(CORE.getRedisAccess());
        final List<Rank> ranks = rankProvider.getRanks();

        final boolean rankExists = ranks.stream().anyMatch(r -> r.getUuid().equals(rankUuid));
        if (!rankExists) {
            player.sendMessage(
                Component.text("This rank doesn't exist.")
                    .color(NamedTextColor.RED)
            );
            return;
        }

        targetAccount.setRank(rankUuid);

        if (target != null) {
            final PlayerManager playerManager = CORE.getPlayerManagersManager().getPlayerManager(target);
            playerManager.fetchPlayerRank(CORE.getRedisAccess());
        }

        targetAccount.pushData(CORE.getRedisAccess());

        if (target != null) {
            final AbstractTablistManager tablistManager = CORE.getTablistManager();
            if (tablistManager != null) {
                tablistManager.updatePlayer(target);
            }
        }

        player.sendMessage(
            Component.text("Successfully updated rank for " + targetName + ".")
                .color(NamedTextColor.GREEN)
        );
    }

}
