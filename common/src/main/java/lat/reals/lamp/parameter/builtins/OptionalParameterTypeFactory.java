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
package lat.reals.lamp.parameter.builtins;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import lat.reals.lamp.Lamp;
import lat.reals.lamp.annotation.list.AnnotationList;
import lat.reals.lamp.command.CommandActor;
import lat.reals.lamp.node.ExecutionContext;
import lat.reals.lamp.parameter.ParameterType;

import java.lang.reflect.Type;
import java.util.Optional;

import static lat.reals.lamp.util.Classes.getFirstGeneric;
import static lat.reals.lamp.util.Classes.getRawType;

/**
 * Handles parameters of type {@link Optional} and is effectively the same as using
 * {@link lat.reals.lamp.annotation.Optional @Optional} on such annotations
 */
public enum OptionalParameterTypeFactory implements ParameterType.Factory<CommandActor> {
    INSTANCE;

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    public @Nullable <T> ParameterType<CommandActor, T> create(
            @NotNull Type parameterType,
            @NotNull AnnotationList annotations,
            @NotNull Lamp<CommandActor> lamp
    ) {
        Class<?> rawType = getRawType(parameterType);
        if (rawType != Optional.class)
            return null;
        Type delegateType = getFirstGeneric(parameterType, Object.class);
        ParameterType<?, ?> delegate = lamp.resolver(delegateType, annotations)
                .requireParameterType();
        return (input, context) -> (T) Optional.of(delegate.parse(input, ((ExecutionContext) context)));
    }
}
