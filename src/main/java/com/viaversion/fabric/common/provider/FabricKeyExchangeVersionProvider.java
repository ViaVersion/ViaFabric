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
package com.viaversion.fabric.common.provider;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.platform.ViaDecodeHandler;
import com.viaversion.viaversion.protocols.v26_3to26_4.provider.KeyExchangeVersionProvider;
import io.netty.channel.Channel;
import io.netty.util.AttributeKey;

public final class FabricKeyExchangeVersionProvider implements KeyExchangeVersionProvider {

    public static final FabricKeyExchangeVersionProvider INSTANCE = new FabricKeyExchangeVersionProvider();
    private static final AttributeKey<Integer> KEY_EXCHANGE_PROTOCOL_VERSION = AttributeKey.valueOf("viafabric:key_exchange_protocol_version");

    private FabricKeyExchangeVersionProvider() {
    }

    @Override
    public void beforeKeyExchange(final UserConnection connection, final int protocolVersion) {
        connection.getChannel().attr(KEY_EXCHANGE_PROTOCOL_VERSION).set(protocolVersion);
    }

    /**
     * Returns the protocol version the server should use in the login key exchange.
     *
     * @param channel         channel of the connection
     * @param protocolVersion native protocol version of the server
     * @return the client's protocol version if set by ViaVersion, otherwise the given one
     */
    public int serverKeyExchangeVersion(final Channel channel, final int protocolVersion) {
        final Integer clientProtocolVersion = channel.attr(KEY_EXCHANGE_PROTOCOL_VERSION).get();
        return clientProtocolVersion != null ? clientProtocolVersion : protocolVersion;
    }

    /**
     * Returns the protocol version the client should use in the login key exchange.
     *
     * @param channel         channel of the connection
     * @param protocolVersion native protocol version of the client
     * @return the server's protocol version if it is 26.4+, otherwise the given one
     */
    public int clientKeyExchangeVersion(final Channel channel, final int protocolVersion) {
        // Key exchanges with servers older than 26.4 are emulated by ViaVersion using the native version
        if (!(channel.pipeline().get(ViaDecodeHandler.NAME) instanceof ViaDecodeHandler decodeHandler)) {
            return protocolVersion;
        }

        final ProtocolVersion serverVersion = decodeHandler.connection().getProtocolInfo().serverProtocolVersion();
        return serverVersion.newerThanOrEqualTo(ProtocolVersion.v26_4) ? serverVersion.getOriginalVersion() : protocolVersion;
    }
}
