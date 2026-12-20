package com.fovistudios.grimbral;

import com.fovistudios.grimbral.item.CorazonSangreItem;
import com.fovistudios.grimbral.item.EspadaOscuridadItem;
import com.fovistudios.grimbral.item.LatigoLuzItem;
import com.fovistudios.grimbral.world.GrimbralGlobalState;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

import java.util.function.Function;

public class GrimbralMod implements ModInitializer {
    public static final String MOD_ID = "grimbral";
    private static final Identifier HEART_BUFF_ID = Identifier.of(MOD_ID, "corazon_sangre_vida");

    public static final Item FRAGMENTO_LUZ = register("fragmento_luz", Item::new, new Item.Settings().rarity(Rarity.RARE));
    public static final Item FRAGMENTO_OSCURIDAD = register("fragmento_oscuridad", Item::new, new Item.Settings().rarity(Rarity.RARE));
    public static final Item FRAGMENTO_SANGRE = register("fragmento_sangre", Item::new, new Item.Settings().rarity(Rarity.RARE));

    public static final Item LATIGO_PARTIDO = register("latigo_partido", Item::new, new Item.Settings()
            .maxCount(1)
            .attributeModifiers(AttributeModifiersComponent.builder()
                    .add(EntityAttributes.ATTACK_DAMAGE,
                            new EntityAttributeModifier(Identifier.of(MOD_ID, "base_damage"), 2.0, EntityAttributeModifier.Operation.ADD_VALUE),
                            AttributeModifierSlot.MAINHAND)
                    .build()));

    public static final Item ESPADA_PARTIDA = register("espada_partida", Item::new, new Item.Settings()
            .maxCount(1)
            .attributeModifiers(AttributeModifiersComponent.builder()
                    .add(EntityAttributes.ATTACK_DAMAGE,
                            new EntityAttributeModifier(Identifier.of(MOD_ID, "base_damage"), 2.0, EntityAttributeModifier.Operation.ADD_VALUE),
                            AttributeModifierSlot.MAINHAND)
                    .build()));

    public static final Item CORAZON_VACIO = register("corazon_vacio", Item::new, new Item.Settings().maxCount(1));

    public static final Item LATIGO_LUZ = register("latigo_luz", LatigoLuzItem::new, new Item.Settings()
            .maxDamage(2500)
            .rarity(Rarity.EPIC)
            .attributeModifiers(AttributeModifiersComponent.builder()
                    .add(EntityAttributes.ATTACK_DAMAGE,
                            new EntityAttributeModifier(Identifier.of(MOD_ID, "latigo_damage"), 6.0, EntityAttributeModifier.Operation.ADD_VALUE),
                            AttributeModifierSlot.MAINHAND)
                    .add(EntityAttributes.ATTACK_SPEED,
                            new EntityAttributeModifier(Identifier.of(MOD_ID, "latigo_speed"), -1.8, EntityAttributeModifier.Operation.ADD_VALUE),
                            AttributeModifierSlot.MAINHAND)
                    .add(EntityAttributes.ENTITY_INTERACTION_RANGE,
                            new EntityAttributeModifier(Identifier.of(MOD_ID, "latigo_reach"), 1.5, EntityAttributeModifier.Operation.ADD_VALUE),
                            AttributeModifierSlot.MAINHAND)
                    .build()));

    public static final Item ESPADA_OSCURIDAD = register("espada_oscuridad", EspadaOscuridadItem::new, new Item.Settings()
            .maxDamage(2500)
            .rarity(Rarity.EPIC)
            .attributeModifiers(AttributeModifiersComponent.builder()
                    .add(EntityAttributes.ATTACK_DAMAGE,
                            new EntityAttributeModifier(Identifier.of(MOD_ID, "espada_damage"), 9.5, EntityAttributeModifier.Operation.ADD_VALUE),
                            AttributeModifierSlot.MAINHAND)
                    .add(EntityAttributes.ATTACK_SPEED,
                            new EntityAttributeModifier(Identifier.of(MOD_ID, "espada_speed"), -2.7, EntityAttributeModifier.Operation.ADD_VALUE),
                            AttributeModifierSlot.MAINHAND)
                    .build()));

    public static final Item CORAZON_SANGRE = register("corazon_sangre", CorazonSangreItem::new, new Item.Settings()
            .maxCount(1)
            .rarity(Rarity.EPIC)
            .food(new FoodComponent.Builder().alwaysEdible().nutrition(6).saturationModifier(1.2F).build()));

    public static final ItemGroup GRIMBRAL_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            Identifier.of(MOD_ID, "grimbral_group"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(CORAZON_SANGRE))
                    .displayName(Text.translatable("itemGroup.grimbral.fragmentos"))
                    .entries((displayContext, entries) -> {
                        entries.add(FRAGMENTO_LUZ);
                        entries.add(FRAGMENTO_OSCURIDAD);
                        entries.add(FRAGMENTO_SANGRE);
                        entries.add(LATIGO_PARTIDO);
                        entries.add(ESPADA_PARTIDA);
                        entries.add(CORAZON_VACIO);
                        entries.add(LATIGO_LUZ);
                        entries.add(ESPADA_OSCURIDAD);
                        entries.add(CORAZON_SANGRE);
                    })
                    .build()
    );

    private static Item register(String name, Function<Item.Settings, Item> factory, Item.Settings settings) {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, name));
        return Registry.register(Registries.ITEM, key, factory.apply(settings.registryKey(key)));
    }

    public static void aplicarBuffCorazon(ServerPlayerEntity player) {
        EntityAttributeInstance attr = player.getAttributeInstance(EntityAttributes.MAX_HEALTH);
        if (attr != null && !attr.hasModifier(HEART_BUFF_ID)) {
            attr.addPersistentModifier(new EntityAttributeModifier(
                    HEART_BUFF_ID, 4.0, EntityAttributeModifier.Operation.ADD_VALUE));
        }
    }

    @Override
    public void onInitialize() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (GrimbralGlobalState.get(server).corazonSangreActivado) {
                aplicarBuffCorazon(handler.getPlayer());
            }
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            if (GrimbralGlobalState.get(newPlayer.getServer()).corazonSangreActivado) {
                aplicarBuffCorazon(newPlayer);
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 20 != 0) return;
            if (!GrimbralGlobalState.get(server).corazonSangreActivado) return;

            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                if (p.getHealth() <= p.getMaxHealth() * 0.5F) {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 40, 0, true, false, true));
                }
            }
        });
    }
}
