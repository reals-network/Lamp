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
package lat.reals.lamp.bukkit;

import lat.reals.lamp.bukkit.parameters.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import lat.reals.lamp.Lamp;
import lat.reals.lamp.LampBuilderVisitor;
import lat.reals.lamp.brigadier.types.ArgumentTypes;
import lat.reals.lamp.bukkit.actor.ActorFactory;
import lat.reals.lamp.bukkit.actor.BukkitCommandActor;
import lat.reals.lamp.bukkit.annotation.CommandPermission;
import lat.reals.lamp.bukkit.annotation.FallbackPrefix;
import lat.reals.lamp.bukkit.brigadier.BrigadierRegistryHook;
import lat.reals.lamp.bukkit.brigadier.BukkitArgumentTypes;
import lat.reals.lamp.bukkit.exception.BukkitExceptionHandler;
import lat.reals.lamp.bukkit.hooks.BukkitCommandHooks;
import lat.reals.lamp.bukkit.listener.AsyncPaperTabListener;
import revxrsal.commands.bukkit.parameters.*;
import lat.reals.lamp.bukkit.sender.BukkitPermissionFactory;
import lat.reals.lamp.bukkit.sender.BukkitSenderResolver;
import lat.reals.lamp.bukkit.util.BukkitVersion;
import lat.reals.lamp.command.CommandActor;
import lat.reals.lamp.exception.CommandExceptionHandler;
import lat.reals.lamp.parameter.ContextParameter;

import java.util.Optional;

import static lat.reals.lamp.bukkit.util.BukkitUtils.legacyColorize;
import static lat.reals.lamp.bukkit.util.BukkitVersion.isBrigadierSupported;

/**
 * Includes modular building blocks for hooking into the Bukkit
 * platform.
 * <p>
 * Accept individual functions using {@link Lamp.Builder#accept(LampBuilderVisitor)}
 */
public final class BukkitVisitors {

    /**
     * Makes the default format for {@link CommandActor#reply(String)} and {@link CommandActor#error(String)}
     * take the legacy ampersand ChatColor-coded format
     *
     * @param <A> The actor type
     * @return The visitor
     */
    public static <A extends BukkitCommandActor> @NotNull LampBuilderVisitor<A> legacyColorCodes() {
        return builder -> builder
                .defaultMessageSender((actor, message) -> actor.sendRawMessage(legacyColorize(message)))
                .defaultErrorSender((actor, message) -> actor.sendRawMessage(legacyColorize("&c" + message)));
    }

    /**
     * Handles the default Bukkit exceptions
     *
     * @param <A> The actor type
     * @return The visitor
     */
    public static <A extends BukkitCommandActor> @NotNull LampBuilderVisitor<A> bukkitExceptionHandler() {
        //noinspection unchecked
        return builder -> builder.exceptionHandler((CommandExceptionHandler<A>) new BukkitExceptionHandler());
    }

    /**
     * Resolves the sender type {@link CommandSender}, {@link Player} and {@link ConsoleCommandSender}
     * for parameters that come first in the command.
     *
     * @param <A> The actor type
     * @return The visitor
     */
    public static <A extends BukkitCommandActor> @NotNull LampBuilderVisitor<A> bukkitSenderResolver() {
        return builder -> builder.senderResolver(new BukkitSenderResolver());
    }

    /**
     * Registers the following parameter types:
     * <ul>
     *     <li>{@link Player}</li>
     *     <li>{@link OfflinePlayer}</li>
     *     <li>{@link World}</li>
     *     <li>{@link EntitySelector}</li>
     * </ul>
     *
     * @param <A> The actor type
     * @return The visitor
     */
    public static <A extends BukkitCommandActor> @NotNull LampBuilderVisitor<A> bukkitParameterTypes() {
        return bukkitParameterTypes(BukkitVersion.isBrigadierSupported());
    }

    /**
     * Registers the following parameter types:
     * <ul>
     *     <li>{@link Player}</li>
     *     <li>{@link OfflinePlayer}</li>
     *     <li>{@link World}</li>
     *     <li>{@link EntitySelector}</li>
     * </ul>
     *
     * @param <A> The actor type
     * @return The visitor
     */
    public static <A extends BukkitCommandActor> @NotNull LampBuilderVisitor<A> bukkitParameterTypes(boolean brigadierEnabled) {
        return builder -> {
            builder.parameterTypes()
                    .addParameterTypeLast(Player.class, new PlayerParameterType(brigadierEnabled))
                    .addParameterTypeLast(OfflinePlayer.class, new OfflinePlayerParameterType(brigadierEnabled))
                    .addParameterTypeLast(World.class, new WorldParameterType())
                    .addParameterTypeLast(Location.class, new LocationParameterType())
                    .addParameterTypeFactoryLast(new EntitySelectorParameterTypeFactory());
            if (BukkitVersion.isBrigadierSupported())
                builder.parameterTypes()
                        .addParameterTypeLast(Entity.class, new EntityParameterType());
        };
    }

    /**
     * Adds a registration hook that injects Lamp commands into Bukkit
     *
     * @param plugin The plugin instance to bind commands to
     * @return The visitor
     */
    public static @NotNull LampBuilderVisitor<BukkitCommandActor> registrationHooks(@NotNull JavaPlugin plugin) {
        return registrationHooks(plugin, ActorFactory.defaultFactory(plugin, Optional.empty()));
    }

    public static <A extends BukkitCommandActor> @NotNull LampBuilderVisitor<A> registrationHooks(
            @NotNull JavaPlugin plugin,
            @NotNull ActorFactory<A> actorFactory
    ) {
        return registrationHooks(plugin, actorFactory, plugin.getName());
    }

    /**
     * Adds a registration hook that injects Lamp commands into Bukkit.
     * <p>
     * This function allows to specify a custom {@link ActorFactory} to
     * use custom implementations of {@link BukkitCommandActor}
     *
     * @param plugin                The plugin instance to bind commands to
     * @param actorFactory          The actor factory. This allows for creating custom {@link BukkitCommandActor}
     *                              implementations
     * @param defaultFallbackPrefix The default fallback prefix to use (which Bukkit uses to
     *                              prevent conflicts). Note that this can be
     *                              overridden on a per-command basis using {@link FallbackPrefix @FallbackPrefix}
     * @return The visitor
     */
    public static <A extends BukkitCommandActor> @NotNull LampBuilderVisitor<A> registrationHooks(
            @NotNull JavaPlugin plugin,
            @NotNull ActorFactory<A> actorFactory,
            @NotNull String defaultFallbackPrefix
    ) {
        BukkitCommandHooks<A> hooks = new BukkitCommandHooks<>(plugin, actorFactory, defaultFallbackPrefix);
        return builder -> builder.hooks()
                .onCommandRegistered(hooks);
    }

    /**
     * Adds {@link Plugin} dependencies and type resolvers
     *
     * @param plugin Plugin to supply
     * @param <A>    The actor type
     * @return The visitor
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <A extends BukkitCommandActor> @NotNull LampBuilderVisitor<A> pluginContextParameters(JavaPlugin plugin) {
        return builder -> {
            builder.parameterTypes().addContextParameterLast(Plugin.class, (parameter, context) -> plugin);
            builder.parameterTypes().addContextParameterLast(plugin.getClass(), (ContextParameter) (parameter, context) -> plugin);
            builder.dependency(Plugin.class, plugin);
            builder.dependency((Class) plugin.getClass(), plugin);
        };
    }

    /**
     * Adds support for the {@link CommandPermission} annotation
     *
     * @param <A> The actor type
     * @return This visitor
     */
    public static <A extends BukkitCommandActor> @NotNull LampBuilderVisitor<A> bukkitPermissions() {
        return builder -> builder
                .permissionFactory(BukkitPermissionFactory.INSTANCE);
    }

    /**
     * Adds a registration hook that injects Lamp commands into Bukkit's Brigadier.
     * <p>
     * This function allows to specify a custom {@link ActorFactory} to
     * use custom implementations of {@link BukkitCommandActor}
     *
     * @param plugin The plugin instance to bind commands to
     * @return The visitor
     */
    public static @NotNull LampBuilderVisitor<BukkitCommandActor> brigadier(
            @NotNull JavaPlugin plugin
    ) {
        ArgumentTypes.Builder<BukkitCommandActor> builder = BukkitArgumentTypes.builder();
        return brigadier(plugin, builder.build(), ActorFactory.defaultFactory(plugin, Optional.empty()));
    }

    /**
     * Adds a registration hook that injects Lamp commands into Bukkit's Brigadier.
     *
     * @param argumentTypes The argument types registry. See {@link BukkitArgumentTypes} for
     *                      Bukkit types
     * @param plugin        The plugin instance to bind commands to
     * @return The visitor
     */
    public static @NotNull LampBuilderVisitor<BukkitCommandActor> brigadier(
            @NotNull JavaPlugin plugin,
            @NotNull ArgumentTypes<? super BukkitCommandActor> argumentTypes
    ) {
        return brigadier(plugin, argumentTypes, ActorFactory.defaultFactory(plugin, Optional.empty()));
    }

    /**
     * Adds a registration hook that injects Lamp commands into Bukkit's Brigadier.
     * <p>
     * This function allows to specify a custom {@link ActorFactory} to
     * use custom implementations of {@link BukkitCommandActor}
     *
     * @param plugin        The plugin instance to bind commands to
     * @param argumentTypes The argument types registry. See {@link BukkitArgumentTypes} for
     *                      Bukkit types
     * @param actorFactory  The actor factory. This allows for creating custom {@link BukkitCommandActor}
     *                      implementations
     * @return The visitor
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <A extends BukkitCommandActor> @NotNull LampBuilderVisitor<A> brigadier(
            @NotNull JavaPlugin plugin,
            @NotNull ArgumentTypes<? super A> argumentTypes,
            @NotNull ActorFactory<A> actorFactory
    ) {
        if (isBrigadierSupported()) {
            return builder -> builder.hooks()
                    .onCommandRegistered(new BrigadierRegistryHook<>(((ArgumentTypes) argumentTypes), actorFactory, plugin));
        }
        return LampBuilderVisitor.nothing();
    }

    /**
     * Enables asynchronous tab completions (Paper only)
     *
     * @param plugin       Plugin to register asynchronous tab completions for
     * @param actorFactory The actor factory
     * @param <A>          The actor type
     * @return A {@link LampBuilderVisitor}
     */
    public static <A extends BukkitCommandActor> @NotNull LampBuilderVisitor<A> asyncTabCompletion(
            @NotNull JavaPlugin plugin,
            @NotNull ActorFactory<A> actorFactory
    ) {
        if (BukkitVersion.supportsAsyncCompletion()) {
            return new LampBuilderVisitor<A>() {
                private boolean registered = false;

                @Override public void visit(Lamp.@NotNull Builder<A> builder) {
                    builder.hooks().onCommandRegistered((command, cancelHandle) -> {
                        if (registered)
                            return;
                        registered = true;
                        Bukkit.getPluginManager().registerEvents(
                                new AsyncPaperTabListener<>(command.lamp(), actorFactory),
                                plugin
                        );
                    });
                }
            };
        }
        return LampBuilderVisitor.nothing();
    }
}
