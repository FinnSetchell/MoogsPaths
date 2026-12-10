package com.finndog.moogs_paths.forge;

import com.finndog.moogs_paths.Constants;
import com.finndog.moogs_paths.MoogsPathsCommon;
//? if cloth_config {
import com.finndog.moogs_paths.forge.client.MoogsPathsForgeClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
//?}
import com.finndog.moogs_paths.world.MoogsPathsRegistries;
import com.finndog.moogs_paths.world.PathChunkFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
//? if <26.4 {
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.ForgeRegistries;
//?} else {
/*import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
*///?}
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;

/**
 * Forge's 26.4 line hands the mod its group of mod buses through the constructor, and gives each
 * other event a bus of its own (see {@link ForgePlatformHelper}).
 */
@Mod(Constants.MOD_ID)
public class MoogsPathsForge {

    //? if <26.4 {
    public MoogsPathsForge() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();

        DeferredRegister<Feature<?>> features = DeferredRegister.create(ForgeRegistries.FEATURES, Constants.MOD_ID);
        features.register(MoogsPathsRegistries.PATH_GEN_ID.getPath(), () -> new PathChunkFeature(NoneFeatureConfiguration.CODEC));
        features.register(bus);
    //?} else {
    /*public MoogsPathsForge(FMLJavaModLoadingContext context) {
        // From 26.3 a feature type is registered as its codec; the feature itself is data (worldgen/feature).
        DeferredRegister<MapCodec<? extends Feature>> features = DeferredRegister.create(Registries.FEATURE_TYPE, Constants.MOD_ID);
        features.register(MoogsPathsRegistries.PATH_GEN_ID.getPath(), () -> PathChunkFeature.CODEC);
        features.register(context.getModBusGroup());
    *///?}

        MoogsPathsCommon.init();
        //? if cloth_config {
        if(FMLEnvironment.dist == Dist.CLIENT) MoogsPathsForgeClient.registerConfigScreen();
        //?}
    }
}
