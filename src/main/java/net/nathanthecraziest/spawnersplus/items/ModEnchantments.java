package net.nathanthecraziest.spawnersplus.items;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.nathanthecraziest.spawnersplus.SpawnersPlus;
public class ModEnchantments {
    public static final ResourceKey<Enchantment> SOUL_STEALING = ResourceKey.create(Registries.ENCHANTMENT,
            Identifier.fromNamespaceAndPath(SpawnersPlus.MOD_ID, "soul_stealing"));
    public static void registerModEnchantments() { }
}
