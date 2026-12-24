package org.meekeyn.hoppevoid.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.LootModifier;

public class AddItemModifier extends LootModifier {
   public static final MapCodec<AddItemModifier> CODEC = RecordCodecBuilder.mapCodec(
      instance -> codecStart(instance)
            .and(
               instance.group(
                  BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(modifier -> modifier.item),
                  Codec.INT.optionalFieldOf("count", 1).forGetter(modifier -> modifier.count)
               )
            )
            .apply(instance, AddItemModifier::new)
   );
   private final Item item;
   private final int count;

   public AddItemModifier(Optional<Holder<LootItemCondition>> condition, int priority, Item item, int count) {
      super(condition, priority);
      this.item = item;
      this.count = count;
   }

   @Override
   protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
      generatedLoot.add(new ItemStack(this.item, this.count));
      return generatedLoot;
   }

   @Override
   public MapCodec<? extends LootModifier> codec() {
      return CODEC;
   }
}
