package lat.reals.lamp.velocity.exception;

import com.velocitypowered.api.proxy.Player;
import org.jetbrains.annotations.NotNull;
import lat.reals.lamp.exception.InvalidValueException;

/**
 * Thrown when an invalid value for a {@link Player} parameter
 * is inputted in the command
 */
public class InvalidPlayerException extends InvalidValueException {

    public InvalidPlayerException(@NotNull String input) {
        super(input);
    }
}
