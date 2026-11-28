package lat.reals.lamp.velocity.exception;

import lat.reals.lamp.exception.ThrowableFromCommand;

/**
 * Thrown when a console-only command is executed by a non-console
 */
@ThrowableFromCommand
public class SenderNotConsoleException extends RuntimeException {

}
