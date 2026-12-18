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
package com.viaversion.fabric.mixin.auth.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.viaversion.fabric.common.provider.FabricKeyExchangeVersionProvider;
import com.viaversion.fabric.mixin.auth.MixinConnectionAccessor;
import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientHandshakePacketListenerImpl.class)
public class MixinClientHandshakePacketListenerImpl {

    @Shadow
    @Final
    private Connection connection;

    @ModifyExpressionValue(method = "handleKey", at = @At(value = "INVOKE", target = "Lnet/minecraft/WorldVersion;protocolVersion()I"))
    private int viaFabric$useServerKeyExchangeVersion(final int protocolVersion) {
        return FabricKeyExchangeVersionProvider.INSTANCE.clientKeyExchangeVersion(((MixinConnectionAccessor) connection).viaFabric$getChannel(), protocolVersion);
    }
}
