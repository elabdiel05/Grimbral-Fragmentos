package com.fovistudios.grimbral.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.List;

public class EspadaOscuridadItem extends Item {
    public EspadaOscuridadItem(Settings settings) {
        super(settings);
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 60, 0));
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 0));
        return super.postHit(stack, target, attacker);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            Box area = user.getBoundingBox().expand(5.0);
            List<Entity> targets = world.getOtherEntities(user, area, e -> e instanceof LivingEntity);

            for (Entity e : targets) {
                if (e instanceof LivingEntity living) {
                    living.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 100, 0));
                }
            }

            serverWorld.spawnParticles(ParticleTypes.LARGE_SMOKE, user.getX(), user.getY() + 1.0, user.getZ(), 35, 2.5, 0.8, 2.5, 0.03);
            serverWorld.spawnParticles(ParticleTypes.PORTAL, user.getX(), user.getY() + 1.0, user.getZ(), 40, 2.5, 1.0, 2.5, 0.15);

            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.ENTITY_WARDEN_SONIC_CHARGE, SoundCategory.PLAYERS, 0.7F, 0.6F);
            user.getItemCooldownManager().set(stack, 240);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.literal("Fragmento del Grimbral - Oscuridad").formatted(Formatting.DARK_PURPLE, Formatting.ITALIC));
        tooltip.add(Text.literal("Pasivo: Wither y Lentitud al golpear").formatted(Formatting.LIGHT_PURPLE));
        tooltip.add(Text.literal("Clic derecho: Estallido de sombra (12s)").formatted(Formatting.GRAY));
    }
}
