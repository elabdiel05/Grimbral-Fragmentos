package com.fovistudios.grimbral.world;

import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public class GrimbralGlobalState extends SavedData {
    public boolean corazonSangreActivado = false;

    public static final Codec<GrimbralGlobalState> CODEC = Codec.BOOL.fieldOf("corazonSangreActivado")
            .xmap(GrimbralGlobalState::new, state -> state.corazonSangreActivado)
            .codec();

    public static final SavedDataType<GrimbralGlobalState> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("grimbral", "global_state"),
            GrimbralGlobalState::new,
            CODEC,
            null
    );

    public GrimbralGlobalState() {}

    public GrimbralGlobalState(boolean activado) {
        this.corazonSangreActivado = activado;
    }

    public static GrimbralGlobalState get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }
}