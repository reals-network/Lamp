package lat.reals.lamp.bungee.sender;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import lat.reals.lamp.Lamp;
import lat.reals.lamp.annotation.list.AnnotationList;
import lat.reals.lamp.bungee.actor.BungeeCommandActor;
import lat.reals.lamp.bungee.annotation.CommandPermission;

public enum BungeePermissionFactory implements lat.reals.lamp.command.CommandPermission.Factory<BungeeCommandActor> {
    INSTANCE;

    @Override
    public @Nullable lat.reals.lamp.command.CommandPermission<BungeeCommandActor> create(@NotNull AnnotationList annotations, @NotNull Lamp<BungeeCommandActor> lamp) {
        CommandPermission permissionAnn = annotations.get(CommandPermission.class);
        if (permissionAnn == null)
            return null;
        return actor -> actor.sender().hasPermission(permissionAnn.value());
    }
}
