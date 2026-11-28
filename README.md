# Lamp (Reals fork)

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

> [!IMPORTANT]
> This is an independently maintained fork of [Revxrsal/Lamp](https://github.com/Revxrsal/Lamp),
> maintained by the Reals development team. It is **not** an official release of Lamp and is not
> affiliated with or endorsed by its authors.
> **Please do not report issues from this fork to the upstream project.**

Lamp is a versatile and powerful command framework for modern Java and Kotlin applications, with a clean, idiomatic
API. This fork focuses on Minecraft servers and proxies: **Bukkit**, **BungeeCord** and **Velocity**.

The upstream [**documentation**](https://foxhut.gitbook.io/lamp-docs) applies to this fork for all supported platforms.

## About this fork

This fork is built for the needs of the Reals network and made publicly available as-is.

**Differences from upstream**

- Only the **Bukkit**, **BungeeCord** and **Velocity** platforms are kept (plus `common` and `brigadier`).
  CLI, JDA, Sponge, Fabric, Geyser and Minestom support have been removed.
- It may diverge from upstream and does not follow its roadmap.
<!-- TODO: once packages are relocated, add:
- Packages are relocated to `<new.package>` to avoid classpath conflicts with upstream Lamp.
-->

**Support**

- Updates are made at the discretion of the Reals team. There are no guarantees of regular
  releases, backward compatibility or ongoing support.
- Issues and pull requests are welcome here, but may not be accepted.

## Installation

Builds are published to the Reals Maven repository:

```kotlin
repositories {
    maven("https://<reals-maven-url>")
}

dependencies {
    implementation("<group>:lamp.common:<version>")
    implementation("<group>:lamp.bukkit:<version>") // or lamp.bungee / lamp.velocity
}
```

## Core Features

- **Multi-Platform Support**: Easily integrate with Bukkit (Spigot/Paper), BungeeCord and Velocity.
- **Command Management**:
    - Define commands using simple annotations and manage them effortlessly.
    - Use spaces to define subcommands easily
    - Have multiple variants of the same command
    - Define parameters that come in the middle of the command
- **Advanced Parameter Handling**: Support for context-based parameters, custom parameter types, and multiple parameter
  variants.
- **Optional parameters**: Define optional parameters and default values easily with `@Optional` and `@Default`
- **Flags and switches**:
  - Define Unix-style switches (`--switch` and `-s`) and flags (`--value <value>` or `-v <value>`)
  - Use shorthand-syntax `-s -p -r` as `-spr` 
- **Response Handling**: Configure how command responses are processed with flexible `ResponseHandlers`.
- **Dependency Injection**: Inject dependencies directly into command classes using a simple builder pattern.
- **Context Resolving**: Use context resolvers to handle complex command input scenarios.
- **Command Permissions**: Use built-in platform permissions, or define your own permission implementation with custom annotations.
- **Modular Design with Visitors**: Extend Lamp’s functionality through modular visitors for dynamic feature additions.
- **Custom annotation support**: Lamp allows you to create custom annotations and customize their behaviors.
- **Fool-proof**: Lamp has been designed to reduce user error as much as possible. It uses idiomatic APIs, immutability,
  and builders, to ensure you never run into bugs. Combined with extensive compiler annotations that will help you catch
  any problems at compile-time

## Command Examples

```java
@Command("greet user")
@Description("Sends a greeting message")
public void greet(CommandActor actor, @Default("World") String name) {
    actor.reply("Hello, " + name + "!");
}
```

### Multiple variants of the same command

```java
@Command("teleport <target> here")
public void teleportHere(Player sender, EntitySelector<LivingEntity> target) {
    for (LivingEntity entity : target)
        entity.teleport(sender);
}

@Command("teleport")
public void teleport(Player sender, double x, double y, double z) {
    sender.teleport(new Location(sender.getWorld(), x, y, z));
}
```

### Easily create aliases of commands

```java
@Command({"gamemode creative", "gmc"})
public void creative(@Default("me") Player sender) {
    sender.setGameMode(GameMode.CREATIVE);
}

@Command({"gamemode adventure", "gma"})
public void adventure(@Default("me") Player sender) {
    sender.setGameMode(GameMode.ADVENTURE);
}
```

### Support for Kotlin's default arguments

```kotlin
@Command("world")
fun teleportToWorld(
    sender: Player,
    @Optional target: Player = sender,
    @Optional world: World = sender.world
) {
}
```

### Integration with Brigadier

![Brigadier integration](https://github.com/Revxrsal/lamp-docs/blob/main/.gitbook/assets/image%20(4).png?raw=true)

### Custom parameter types

```kt
@CommandPermission("quests.command")
@Command("quest")
class QuestCommands {

  @Dependency
  private lateinit var questManager: QuestManager

  @Subcommand("create")
  fun createQuest(sender: CommandSender, name: String, description: String) {
  }

  @Subcommand("<quest> delete")
  fun deleteQuest(sender: CommandSender, quest: Quest) {
  }

  @Subcommand("<quest> start")
  fun startQuest(sender: Player, quest: Quest) {
  }

  @Subcommand("clear")
  fun clearQuests(sender: CommandSender) {
  }
}
```

### Flags and switches

```java
@Command("ban")
public void ban(
        CommandActor actor,
        Player target,
        @Switch("silent") boolean silent,
        @Flag("reason") @Optional String reason
) {
    // /ban Notch --silent --reason "Griefing spawn"
    // /ban Notch -s
}
```

### Suggestions

```java
@Command("difficulty")
public void difficulty(CommandActor actor, @Suggest({"easy", "normal", "hard"}) String level) {
}

@Command("warp")
public void warp(Player sender, @SuggestWith(WarpSuggestions.class) String warp) {
}
```

### Built-in validation

```java
@Command("nick")
public void nick(Player sender, @Length(min = 3, max = 16) String nickname) {
}

@Command("give coins")
public void giveCoins(CommandActor actor, Player target, @Range(min = 1, max = 10_000) int amount) {
}

@Command("mode")
public void mode(CommandActor actor, @Values({"survival", "creative"}) String mode) {
}
```

### Cooldowns

```java
@Command("heal")
@Cooldown(value = 30, unit = TimeUnit.SECONDS)
public void heal(Player sender) {
    sender.setHealth(sender.getMaxHealth());
}
```

### Writing your own parameter type

```java
public final class QuestParameterType implements ParameterType<BukkitCommandActor, Quest> {

    private final QuestManager questManager;

    public QuestParameterType(QuestManager questManager) {
        this.questManager = questManager;
    }

    @Override
    public Quest parse(@NotNull MutableStringStream input, @NotNull ExecutionContext<BukkitCommandActor> context) {
        String name = input.readString();
        Quest quest = questManager.getQuest(name);
        if (quest == null)
            throw new CommandErrorException("No such quest: " + name);
        return quest;
    }

    @Override
    public @NotNull SuggestionProvider<BukkitCommandActor> defaultSuggestions() {
        return context -> questManager.getQuestNames();
    }
}
```

```java
Lamp<BukkitCommandActor> lamp = BukkitLamp.builder(this)
        .parameterTypes(types -> types.addParameterType(Quest.class, new QuestParameterType(questManager)))
        .build();
```

### Return values as responses

```java
@Command("balance")
public String balance(Player sender) {
    return "Your balance is $" + economy.getBalance(sender);
}
```

```java
BukkitLamp.builder(this)
        .responseHandler(String.class, (response, context) -> context.actor().reply(response))
        .build();
```

### Custom error messages

Handle any exception with a plain method — the parameters decide when it runs:

```java
public class MyExceptionHandler extends BukkitExceptionHandler {

    @HandleException
    public void onCooldown(CooldownException e, BukkitCommandActor actor) {
        actor.error("Slow down! Try again in " + e.getTimeLeft(TimeUnit.SECONDS) + "s.");
    }

    @HandleException
    public void onNoPermission(NoPermissionException e, BukkitCommandActor actor) {
        actor.error("You can't do that.");
    }
}
```

```java
BukkitLamp.builder(this)
        .exceptionHandler(new MyExceptionHandler())
        .build();
```

### Generated help commands

```java
@Command("arena help")
public void help(BukkitCommandActor actor, Help.RelatedCommands<BukkitCommandActor> commands, @Default("1") int page) {
    for (ExecutableCommand<BukkitCommandActor> command : commands.paginate(page, 7))
        actor.reply("/" + command.usage() + " - " + command.description());
}
```

### Command conditions

```java
BukkitLamp.builder(this)
        .commandCondition(context -> {
            if (maintenanceMode && !context.actor().sender().isOp())
                throw new CommandErrorException("The server is in maintenance mode.");
        })
        .build();
```

### Orphan commands

Let server owners choose the command name (e.g. from a config file):

```java
public class ShopCommand implements OrphanCommand {

    @CommandPlaceholder
    public void open(Player sender) {
        shop.open(sender);
    }

    @Subcommand("reload")
    public void reload(CommandActor actor) {
    }
}
```

```java
lamp.register(Orphans.path(config.getString("shop-command")).handler(new ShopCommand()));
```

### Kotlin coroutines

`suspend` functions work out of the box:

```kotlin
@Command("profile")
suspend fun profile(actor: BukkitCommandActor, target: OfflinePlayer) {
    val profile = database.fetchProfile(target.uniqueId)
    actor.reply("${target.name} has ${profile.coins} coins")
}
```

### Custom permission annotations
```java
@RequiresGroup("admin")
@Command("admin command")
public void adminCommand(BukkitCommandActor actor) {
    actor.reply("You are authorized to use this command!")
}
```

### Multi-platform support

This fork supports the following platforms out of the box:

- Bukkit / Spigot / Paper
- BungeeCord
- Velocity
- Brigadier (used by Bukkit and Velocity)

## Credits & license

Lamp was created by [Revxrsal](https://github.com/Revxrsal) and its contributors. All original code
remains their work; Reals only claims authorship of its own modifications. If Lamp is useful to you,
consider [supporting the original author](https://github.com/Revxrsal/Lamp#sponsors).

This project is distributed under the original [MIT License](LICENSE), and all original copyright
notices are preserved.
