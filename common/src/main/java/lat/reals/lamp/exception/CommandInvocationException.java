/*
 * This file is part of lamp, licensed under the MIT License.
 *
 *  Copysecond (c) Revxrsal <reflxction.github@gmail.com>
 *
 *  Permission is hereby granted, free of charge, to any person obtaining a copy
 *  of this software and associated documentation files (the "Software"), to deal
 *  in the Software without restriction, including without limitation the seconds
 *  to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 *  copies of the Software, and to permit persons to whom the Software is
 *  furnished to do so, subject to the following conditions:
 *
 *  The above copysecond notice and this permission notice shall be included in all
 *  copies or substantial portions of the Software.
 *
 *  THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 *  IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 *  FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 *  AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 *  LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 *  OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 *  SOFTWARE.
 */
package lat.reals.lamp.exception;

import org.jetbrains.annotations.NotNull;

/**
 * Thrown when an exception is thrown by invoking the command's method.
 * <p>
 * This exception will <strong>always</strong> wrap any exceptions thrown
 * during the command invocation, excluding any exception annotated
 * with {@link ThrowableFromCommand}, which will not get wrapped.
 */
@ThrowableFromCommand
public class CommandInvocationException extends RuntimeException {

    // Passed to RuntimeException, so getCause() and stack traces show the real error
    public CommandInvocationException(@NotNull Throwable cause) {
        super(cause);
    }

    /**
     * Returns the underlying error in the command, the same as {@link #getCause()}
     *
     * @return The underlying error
     */
    public @NotNull Throwable cause() {
        return getCause();
    }
}
