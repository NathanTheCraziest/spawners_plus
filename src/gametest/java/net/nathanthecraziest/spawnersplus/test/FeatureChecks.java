package net.nathanthecraziest.spawnersplus.test;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.minecraft.world.phys.*;
import net.minecraft.nbt.*;
import net.minecraft.util.*;
import net.nathanthecraziest.spawnersplus.blocks.ModBlocks;
import net.nathanthecraziest.spawnersplus.items.*;
import net.nathanthecraziest.spawnersplus.config.SpawnersPlusConfig;
import net.nathanthecraziest.spawnersplus.util.ModLootTableModifiers;

public class FeatureChecks {
    static void check(boolean ok, String message) { if (!ok) throw new AssertionError(message); }
    static Identifier id(String name) { return Identifier.fromNamespaceAndPath("spawnersplus", name); }
    static ItemStack craft(ServerLevel level, Item outer, Item center, Item expected) {
        var slots = new ArrayList<ItemStack>();
        for (int i=0;i<9;i++) slots.add(i==4 ? (center==null ? ItemStack.EMPTY : new ItemStack(center)) : new ItemStack(outer));
        var input = CraftingInput.of(3,3,slots);
        var recipe = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING,input,level).orElseThrow();
        var result = recipe.value().assemble(input);
        check(result.is(expected) && result.getCount()==1, "Recipe result " + expected);
        return result;
    }
    static void recipes(ServerLevel level) {
        craft(level,ModItems.SPAWNER_FRAGMENT,null,ModBlocks.INACTIVE_SPAWNER.asItem());
        craft(level,ModItems.SPAWNER_FRAGMENT,Items.TOTEM_OF_UNDYING,ModItems.SPAWNER_SILENCER);
        craft(level,Items.HEART_OF_THE_SEA,ModItems.ZOMBIE_SOUL,ModItems.DROWNED_SOUL);
        craft(level,Items.POWDER_SNOW_BUCKET,ModItems.SKELETON_SOUL,ModItems.STRAY_SOUL);
        craft(level,Items.NETHER_STAR,ModItems.SKELETON_SOUL,ModItems.WITHER_SKELETON_SOUL);
    }
    static SpawnerBlockEntity activate(ServerLevel level, ServerPlayer player, BlockPos pos) {
        level.setBlock(pos,Blocks.AIR.defaultBlockState(),3);
        level.setBlock(pos.below(),Blocks.STONE.defaultBlockState(),3);
        var inactive = craft(level,ModItems.SPAWNER_FRAGMENT,null,ModBlocks.INACTIVE_SPAWNER.asItem());
        player.setItemInHand(InteractionHand.MAIN_HAND,inactive);
        inactive.useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos.below()),Direction.UP,pos.below(),false)));
        check(level.getBlockState(pos).is(ModBlocks.INACTIVE_SPAWNER),"Crafted inactive spawner can be placed");
        var soul = new ItemStack(ModItems.ZOMBIE_SOUL,2);
        player.setItemInHand(InteractionHand.MAIN_HAND,soul);
        var result = soul.useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false)));
        check(result.consumesAction(),"Soul use must succeed");
        check(soul.getCount()==1,"Soul consumes exactly one");
        check(level.getBlockEntity(pos) instanceof SpawnerBlockEntity,"Soul activates spawner");
        var spawner = (SpawnerBlockEntity)level.getBlockEntity(pos);
        var tag = spawner.saveCustomOnly(level.registryAccess());
        check(tag.getCompoundOrEmpty("SpawnData").getCompoundOrEmpty("entity").getStringOr("id", "").equals("minecraft:zombie"),"Spawner stores zombie type");
        // Normal and trial spawners must reject souls without consuming one.
        soul.useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false)));
        check(soul.getCount()==1,"Cannot retune active spawner");
        var trial = pos.offset(3,0,0); level.setBlock(trial,Blocks.TRIAL_SPAWNER.defaultBlockState(),3);
        soul.useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(trial),Direction.UP,trial,false)));
        check(soul.getCount()==1 && level.getBlockState(trial).is(Blocks.TRIAL_SPAWNER),"Trial spawner unchanged");
        level.setBlock(trial,Blocks.AIR.defaultBlockState(),3);
        return spawner;
    }
    static void spawning(ServerLevel level, ServerPlayer player, BlockPos pos) {
        for (int x=-5;x<=5;x++) for (int z=-5;z<=5;z++) {
            level.setBlock(pos.offset(x,-1,z),Blocks.STONE.defaultBlockState(),3);
            for(int y=0;y<=3;y++) level.setBlock(pos.offset(x,y,z),Blocks.AIR.defaultBlockState(),3);
        }
        var spawner = activate(level,player,pos);
        var fragments = Block.getDrops(spawner.getBlockState(),level,pos,spawner,player,new ItemStack(Items.DIAMOND_PICKAXE));
        check(fragments.stream().anyMatch(stack->stack.is(ModItems.SPAWNER_FRAGMENT)),"Mining spawner drops fragments");
        var inactiveDrops = Block.getDrops(ModBlocks.INACTIVE_SPAWNER.defaultBlockState(),level,pos,null,player,new ItemStack(Items.DIAMOND_PICKAXE));
        check(inactiveDrops.stream().anyMatch(stack->stack.is(ModBlocks.INACTIVE_SPAWNER.asItem())),"Inactive spawner drops itself");
        var data = spawner.saveCustomOnly(level.registryAccess());
        data.putShort("Delay",(short)0);
        var entity = new CompoundTag();entity.putString("id","minecraft:zombie");
        data.store("SpawnData", SpawnData.CODEC,new SpawnData(entity,
                Optional.of(new SpawnData.CustomSpawnRules(new InclusiveRange<>(0,15),new InclusiveRange<>(0,15))),Optional.empty()));
        spawner.getSpawner().load(level,pos,TagValueInput.create(ProblemReporter.DISCARDING,level.registryAccess(),data));
        level.getServer().setDifficulty(Difficulty.NORMAL,true);
        player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(ModItems.SPAWNER_SILENCER));
        for(int i=0;i<40;i++) spawner.getSpawner().serverTick(level,pos);
        check(level.getEntities(EntityTypes.ZOMBIE,new AABB(pos).inflate(6),Entity::isAlive).isEmpty(),"Held silencer prevents spawning");
        player.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        player.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(ModItems.SPAWNER_SILENCER));
        for(int i=0;i<40;i++) spawner.getSpawner().serverTick(level,pos);
        check(level.getEntities(EntityTypes.ZOMBIE,new AABB(pos).inflate(6),Entity::isAlive).isEmpty(),"Offhand silencer prevents spawning");
        player.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
        for(int i=0;i<500 && level.getEntities(EntityTypes.ZOMBIE,new AABB(pos).inflate(6),Entity::isAlive).isEmpty();i++) spawner.getSpawner().serverTick(level,pos);
        check(!level.getEntities(EntityTypes.ZOMBIE,new AABB(pos).inflate(6),Entity::isAlive).isEmpty(),"Activated spawner produces zombies after removing silencer");
    }
    static void loot(ServerLevel level, ServerPlayer player) {
        var enchant = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(ModEnchantments.SOUL_STEALING);
        var sword = new ItemStack(Items.DIAMOND_SWORD);sword.enchant(enchant,1);player.setItemInHand(InteractionHand.MAIN_HAND,sword);
        var zombie = EntityTypes.ZOMBIE.create(level,EntitySpawnReason.COMMAND);
        var params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY,zombie)
                .withParameter(LootContextParams.ORIGIN,player.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE,level.damageSources().playerAttack(player))
                .withParameter(LootContextParams.ATTACKING_ENTITY,player).create(LootContextParamSets.ENTITY);
        var table = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE,Identifier.withDefaultNamespace("entities/zombie")));
        float old = SpawnersPlusConfig.getFloatValue("zombie_soul");
        try {
            var field = SpawnersPlusConfig.class.getDeclaredField("DROP_RATE");field.setAccessible(true);
            @SuppressWarnings("unchecked") var rates = (Map<String,Float>)field.get(null);
            rates.put("zombie_soul",2f);
            check(ModLootTableModifiers.getConfigDropRate("zombie")==1f,"Drop chance caps at one");
            check(table.getRandomItems(params).stream().anyMatch(s->s.is(ModItems.ZOMBIE_SOUL)),"Enchanted kill drops soul at guaranteed rate");
            rates.put("zombie_soul",0f);
            check(table.getRandomItems(params).stream().noneMatch(s->s.is(ModItems.ZOMBIE_SOUL)),"Zero rate disables souls");
            rates.put("zombie_soul",1f);player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.DIAMOND_SWORD));
            check(table.getRandomItems(params).stream().noneMatch(s->s.is(ModItems.ZOMBIE_SOUL)),"Unenchanted kill cannot drop soul");
        } catch(ReflectiveOperationException e) { throw new AssertionError(e); }
        finally {
            try {
                var field = SpawnersPlusConfig.class.getDeclaredField("DROP_RATE");field.setAccessible(true);
                @SuppressWarnings("unchecked") var rates = (Map<String,Float>)field.get(null);
                rates.put("zombie_soul",old);
            } catch(ReflectiveOperationException e) { throw new AssertionError(e); }
        }
    }
}
