package com.fovistudios.grimbral;

import com.fovistudios.grimbral.item.CorazonSangreItem;
import com.fovistudios.grimbral.item.EspadaOscuridadItem;
import com.fovistudios.grimbral.item.LatigoLuzItem;
import com.fovistudios.grimbral.world.GrimbralGlobalState;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import java.util.function.Function;

public class GrimbralMod implements ModInitializer {
    public static final String MOD_ID = "grimbral";
    private static final Identifier HEART_BUFF_ID = Identifier.fromNamespaceAndPath(MOD_ID, "corazon_sangre_vida");

    public static final Item FRAGMENTO_LUZ = register("fragmento_luz", Item::new, new Item.Properties().rarity(Rarity.RARE));
    public static final Item FRAGMENTO_OSCURIDAD = register("fragmento_oscuridad", Item::new, new Item.Properties().rarity(Rarity.RARE));
    public static final Item FRAGMENTO_SANGRE = register("fragmento_sangre", Item::new, new Item.Properties().rarity(Rarity.RARE));

    public static final Item LATIGO_PARTIDO = register("latigo_partido", Item::new, new Item.Properties()
            .stacksTo(1)
            .attributes(ItemAttributeModifiers.builder()
                    .add(Attributes.ATTACK_DAMAGE,
                            new AttributeModifier(Identifier.fromNamespaceAndPath(MOD_ID, "base_damage"), 2.0, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .build()));

    public static final Item ESPADA_PARTIDA = register("espada_partida", Item::new, new Item.Properties()
            .stacksTo(1)
            .attributes(ItemAttributeModifiers.builder()
                    .add(Attributes.ATTACK_DAMAGE,
                            new AttributeModifier(Identifier.fromNamespaceAndPath(MOD_ID, "base_damage"), 2.0, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .build()));

    public static final Item CORAZON_VACIO = register("corazon_vacio", Item::new, new Item.Properties().stacksTo(1));

    public static final Item LATIGO_LUZ = register("latigo_luz", LatigoLuzItem::new, new Item.Properties()
            .durability(2500)
            .rarity(Rarity.EPIC)
            .attributes(ItemAttributeModifiers.builder()
                    .add(Attributes.ATTACK_DAMAGE,
                            new AttributeModifier(Identifier.fromNamespaceAndPath(MOD_ID, "latigo_damage"), 6.0, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .add(Attributes.ATTACK_SPEED,
                            new AttributeModifier(Identifier.fromNamespaceAndPath(MOD_ID, "latigo_speed"), -1.8, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .add(Attributes.ENTITY_INTERACTION_RANGE,
                            new AttributeModifier(Identifier.fromNamespaceAndPath(MOD_ID, "latigo_reach"), 1.5, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .build()));

    public static final Item ESPADA_OSCURIDAD = register("espada_oscuridad", EspadaOscuridadItem::new, new Item.Properties()
            .durability(2500)
            .rarity(Rarity.EPIC)
            .attributes(ItemAttributeModifiers.builder()
                    .add(Attributes.ATTACK_DAMAGE,
                            new AttributeModifier(Identifier.fromNamespaceAndPath(MOD_ID, "espada_damage"), 9.5, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .add(Attributes.ATTACK_SPEED,
                            new AttributeModifier(Identifier.fromNamespaceAndPath(MOD_ID, "espada_speed"), -2.7, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .build()));

    public static final Item CORAZON_SANGRE = register("corazon_sangre", CorazonSangreItem::new, new Item.Properties()
            .stacksTo(1)
            .rarity(Rarity.EPIC)
            .food(new FoodProperties.Builder().alwaysEdible().nutrition(6).saturationModifier(1.2F).build()));

    public static final CreativeModeTab GRIMBRAL_TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(MOD_ID, "grimbral_group"),
            FabricCreativeModeTab.builder()
                    .icon(() -> new ItemStack(CORAZON_SANGRE))
                    .title(Component.translatable("itemGroup.grimbral.fragmentos"))
                    .displayItems((params, output) -> {
                        output.accept(FRAGMENTO_LUZ);
                        output.accept(FRAGMENTO_OSCURIDAD);
                        output.accept(FRAGMENTO_SANGRE);
                        output.accept(LATIGO_PARTIDO);
                        output.accept(ESPADA_PARTIDA);
                        output.accept(CORAZON_VACIO);
                        output.accept(LATIGO_LUZ);
                        output.accept(ESPADA_OSCURIDAD);
                        output.accept(CORAZON_SANGRE);
                    })
                    .build()
    );

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    }

    public static void aplicarBuffCorazon(ServerPlayer player) {
        AttributeInstance attr = player.getAttribute(Attributes.MAX_HEALTH);
        if (attr != null && !attr.hasModifier(HEART_BUFF_ID)) {
            attr.addPermanentModifier(new AttributeModifier(
                    HEART_BUFF_ID, 4.0, AttributeModifier.Operation.ADD_VALUE));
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
            if (GrimbralGlobalState.get(newPlayer.level().getServer()).corazonSangreActivado) {
                aplicarBuffCorazon(newPlayer);
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 20 != 0) return;
            if (!GrimbralGlobalState.get(server).corazonSangreActivado) return;

            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                if (p.getHealth() <= p.getMaxHealth() * 0.5F) {
                    p.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 40, 0, true, false, true));
                }
            }
        });
    }
}