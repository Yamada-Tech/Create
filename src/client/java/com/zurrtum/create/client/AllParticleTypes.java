package com.zurrtum.create.client;

import com.zurrtum.create.client.infrastructure.particle.*;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;

import static com.zurrtum.create.AllParticleTypes.*;

public class AllParticleTypes {
    public static void register() {
        ParticleProviderRegistry providers = ParticleProviderRegistry.getInstance();
        providers.register(ROTATION_INDICATOR, spriteSet -> new RotationIndicatorParticle.Factory(spriteSet));
        providers.register(AIR_FLOW, spriteSet -> new AirFlowParticle.Factory(spriteSet));
        providers.register(AIR, spriteSet -> new AirParticle.Factory(spriteSet));
        providers.register(STEAM_JET, spriteSet -> new SteamJetParticle.Factory(spriteSet));
        providers.register(CUBE, spriteSet -> new CubeParticle.Factory());
        providers.register(FLUID_PARTICLE, spriteSet -> new FluidParticle.Factory());
        providers.register(BASIN_FLUID, spriteSet -> new BasinFluidParticle.Factory());
        providers.register(WIFI, BasicParticleFactory::wifi);
        providers.register(SOUL, BasicParticleFactory::soul);
        providers.register(SOUL_BASE, BasicParticleFactory::soulBase);
        providers.register(SOUL_PERIMETER, BasicParticleFactory::soul);
        providers.register(SOUL_EXPANDING_PERIMETER, BasicParticleFactory::soul);
    }
}
