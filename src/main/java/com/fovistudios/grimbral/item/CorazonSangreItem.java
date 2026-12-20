package com.fovistudios.grimbral.item;

import com.fovistudios.grimbral.GrimbralMod;
import com.fovistudios.grimbral.world.GrimbralGlobalState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

import java.util.List;

public class CorazonSangreItem extends Item {
    public CorazonSangreItem(Settings settings) {
        super(settings);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (!world.isClient && user.getServer() != null) {
            MinecraftServer server = user.getServer();
            GrimbralGlobalState state = GrimbralGlobalState.get(server);
            if (!state.corazonSangreActivado) {
                state.corazonSangreActivado = true;
                state.markDirty();

                for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                    GrimbralMod.aplicarBuffCorazon(p);
                    p.sendMessage(Text.literal("§4§l[GRIMBRAL] §c" + user.getName().getString()
                            + " ha consumido el Corazón de Sangre. ¡Todo el Sow recibe su poder!"), false);
                    p.playSoundToPlayer(SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.MASTER, 0.8F, 0.7F);
                }
            }
        }
        return super.finishUsing(stack, world, user);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.literal("Fragmento del Grimbral - Sangre").formatted(Formatting.DARK_RED, Formatting.ITALIC));
        tooltip.add(Text.literal("Al comerlo: +2 Corazones y Fuerza I (<50% vida)").formatted(Formatting.RED));
        tooltip.add(Text.literal("¡El efecto se aplica a TODO el servidor!").formatted(Formatting.GOLD));
    }
}
