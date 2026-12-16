package net.nathanthecraziest.spawnersplus.items.custom;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
public class SpawnerSilencerItem extends Item {
    public SpawnerSilencerItem(Properties settings) { super(settings); }
    @Override public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                         Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.spawnersplus.spawner_silencer_tooltip").withStyle(ChatFormatting.GRAY));
    }
}
