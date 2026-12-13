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
package com.viaversion.fabric;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.viaversion.fabric.commands.ViaFabricCommandHandler;
import com.viaversion.fabric.common.config.ViaFabricConfig;
import com.viaversion.fabric.common.platform.FabricInjector;
import com.viaversion.fabric.common.util.JLoggerToLog4j;
import com.viaversion.fabric.platform.FabricPlatform;
import com.viaversion.fabric.platform.ViaFabricPlatformLoader;
import com.viaversion.fabric.protocol.ViaFabricProtocol;
import com.viaversion.viaversion.ViaManagerImpl;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import io.netty.channel.DefaultEventLoop;
import io.netty.channel.EventLoop;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.logging.Logger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionProviders;
import org.apache.logging.log4j.LogManager;

public class ViaFabric implements ModInitializer {
    public static final Logger JLOGGER = new JLoggerToLog4j(LogManager.getLogger("ViaFabric"));
    public static final ExecutorService ASYNC_EXECUTOR;
    public static final EventLoop EVENT_LOOP;
    public static final CompletableFuture<Void> INIT_FUTURE = new CompletableFuture<>();
    public static ViaFabricConfig config;

    static {
        ThreadFactory factory = new ThreadFactoryBuilder().setDaemon(true).setNameFormat("ViaFabric-%d").build();
        ASYNC_EXECUTOR = Executors.newFixedThreadPool(8, factory);
        EVENT_LOOP = new DefaultEventLoop(factory);
        EVENT_LOOP.submit(INIT_FUTURE::join); // https://github.com/ViaVersion/ViaFabric/issues/53 ugly workaround code but works tm
    }

    public static <S> LiteralArgumentBuilder<S> command(String commandName, SuggestionProvider<S> suggestionProvider) {
        return LiteralArgumentBuilder.<S>literal(commandName)
            .then(
                RequiredArgumentBuilder
                    .<S, String>argument("args", StringArgument.greedyString())
                    .executes(((ViaFabricCommandHandler) Via.getManager().getCommandHandler())::execute)
                    .suggests(suggestionProvider)
            )
            .executes(((ViaFabricCommandHandler) Via.getManager().getCommandHandler())::execute);
    }

    @Override
    public void onInitialize() {
        FabricPlatform platform = new FabricPlatform();

        Via.init(ViaManagerImpl.builder()
            .injector(new FabricInjector())
            .loader(new ViaFabricPlatformLoader())
            .commandHandler(new ViaFabricCommandHandler())
            .platform(platform).build());

        platform.getConf().reload();
        platform.installNativeVersionProvider();

        ViaManagerImpl manager = (ViaManagerImpl) Via.getManager();
        manager.init();

        ViaFabricProtocol.INSTANCE.initialize();
        ProtocolVersion.register(-2, "AUTO");

        FabricLoader.getInstance().getEntrypoints("viafabric:via_api_initialized", Runnable.class).forEach(Runnable::run);

        registerCommandsV1();

        config = new ViaFabricConfig(FabricLoader.getInstance().getConfigDir().resolve("ViaFabric")
            .resolve("viafabric.yml").toFile(), JLOGGER);

        manager.onServerLoaded();

        INIT_FUTURE.complete(null);
    }


    private void registerCommandsV1() {
        try {
            final ViaFabricCommandHandler handler = (ViaFabricCommandHandler) Via.getManager().getCommandHandler();
            final SuggestionProvider<CommandSourceStack> serverSuggestions = SuggestionProviders.serverOnly((_, ctx, builder) -> handler.suggestion(ctx, builder));
            CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> dispatcher.register(command("viaversion", serverSuggestions)));
            CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> dispatcher.register(command("viaver", serverSuggestions)));
            CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> dispatcher.register(command("vvfabric", serverSuggestions)));
            if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
                ClientCommandRegistrationCallback.EVENT.register((dispatcher, _) -> dispatcher.register(command("viafabricclient", handler::suggestion)));
            }
        } catch (NoClassDefFoundError ignored) {
            JLOGGER.info("Couldn't register command as Fabric Commands V1 isn't installed");
        }
    }
}
