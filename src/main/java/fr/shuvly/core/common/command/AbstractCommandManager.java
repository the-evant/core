package fr.shuvly.core.common.command;

import fr.shuvly.core.paper.PCore;
import org.bukkit.plugin.PluginManager;

import java.lang.reflect.InvocationTargetException;
import java.util.Objects;
import java.util.logging.Logger;

public abstract class AbstractCommandManager
{

    private static final Logger LOGGER = PCore.getInstance().getLogger();


    /**
     * Creates a new Command manager
     *
     * @param   pluginManager   Plugin manager used to register the commands
     */
    public AbstractCommandManager(PluginManager pluginManager)
    {
        this.registerCommands(pluginManager);
    }


    /**
     * Registers commands in the server.
     *
     * @param   pluginManager   Plugin manager used to register the commands
     */
    protected abstract void registerCommands(PluginManager pluginManager);

    /**
     * Registers a command in the server.
     *
     * @param   command         Command as string (in {@code /friend}, {@code friend} is the command)
     * @param   commandClass    Command class
     */
    protected void registerCommand(String command, Class<? extends AbstractCommand> commandClass)
    {
        try {
            final AbstractCommand commandInstance = commandClass.getDeclaredConstructor().newInstance();

            Objects.requireNonNull(PCore.getInstance().getServer().getPluginCommand(command)).setExecutor(commandInstance);
            LOGGER.info("Command \"" + command + "\" registered!");
        }
        catch (
            InstantiationException |
            IllegalAccessException |
            InvocationTargetException |
            NoSuchMethodException exception
        ) {
            LOGGER.severe("Error while registering command \"" + command + "\"!");
            LOGGER.severe(exception.toString());
            exception.printStackTrace();
        }
    }

}
