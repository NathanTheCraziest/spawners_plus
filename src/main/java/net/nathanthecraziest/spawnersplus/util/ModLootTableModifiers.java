package net.nathanthecraziest.spawnersplus.util;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.nathanthecraziest.spawnersplus.config.SpawnersPlusConfig;
import net.nathanthecraziest.spawnersplus.items.ModEnchantments;
import net.nathanthecraziest.spawnersplus.items.ModItems;

public class ModLootTableModifiers {
    private static final Map<String, Item> SOULS = Map.ofEntries(
            Map.entry("zombie", ModItems.ZOMBIE_SOUL), Map.entry("skeleton", ModItems.SKELETON_SOUL),
            Map.entry("spider", ModItems.SPIDER_SOUL), Map.entry("cave_spider", ModItems.CAVE_SPIDER_SOUL),
            Map.entry("blaze", ModItems.BLAZE_SOUL), Map.entry("magma_cube", ModItems.MAGMA_CUBE_SOUL),
            Map.entry("stray", ModItems.STRAY_SOUL), Map.entry("wither_skeleton", ModItems.WITHER_SKELETON_SOUL),
            Map.entry("husk", ModItems.HUSK_SOUL), Map.entry("drowned", ModItems.DROWNED_SOUL),
            Map.entry("creeper", ModItems.CREEPER_SOUL));
    private static final Set<ResourceKey<LootTable>> BUILTIN = ConcurrentHashMap.newKeySet();

    public static void modifyLootTables() {
        LootTableEvents.MODIFY.register((key, builder, source, registries) -> {
            if (source.isBuiltin()) BUILTIN.add(key); else BUILTIN.remove(key);
        });
        LootTableEvents.MODIFY_DROPS.register((table, context, drops) -> {
            var key = table.unwrapKey().orElse(null);
            if (key == null || !BUILTIN.contains(key)) return;
            var id = key.identifier();
            if (!id.getNamespace().equals("minecraft") || !id.getPath().startsWith("entities/")) return;
            String mob = id.getPath().substring("entities/".length());
            Item soul = SOULS.get(mob);
            if (soul == null) return;
            var killer = context.getOptional(LootContextParams.ATTACKING_ENTITY);
            var enchantment = context.getResolver().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(ModEnchantments.SOUL_STEALING);
            if (killer instanceof LivingEntity living
                    && EnchantmentHelper.getItemEnchantmentLevel(enchantment, living.getMainHandItem()) > 0
                    && context.getRandom().nextFloat() < getConfigDropRate(mob)) {
                drops.add(new ItemStack(soul));
            }
        });
    }
    public static float getConfigDropRate(String key) {
        return Math.min(1f, SpawnersPlusConfig.getFloatValue(key + "_soul"));
    }
}
