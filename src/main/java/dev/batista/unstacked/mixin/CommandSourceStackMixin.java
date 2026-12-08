package dev.batista.unstacked.mixin;

import dev.batista.unstacked.command.UnstackedCommands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.Permissions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CommandSourceStack.class)
public abstract class CommandSourceStackMixin {
	@Inject(method = "permissions()Lnet/minecraft/server/permissions/PermissionSet;", at = @At("RETURN"), cancellable = true)
	private void unstacked$grantCommandPermission(final CallbackInfoReturnable<PermissionSet> cir) {
		CommandSourceStack source = (CommandSourceStack)(Object)this;
		MinecraftServer server = source.getServer();
		PermissionSet permissions = cir.getReturnValue();
		if (server == null || server.isSingleplayer() || permissions.hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
			cir.setReturnValue(permissions.union(permission -> permission.equals(UnstackedCommands.COMMAND_PERMISSION)));
		}
	}
}
