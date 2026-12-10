package com.finndog.moogs_paths.forge;

import com.finndog.moogs_paths.config.BundledPathNetworks;
import com.finndog.moogs_paths.platform.services.IPlatformHelper;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.serialization.Codec;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
//? if <26.4 {
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
//?}
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.forgespi.language.IModFileInfo;
import net.minecraftforge.registries.DataPackRegistryEvent;

import java.util.ArrayList;
import java.util.List;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * From Forge's 26.4 line each event has a bus of its own ({@code SomeEvent.BUS}), and {@link ModList}
 * is reached through static methods.
 */
public class ForgePlatformHelper implements IPlatformHelper {

    private final List<PendingDatapackRegistry<?>> pendingDatapackRegistries = new ArrayList<>();
    private boolean datapackRegistryListenerSubscribed = false;

    @Override
    public <T> void registerDatapackRegistry(ResourceKey<Registry<T>> key, Codec<T> codec) {
        pendingDatapackRegistries.add(new PendingDatapackRegistry<>(key, codec));
        if(!datapackRegistryListenerSubscribed) {
            datapackRegistryListenerSubscribed = true;
            //? if <26.4 {
            FMLJavaModLoadingContext.get().getModEventBus().addListener(this::onNewDatapackRegistry);
            //?} else {
            /*DataPackRegistryEvent.NewRegistry.BUS.addListener(this::onNewDatapackRegistry);
            *///?}
        }
    }

    private void onNewDatapackRegistry(DataPackRegistryEvent.NewRegistry event) {
        for(PendingDatapackRegistry<?> pending : pendingDatapackRegistries) {
            pending.register(event);
        }
    }

    private record PendingDatapackRegistry<T>(ResourceKey<Registry<T>> key, Codec<T> codec) {
        void register(DataPackRegistryEvent.NewRegistry event) {
            event.dataPackRegistry(key, codec, null);
        }
    }

    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public Set<ResourceLocation> bundledPathNetworks() {
        Set<ResourceLocation> ids = new HashSet<>();
        //? if <26.4 {
        for(IModFileInfo file : ModList.get().getModFiles()) {
        //?} else {
        /*for(IModFileInfo file : ModList.getModFiles()) {
        *///?}
            BundledPathNetworks.scanDataFolder(file.getFile().findResource("data"), ids);
        }
        return ids;
    }

    @Override
    public Optional<String> modName(String namespace) {
        //? if <26.4 {
        return ModList.get().getModContainerById(namespace).map(mod -> mod.getModInfo().getDisplayName());
        //?} else {
        /*return ModList.getModContainerById(namespace).map(mod -> mod.getModInfo().getDisplayName());
        *///?}
    }

    //? if <26.4 {
    @Override
    public void registerServerAboutToStartListener(Consumer<MinecraftServer> listener) {
        MinecraftForge.EVENT_BUS.addListener((ServerAboutToStartEvent event) -> listener.accept(event.getServer()));
    }

    @Override
    public void registerServerStartedListener(Consumer<MinecraftServer> listener) {
        MinecraftForge.EVENT_BUS.addListener((ServerStartedEvent event) -> listener.accept(event.getServer()));
    }

    @Override
    public void registerLevelLoadListener(Consumer<ServerLevel> listener) {
        MinecraftForge.EVENT_BUS.addListener((LevelEvent.Load event) -> {
            if(event.getLevel() instanceof ServerLevel level) listener.accept(level);
        });
    }

    @Override
    public void registerCommandListener(Consumer<CommandDispatcher<CommandSourceStack>> listener) {
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> listener.accept(event.getDispatcher()));
    }

    @Override
    public void registerChunkLoadListener(BiConsumer<ServerLevel, LevelChunk> listener) {
        MinecraftForge.EVENT_BUS.addListener((ChunkEvent.Load event) -> {
            if(!event.getLevel().isClientSide() && event.getLevel() instanceof ServerLevel sl && event.getChunk() instanceof LevelChunk lc) {
                listener.accept(sl, lc);
            }
        });
    }

    @Override
    public void registerServerTickEndListener(Consumer<MinecraftServer> listener) {
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) -> {
            if(event.phase == TickEvent.Phase.END) {
                listener.accept(event.getServer());
            }
        });
    }

    @Override
    public void registerServerStoppingListener(Consumer<MinecraftServer> listener) {
        MinecraftForge.EVENT_BUS.addListener((ServerStoppingEvent event) -> listener.accept(event.getServer()));
    }
    //?} else {
    /*@Override
    public void registerServerAboutToStartListener(Consumer<MinecraftServer> listener) {
        ServerAboutToStartEvent.BUS.addListener(event -> listener.accept(event.getServer()));
    }

    @Override
    public void registerServerStartedListener(Consumer<MinecraftServer> listener) {
        ServerStartedEvent.BUS.addListener(event -> listener.accept(event.getServer()));
    }

    @Override
    public void registerLevelLoadListener(Consumer<ServerLevel> listener) {
        LevelEvent.Load.BUS.addListener(event -> {
            if(event.getLevel() instanceof ServerLevel level) listener.accept(level);
        });
    }

    @Override
    public void registerCommandListener(Consumer<CommandDispatcher<CommandSourceStack>> listener) {
        RegisterCommandsEvent.BUS.addListener(event -> listener.accept(event.getDispatcher()));
    }

    @Override
    public void registerChunkLoadListener(BiConsumer<ServerLevel, LevelChunk> listener) {
        ChunkEvent.Load.BUS.addListener(event -> {
            if(!event.getLevel().isClientSide() && event.getLevel() instanceof ServerLevel sl && event.getChunk() instanceof LevelChunk lc) {
                listener.accept(sl, lc);
            }
        });
    }

    @Override
    public void registerServerTickEndListener(Consumer<MinecraftServer> listener) {
        TickEvent.ServerTickEvent.Post.BUS.addListener(event -> listener.accept(event.server()));
    }

    @Override
    public void registerServerStoppingListener(Consumer<MinecraftServer> listener) {
        ServerStoppingEvent.BUS.addListener(event -> listener.accept(event.getServer()));
    }
    *///?}
}
