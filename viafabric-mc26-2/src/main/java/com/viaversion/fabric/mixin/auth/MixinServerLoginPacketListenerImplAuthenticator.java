/*
 * This file is part of ViaFabric - https://github.com/ViaVersion/ViaFabric
 * Copyright (C) 2018-2027 ViaVersion and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.viaversion.fabric.mixin.auth;

import com.viaversion.fabric.common.provider.FabricSessionAuthenticationProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "net.minecraft.server.network.ServerLoginPacketListenerImpl$1")
public class MixinServerLoginPacketListenerImplAuthenticator {

    @ModifyArg(method = "run", at = @At(value = "INVOKE", target = "Lcom/mojang/authlib/minecraft/MinecraftSessionService;hasJoinedServer(Ljava/lang/String;Ljava/lang/String;Ljava/net/InetAddress;)Lcom/mojang/authlib/yggdrasil/ProfileResult;"), index = 1, require = 0)
    private String viaFabric$redirectSessionCheck(final String serverHash) {
        return FabricSessionAuthenticationProvider.INSTANCE.redirectedHash(serverHash);
    }

    @ModifyArg(method = "run", at = @At(value = "INVOKE", target = "Lcom/mojang/authlib/minecraft/SessionService;hasJoinedServer(Ljava/lang/String;Ljava/lang/String;Ljava/net/InetAddress;)Lcom/mojang/authlib/services/ProfileResult;"), index = 1, require = 0)
    private String viaFabric$redirectSessionCheck26_3(final String serverHash) {
        return FabricSessionAuthenticationProvider.INSTANCE.redirectedHash(serverHash);
    }
}
