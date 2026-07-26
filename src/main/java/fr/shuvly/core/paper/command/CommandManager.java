package fr.shuvly.core.paper.command;

import fr.shuvly.core.common.command.AbstractCommandManager;
import fr.shuvly.core.paper.command.admin.CommandChat;
import fr.shuvly.core.paper.command.debug.CommandAccountDump;
import fr.shuvly.core.paper.command.debug.CommandRankPush;
import fr.shuvly.core.paper.command.debug.CommandRankSet;
import org.bukkit.plugin.PluginManager;

public class CommandManager
    extends AbstractCommandManager
{

    public CommandManager(PluginManager pluginManager)
    {
        super(pluginManager);
    }


    @Override
    protected void registerCommands(PluginManager pluginManager)
    {
        super.registerCommand("accountdump", CommandAccountDump.class);
        super.registerCommand("rankpush", CommandRankPush.class);
        super.registerCommand("rankset", CommandRankSet.class);

        super.registerCommand("chat", CommandChat.class);
    }

}
