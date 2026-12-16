package net.nathanthecraziest.spawnersplus.items.souls;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.nathanthecraziest.spawnersplus.blocks.ModBlocks;
import java.util.function.Consumer;

public class ModSoulItem extends Item {
    private final EntityType<?> type;
    public ModSoulItem(Properties settings, EntityType<?> type) { super(settings.rarity(Rarity.UNCOMMON)); this.type = type; }
    @Override public InteractionResult useOn(UseOnContext context) {
        var world = context.getLevel();
        var pos = context.getClickedPos();
        if (!world.getBlockState(pos).is(ModBlocks.INACTIVE_SPAWNER)) return InteractionResult.PASS;
        if (!world.isClientSide()) {
            world.setBlock(pos, Blocks.SPAWNER.defaultBlockState(), 3);
            if (world.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) {
                var data = context.getItemInHand().get(DataComponents.ENTITY_DATA);
                if (data != null) spawner.setEntityData(data, world.getRandom());
                else spawner.setEntityId(type, world.getRandom());
                spawner.setChanged();
                world.sendBlockUpdated(pos, spawner.getBlockState(), spawner.getBlockState(), 3);
                world.gameEvent(context.getPlayer(), GameEvent.BLOCK_CHANGE, pos);
                context.getItemInHand().shrink(1);
                world.playSound(null, pos, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.NEUTRAL, 1f, 1f);
            }
        }
        return InteractionResult.SUCCESS;
    }
    @Override public boolean isFoil(ItemStack stack) { return true; }
    @Override public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                         Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.spawnersplus.soul_item_tooltip").withStyle(ChatFormatting.GRAY));
    }
}
