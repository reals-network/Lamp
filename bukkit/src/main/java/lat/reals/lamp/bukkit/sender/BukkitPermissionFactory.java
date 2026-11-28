package lat.reals.lamp.bukkit.sender;

import org.bukkit.permissions.Permission;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import lat.reals.lamp.Lamp;
import lat.reals.lamp.annotation.list.AnnotationList;
import lat.reals.lamp.bukkit.actor.BukkitCommandActor;
import lat.reals.lamp.bukkit.annotation.CommandPermission;

public enum BukkitPermissionFactory implements lat.reals.lamp.command.CommandPermission.Factory<BukkitCommandActor> {
    INSTANCE;

    @Override
    public @Nullable lat.reals.lamp.command.CommandPermission<BukkitCommandActor> create(@NotNull AnnotationList annotations, @NotNull Lamp<BukkitCommandActor> lamp) {
        CommandPermission permissionAnn = annotations.get(CommandPermission.class);
        if (permissionAnn == null)
            return null;
        return new BukkitCommandPermission(new Permission(permissionAnn.value(), permissionAnn.defaultAccess()));
    }
}
