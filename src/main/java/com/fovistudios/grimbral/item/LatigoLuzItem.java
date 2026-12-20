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
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

public class LatigoLuzItem extends Item {
    public LatigoLuzItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            Vec3d look = user.getRotationVec(1.0F).normalize();
            Vec3d start = user.getEyePos();

            for (int i = 1; i <= 6; i++) {
                Vec3d p = start.add(look.multiply(i));
                serverWorld.spawnParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 4, 0.15, 0.15, 0.15, 0.02);
                serverWorld.spawnParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 2, 0.2, 0.2, 0.2, 0.05);
            }

            Box area = user.getBoundingBox().stretch(look.multiply(6.0)).expand(1.8);
            List<Entity> targets = world.getOtherEntities(user, area, e -> e instanceof LivingEntity);

            for (Entity e : targets) {
                if (e instanceof LivingEntity living) {
                    living.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 60, 0));
                    living.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 120, 0));
                    Vec3d knock = living.getPos().subtract(user.getPos()).normalize().multiply(0.75);
                    living.addVelocity(knock.x, 0.25, knock.z);
                    living.velocityModified = true;
                }
            }

            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.PLAYERS, 0.6F, 1.8F);
            user.getItemCooldownManager().set(stack, 200);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.literal("Fragmento del Grimbral - Luz").formatted(Formatting.GOLD, Formatting.ITALIC));
        tooltip.add(Text.literal("Clic derecho: Chasquido cegador (10s)").formatted(Formatting.YELLOW));
    }
}
