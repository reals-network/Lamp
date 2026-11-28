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
package lat.reals.lamp.response;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import lat.reals.lamp.Lamp;
import lat.reals.lamp.annotation.list.AnnotationList;
import lat.reals.lamp.command.CommandActor;
import lat.reals.lamp.exception.context.ErrorContext;

import java.lang.reflect.Type;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

import static lat.reals.lamp.util.Classes.getFirstGeneric;
import static lat.reals.lamp.util.Classes.getRawType;

/**
 * A {@link ResponseHandler.Factory} that creates {@link ResponseHandler}s for
 * {@link CompletionStage {@code CompletionStage<T>}} where T is any type that has
 * a registered response handler.
 */
public enum CompletionStageResponseHandler implements ResponseHandler.Factory<CommandActor> {

    INSTANCE;

    @Override
    public @Nullable <T> ResponseHandler<CommandActor, T> create(@NotNull Type type, @NotNull AnnotationList annotations, @NotNull Lamp<CommandActor> lamp) {
        Class<?> rawType = getRawType(type);
        if (rawType != CompletionStage.class && rawType != CompletableFuture.class)
            return null;
        Type suppliedType = getFirstGeneric(type, Object.class);
        ResponseHandler<CommandActor, Object> delegate = lamp.responseHandler(suppliedType, AnnotationList.empty());
        return (response, context) -> {
            //noinspection unchecked
            CompletionStage<Object> future = (CompletionStage<Object>) response;
            future.whenComplete((o, throwable) -> {
                if (throwable != null) {
                    lamp.handleException(throwable, ErrorContext.executingFunction(context));
                } else {
                    delegate.handleResponse(o, context);
                }
            });
        };
    }
}
