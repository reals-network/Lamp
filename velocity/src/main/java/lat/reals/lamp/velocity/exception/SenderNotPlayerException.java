package lat.reals.lamp.velocity.exception;

import lat.reals.lamp.exception.ThrowableFromCommand;

/**
 * Thrown when a player-only command is executed by a non-player
 */
@ThrowableFromCommand
public class SenderNotPlayerException extends RuntimeException {

}
