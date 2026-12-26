package slimeknights.tconstruct.library.json.loot;

import com.google.common.collect.Iterables;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.nbt.NbtProvider;
import net.minecraft.world.level.storage.loot.providers.nbt.NbtProviders;
import slimeknights.tconstruct.library.utils.TinkerItemData;
import slimeknights.tconstruct.shared.TinkerCommons;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * PORT (DJ3 1.21.1): replacement for 1.20's {@code CopyNbtFunction}. Vanilla's {@code copy_custom_data} writes to {@code minecraft:custom_data},
 * but this port keeps the old item NBT inside the {@code tconstruct:data} component (see {@link TinkerItemData}), so copy there instead.
 * Only supports replacing the target path, which is all Tinkers' loot tables used.
 */
public class CopyTinkerDataFunction extends LootItemConditionalFunction {
  public static final MapCodec<CopyTinkerDataFunction> CODEC = RecordCodecBuilder.mapCodec(inst -> commonFields(inst).and(inst.group(
    NbtProviders.CODEC.fieldOf("source").forGetter(f -> f.source),
    CopyOperation.CODEC.listOf().fieldOf("ops").forGetter(f -> f.operations)
  )).apply(inst, CopyTinkerDataFunction::new));

  private final NbtProvider source;
  private final List<CopyOperation> operations;

  protected CopyTinkerDataFunction(List<LootItemCondition> conditions, NbtProvider source, List<CopyOperation> operations) {
    super(conditions);
    this.source = source;
    this.operations = List.copyOf(operations);
  }

  @Override
  public LootItemFunctionType<CopyTinkerDataFunction> getType() {
    return TinkerCommons.lootCopyTinkerData.get();
  }

  @Override
  public Set<LootContextParam<?>> getReferencedContextParams() {
    return source.getReferencedContextParams();
  }

  @Override
  protected ItemStack run(ItemStack stack, LootContext context) {
    Tag tag = source.get(context);
    if (tag != null) {
      CompoundTag data = TinkerItemData.getTagOrEmpty(stack).copy();
      boolean changed = false;
      for (CopyOperation operation : operations) {
        changed |= operation.apply(data, tag);
      }
      if (changed) {
        stack.set(TinkerItemData.TAG, data);
      }
    }
    return stack;
  }

  /** Creates a new builder */
  public static Builder copyData(NbtProvider source) {
    return new Builder(source);
  }

  /** Single copy operation */
  private record CopyOperation(NbtPathArgument.NbtPath sourcePath, NbtPathArgument.NbtPath targetPath) {
    public static final Codec<CopyOperation> CODEC = RecordCodecBuilder.create(inst -> inst.group(
      NbtPathArgument.NbtPath.CODEC.fieldOf("source").forGetter(CopyOperation::sourcePath),
      NbtPathArgument.NbtPath.CODEC.fieldOf("target").forGetter(CopyOperation::targetPath)
    ).apply(inst, CopyOperation::new));

    /** Applies this operation, returns true if anything was copied */
    public boolean apply(CompoundTag target, Tag source) {
      try {
        List<Tag> found = sourcePath.get(source);
        if (!found.isEmpty()) {
          targetPath.set(target, Iterables.getLast(found).copy());
          return true;
        }
      } catch (CommandSyntaxException e) {
        // nothing to copy
      }
      return false;
    }
  }

  /** Builder for this function */
  public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
    private final NbtProvider source;
    private final List<CopyOperation> ops = new ArrayList<>();

    protected Builder(NbtProvider source) {
      this.source = source;
    }

    /** Copies the given source path to the given target path */
    public Builder copy(String sourceKey, String targetKey) {
      try {
        ops.add(new CopyOperation(NbtPathArgument.NbtPath.of(sourceKey), NbtPathArgument.NbtPath.of(targetKey)));
        return this;
      } catch (CommandSyntaxException e) {
        throw new IllegalArgumentException(e);
      }
    }

    @Override
    protected Builder getThis() {
      return this;
    }

    @Override
    public LootItemFunction build() {
      return new CopyTinkerDataFunction(getConditions(), source, ops);
    }
  }
}
