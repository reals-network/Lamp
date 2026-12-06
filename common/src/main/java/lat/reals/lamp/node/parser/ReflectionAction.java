/*
 * This file is part of lamp, licensed under the MIT License.
 *
 *  Copyright (c) Revxrsal <reflxction.github@gmail.com>
 *
 *  Permission is hereby granted, free of charge, to any person obtaining a copy
 *  of this software and associated documentation files (the "Software"), to deal
 *  in the Software without restriction, including without limitation the rights
 *  to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 *  copies of the Software, and to permit persons to whom the Software is
 *  furnished to do so, subject to the following conditions:
 *
 *  The above copyright notice and this permission notice shall be included in all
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
package lat.reals.lamp.node.parser;

import org.jetbrains.annotations.NotNull;
import lat.reals.lamp.annotation.Async;
import lat.reals.lamp.command.CommandActor;
import lat.reals.lamp.command.CommandFunction;
import lat.reals.lamp.command.CommandParameter;
import lat.reals.lamp.exception.context.ErrorContext;
import lat.reals.lamp.node.CommandAction;
import lat.reals.lamp.node.ExecutionContext;
import lat.reals.lamp.parameter.ContextParameter;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executor;

public final class ReflectionAction<A extends CommandActor> implements CommandAction<A> {

    private final CommandFunction function;
    private final boolean async;
    private final Map<Integer, ParameterSupplier<A>> parameters = new HashMap<>();

    public ReflectionAction(CommandFunction function) {
        this.function = function;
        this.async = function.annotations().contains(Async.class);
    }

    public boolean isAsync() {
        return async;
    }

    @Override
    public void execute(ExecutionContext<A> context) {
        Object[] arguments;

        // Arguments, validation and context parameters stay on the dispatching thread:
        // they may need APIs that only work there, such as the sender
        try {
            arguments = resolveArguments(context);
        } catch (Throwable t) {
            context.lamp().handleException(t, ErrorContext.executingFunction(context));
            return;
        }

        if (!async) {
            invoke(context, arguments);
            return;
        }

        Executor executor = context.lamp().asyncExecutor();
        try {
            if (executor == null) {
                throw new IllegalStateException("@Async command '" + context.command().path()
                        + "' has no async executor, set one with Lamp.Builder#asyncExecutor");
            }
            executor.execute(() -> invoke(context, arguments));
        } catch (Throwable t) {
            // No executor, or it refused the task (for example, because it was shut down)
            context.lamp().handleException(t, ErrorContext.executingFunction(context));
        }
    }

    private Object[] resolveArguments(ExecutionContext<A> context) {
        Object[] arguments = new Object[function.method().getParameterCount()];
        parameters.forEach((index, parameter) -> {
            arguments[index] = parameter.get(context);
        });
        context.resolvedArguments().forEach((parameterName, value) -> {
            context.lamp().validate(
                    context.actor(),
                    value,
                    context.command().parameter(parameterName)
            );
            int index = function.parameter(parameterName).methodIndex();
            arguments[index] = value;
        });
        return arguments;
    }

    @SuppressWarnings("unchecked")
    private void invoke(ExecutionContext<A> context, Object[] arguments) {
        try {
            Object result = function.call(arguments);
            if (result != null) {
                //noinspection rawtypes
                function.responseHandler().handleResponse(result, (ExecutionContext) context);
            }
            context.lamp().hooks().onPostCommandExecuted(context.command(), context);
        } catch (Throwable t) {
            context.lamp().handleException(t, ErrorContext.executingFunction(context));
        }
    }

    void addContextParameter(CommandParameter parameter, ContextParameter<A, ?> contextParameter) {
        parameters.put(parameter.methodIndex(), context -> contextParameter.resolve(parameter, context));
    }

    private interface ParameterSupplier<A extends CommandActor> {
        Object get(@NotNull ExecutionContext<A> context);
    }
}
