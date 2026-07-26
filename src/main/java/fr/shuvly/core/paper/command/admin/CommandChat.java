package fr.shuvly.core.paper.command.admin;

import fr.shuvly.core.common.command.AbstractCommand;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class CommandChat
    extends AbstractCommand
{

    public CommandChat()
    {
        super("admin.chat");
    }


    @Override
    public void execute(
        @NotNull Player player,
        @NotNull Command command,
        @NotNull String label,
        @NotNull String[] args
    )
    {
        if (args.length < 2) {
            player.sendMessage(
                Component.text("Wrong syntax. Usage: /chat <target> <message>.")
                    .color(NamedTextColor.RED)
            );
            return;
        }

        final String targetName  = args[0];
        final Player target = Bukkit.getPlayer(targetName);

        if (target == null) {
            player.sendMessage(
                Component.text("Player not found.")
                    .color(NamedTextColor.RED)
            );
            return;
        }

        StringBuilder message = new StringBuilder();
        for (int i = 1; i < args.length; i++) {
            message.append(args[i]).append(" ");
        }

        target.chat(message.toString());
    }

}
