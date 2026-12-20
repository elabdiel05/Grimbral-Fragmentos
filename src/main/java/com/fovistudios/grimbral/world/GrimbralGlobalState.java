package com.fovistudios.grimbral.world;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

public class GrimbralGlobalState extends PersistentState {
    private static final String NAME = "grimbral_global_state";
    public boolean corazonSangreActivado = false;

    public GrimbralGlobalState() {}

    public static GrimbralGlobalState createFromNbt(NbtCompound tag, RegistryWrapper.WrapperLookup registries) {
        GrimbralGlobalState state = new GrimbralGlobalState();
        state.corazonSangreActivado = tag.getBoolean("corazonSangreActivado");
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        nbt.putBoolean("corazonSangreActivado", corazonSangreActivado);
        return nbt;
    }

    public static GrimbralGlobalState get(MinecraftServer server) {
        return server.getWorld(World.OVERWORLD)
                .getPersistentStateManager()
                .getOrCreate(
                        new PersistentState.Type<>(
                                GrimbralGlobalState::new,
                                GrimbralGlobalState::createFromNbt,
                                null
                        ),
                        NAME
                );
    }
}
