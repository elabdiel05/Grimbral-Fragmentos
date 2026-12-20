package com.fovistudios.grimbral.item;

import com.fovistudios.grimbral.GrimbralMod;
import com.fovistudios.grimbral.world.GrimbralGlobalState;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class CorazonSangreItem extends Item {
    public CorazonSangreItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide() && entity.level().getServer() != null) {
            MinecraftServer server = entity.level().getServer();
            GrimbralGlobalState state = GrimbralGlobalState.get(server);
            if (!state.corazonSangreActivado) {
                state.corazonSangreActivado = true;
                state.setDirty();

                for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                    GrimbralMod.aplicarBuffCorazon(p);
                    p.displayClientMessage(Component.literal("§4§l[GRIMBRAL] §c" + entity.getName().getString()
                            + " ha consumido el Corazón de Sangre. ¡Todo el Sow recibe su poder!"), false);
                    p.playSound(SoundEvents.WITHER_SPAWN, 0.8F, 0.7F);
                }
            }
        }
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.literal("Fragmento del Grimbral - Sangre").withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC));
        tooltip.accept(Component.literal("Al comerlo: +2 Corazones y Fuerza I (<50% vida)").withStyle(ChatFormatting.RED));
        tooltip.accept(Component.literal("¡El efecto se aplica a TODO el servidor!").withStyle(ChatFormatting.GOLD));
    }
}