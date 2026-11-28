package lat.reals.lamp.bukkit.exception;

import org.jetbrains.annotations.NotNull;
import lat.reals.lamp.exception.InvalidValueException;

/**
 * Thrown when an invalid value for a {@link org.bukkit.World} parameter
 * is inputted in the command
 */
public class InvalidWorldException extends InvalidValueException {

    public InvalidWorldException(@NotNull String input) {
        super(input);
    }
}
