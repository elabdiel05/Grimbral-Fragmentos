package com.fovistudios.grimbral.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.function.Consumer;

public class EspadaOscuridadItem extends Item {
    public EspadaOscuridadItem(Properties properties) {
        super(properties);
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0));
        super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            AABB area = player.getBoundingBox().inflate(5.0);
            List<Entity> targets = level.getEntities(player, area, e -> e instanceof LivingEntity);

            for (Entity e : targets) {
                if (e instanceof LivingEntity living) {
                    living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0));
                }
            }

            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, player.getX(), player.getY() + 1.0, player.getZ(), 35, 2.5, 0.8, 2.5, 0.03);
            serverLevel.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 40, 2.5, 1.0, 2.5, 0.15);

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.PLAYERS, 0.7F, 0.6F);
            player.getCooldowns().addCooldown(stack, 240);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.literal("Fragmento del Grimbral - Oscuridad").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));
        tooltip.accept(Component.literal("Pasivo: Wither y Lentitud al golpear").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.accept(Component.literal("Clic derecho: Estallido de sombra (12s)").withStyle(ChatFormatting.GRAY));
    }
}