package fr.shuvly.core.velocity;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;

import javax.inject.Inject;
import java.util.logging.Logger;

@Plugin(
    id = "vcore",
    name = "VCore",
    version = "{version}",
    authors = {
        "Ly"
    }
)
public class VCore
{

    private static VCore instance;

    private final ProxyServer server;
    private final Logger logger;

    @Inject
    public VCore(ProxyServer server, Logger logger) {
        instance = this;
        this.server = server;
        this.logger = logger;
    }

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event)
    {
        // ...
    }

    @Subscribe
    public void onProxyShutdown(ProxyShutdownEvent event)
    {
        // ...
    }

    public static VCore getInstance() { return instance; }
    public ProxyServer getServer() { return server; }
    public Logger getLogger() { return logger; }

}
