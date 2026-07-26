package fr.shuvly.core.paper.command.debug;

import fr.shuvly.core.common.account.Account;
import fr.shuvly.core.common.account.io.AccountProvider;
import fr.shuvly.core.common.command.AbstractCommand;
import fr.shuvly.core.common.constant.Regexes;
import fr.shuvly.core.common.exception.EntryNotFoundException;
import fr.shuvly.core.common.player.PlayerManager;
import fr.shuvly.core.paper.PCore;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class CommandAccountDump
    extends AbstractCommand
{

    private static final PCore CORE = PCore.getInstance();


    public CommandAccountDump()
    {
        super("core.debug.accountdump");
    }


    private void dumpAccount(CommandSender sender, Account account)
    {
        String output =
            "Account dump for UUID \"" + account.getUuid() + "\"\n" +
                "UUID: " + account.getUuid() + "\n" +
                "Username: " + account.getUsername() + "\n" +
                "Created at: " + account.getCreatedAt() + "\n" +
                "Last update: " + account.getLastUpdate() + "\n" +
                "Rank: " + account.getRank().getName() + " (" + account.getRank().getUuid() + ")\n";

        sender.sendMessage(Component.text(output));
    }

    @Override
    public void execute(
        @NotNull Player player,
        @NotNull Command command,
        @NotNull String label,
        @NotNull String[] args
    ) {
        if (args.length != 1) {
            player.sendMessage(
                Component.text("Wrong syntax")
                    .color(NamedTextColor.RED)
            );
            return;
        }

        final String targetUuid = args[0];

        if (!Regexes.matches(Regexes.UUID_REGEX, targetUuid)) {
            player.sendMessage(
                Component.text("Wrong UUID")
                    .color(NamedTextColor.RED)
            );
            return;
        }

        final PlayerManager targetPlayerManager =
            CORE.getPlayerManagersManager().getPlayerManager(targetUuid);

        if (targetPlayerManager != null) {
            player.sendMessage(Component.text("(From RAM)"));
            this.dumpAccount(player, targetPlayerManager.getAccount());
            return;
        }

        try {
            final Account account = new AccountProvider(CORE.getRedisAccess())
                .get(targetUuid);

            player.sendMessage(Component.text("(Directly from Redis)"));
            this.dumpAccount(player, account);
        }
        catch (EntryNotFoundException exception) {
            player.sendMessage(
                Component.text(exception.getMessage())
                    .color(NamedTextColor.RED)
            );
        }
    }

}
