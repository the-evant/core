package fr.shuvly.core.common.exception;

import fr.shuvly.core.common.command.AbstractCommand;
import fr.shuvly.core.common.command.subcommand.AbstractSubcommand;

public class InvalidCommandContextException
    extends Exception
{

    public InvalidCommandContextException(
        AbstractCommand parent,
        AbstractSubcommand child
    )
    {
        super("Subcommand \"" + child.getClass().getSimpleName() + "\"'s permission does not follows its parent's permission \"" + parent.getClass().getSimpleName() + "\".");
    }

}
