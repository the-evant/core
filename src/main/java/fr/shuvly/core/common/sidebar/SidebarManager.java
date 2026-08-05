package fr.shuvly.core.common.sidebar;

import fr.mrmicky.fastboard.adventure.FastBoard;
import fr.shuvly.core.common.constant.TextParser;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static fr.shuvly.core.common.constant.TextParser.parse;

public class SidebarManager
{

    private final Map<UUID, FastBoard> boards = new ConcurrentHashMap<>();

    private final Plugin plugin;
    private final SidebarProvider provider;
    private BukkitRunnable updateTask;


    public SidebarManager(Plugin plugin, SidebarProvider provider)
    {
        this.plugin = plugin;
        this.provider = provider;
    }


    public void startTracking(Player player)
    {
        final FastBoard board = new FastBoard(player);
//        board.updateScoreNumberFormat(NumberFormat.blank());

        this.boards.put(player.getUniqueId(), board);
    }

    public void stopTracking(UUID playerUuid)
    {
        final FastBoard board = this.boards.remove(playerUuid);

        if (board != null) {
            board.delete();
        }
    }

    public void startTicking(long periodTicks)
    {
        if (this.updateTask != null) {
            return;
        }

        this.updateTask = new BukkitRunnable() {
            @Override
            public void run()
            {
                for (Map.Entry<UUID, FastBoard> entry : boards.entrySet()) {
                    final Player player = Bukkit.getPlayer(entry.getKey());
                    final UUID playerUuid = entry.getKey();

                    if (player == null || !player.isOnline()) {
                        stopTracking(playerUuid);
                        continue;
                    }

                    final FastBoard board = entry.getValue();

                    board.updateTitle(parse(provider.getTitle(player)));
                    board.updateLines(provider.getLines(player).stream().map(TextParser::parse).toList());
                }
            }
        };

        this.updateTask.runTaskTimerAsynchronously(this.plugin, 0L, periodTicks);
    }

    public void stopTicking()
    {
        if (this.updateTask != null) {
            this.updateTask.cancel();
            this.updateTask = null;
        }

        this.boards.values().forEach(FastBoard::delete);
        this.boards.clear();
    }

}