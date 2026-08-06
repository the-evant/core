package fr.shuvly.core.paper;

import fr.shuvly.core.common.data.redis.RedisAccess;
import fr.shuvly.core.common.data.redis.RedisConfiguration;
import fr.shuvly.core.common.data.redis.RedisCredentials;
import fr.shuvly.core.common.player.PlayerManagersManager;
import fr.shuvly.core.common.sidebar.SidebarManager;
import fr.shuvly.core.common.sidebar.SidebarProvider;
import fr.shuvly.core.common.tablist.AbstractTablistManager;
import fr.shuvly.core.paper.command.CommandManager;
import fr.shuvly.core.paper.listener.ListenerJoin;
import fr.shuvly.core.paper.listener.ListenerQuit;
import fr.shuvly.core.paper.listener.ListenerChat;
import fr.shuvly.core.common.message.AbstractMessageManager;
import io.github.cdimascio.dotenv.Dotenv;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Logger;

public final class PCore
    extends JavaPlugin
{

    private static PCore instance;

    private Logger logger;

    private RedisAccess redisAccess;
    private PlayerManagersManager playerManagersManager;

    private AbstractTablistManager tablistManager;
    private AbstractMessageManager messageManager;
    private SidebarManager sidebarManager;


    @Override
    public void onEnable()
    {
        instance = this;
        logger = getLogger();

        this.initializeRedisAccess();
        this.initializeManagers();
        this.registerListeners();
    }

    @Override
    public void onDisable()
    {
        for (Player player: this.getServer().getOnlinePlayers()) {
            player.kick(Component.text("Nous revenons dans quelques minutes..."));
        }

        this.redisAccess.close();
        // ...
    }

    /**
     * Initializes Redis access.
     */
    private void initializeRedisAccess()
    {
        logger.info("Initializing Redis access...");

        final Dotenv env = Dotenv.load();

        this.redisAccess = new RedisAccess(
            new RedisCredentials(
                env.get("REDIS_HOST"),
                env.get("REDIS_PORT"),
                env.get("REDIS_PASSWORD")
            ),
            new RedisConfiguration()
        );

        logger.info("Redis access successfully initialized.");
    }

    private void initializeManagers() {
        logger.info("Initializing Managers...");

        this.playerManagersManager = new PlayerManagersManager();
        new CommandManager(this.getServer().getPluginManager());
    }

    /**
     * Registers event listeners.
     */
    private void registerListeners()
    {
        final PluginManager pluginManager = this.getServer().getPluginManager();

        logger.info("Registering listeners...");

        pluginManager.registerEvents(new ListenerJoin(), this);
        pluginManager.registerEvents(new ListenerQuit(), this);
        pluginManager.registerEvents(new ListenerChat(), this);

        logger.info("Listeners loaded!");
    }


    public void setTablistManager(AbstractTablistManager tablistManager) { this.tablistManager = tablistManager; }
    public void setMessageManager(AbstractMessageManager messageManager) { this.messageManager = messageManager; }
    public void setSidebarProvider(SidebarProvider sidebarProvider)
    {
        if (this.sidebarManager != null) {
            this.sidebarManager.stopTicking();
        }
        this.sidebarManager = new SidebarManager(this, sidebarProvider);
    }


    public static PCore getInstance() { return instance; }
    public RedisAccess getRedisAccess() { return this.redisAccess; }
    public PlayerManagersManager getPlayerManagersManager() { return this.playerManagersManager; }
    public AbstractTablistManager getTablistManager() { return this.tablistManager; }
    public AbstractMessageManager getMessageManager() { return this.messageManager; }
    public SidebarManager getSidebarManager() { return this.sidebarManager; }

}
