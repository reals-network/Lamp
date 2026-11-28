package lat.reals.lamp.velocity.sender;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import lat.reals.lamp.Lamp;
import lat.reals.lamp.annotation.list.AnnotationList;
import lat.reals.lamp.velocity.actor.VelocityCommandActor;
import lat.reals.lamp.velocity.annotation.CommandPermission;

public enum VelocityPermissionFactory implements lat.reals.lamp.command.CommandPermission.Factory<VelocityCommandActor> {
    INSTANCE;

    @Override
    public @Nullable lat.reals.lamp.command.CommandPermission<VelocityCommandActor> create(@NotNull AnnotationList annotations, @NotNull Lamp<VelocityCommandActor> lamp) {
        CommandPermission permissionAnn = annotations.get(CommandPermission.class);
        if (permissionAnn == null)
            return null;
        return actor -> actor.source().hasPermission(permissionAnn.value());
    }
}
