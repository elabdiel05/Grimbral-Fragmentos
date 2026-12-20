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
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Consumer;

public class LatigoLuzItem extends Item {
    public LatigoLuzItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            Vec3 look = player.getLookAngle().normalize();
            Vec3 start = player.getEyePosition();

            for (int i = 1; i <= 6; i++) {
                Vec3 p = start.add(look.scale(i));
                serverLevel.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 4, 0.15, 0.15, 0.15, 0.02);
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 2, 0.2, 0.2, 0.2, 0.05);
            }

            AABB area = player.getBoundingBox().expandTowards(look.scale(6.0)).inflate(1.8);
            List<Entity> targets = level.getEntities(player, area, e -> e instanceof LivingEntity);

            for (Entity e : targets) {
                if (e instanceof LivingEntity living) {
                    living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                    living.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0));
                    Vec3 knock = living.position().subtract(player.position()).normalize().scale(0.75);
                    living.push(knock.x, 0.25, knock.z);
                    living.hurtMarked = true;
                }
            }

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.6F, 1.8F);
            player.getCooldowns().addCooldown(stack, 200);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.literal("Fragmento del Grimbral - Luz").withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC));
        tooltip.accept(Component.literal("Clic derecho: Chasquido cegador (10s)").withStyle(ChatFormatting.YELLOW));
    }
}