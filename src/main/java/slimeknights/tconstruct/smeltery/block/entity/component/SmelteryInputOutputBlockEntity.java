package slimeknights.tconstruct.smeltery.block.entity.component;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.HolderLookup;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.EmptyFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import slimeknights.mantle.block.entity.IRetexturedBlockEntity;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;
import slimeknights.mantle.util.RetexturedHelper;
import slimeknights.tconstruct.common.multiblock.IMasterLogic;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.smeltery.block.entity.tank.ISmelteryTankHandler;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Objects;

import static slimeknights.mantle.util.RetexturedHelper.TAG_TEXTURE;

/**
 * Shared logic between drains and ducts
 */
public abstract class SmelteryInputOutputBlockEntity<T> extends SmelteryComponentBlockEntity implements IRetexturedBlockEntity {
  /** Empty capability for in case the valid capability becomes invalid without invalidating */
  protected final T emptyInstance;

  /* Retexturing */
  @Nonnull
  @Getter
  private Block texture = Blocks.AIR;

  protected SmelteryInputOutputBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, T emptyInstance) {
    super(type, pos, state);
    this.emptyInstance = emptyInstance;
  }

  /** PORT (DJ3 1.21.1): no more LazyOptional caching, just notify the level so capability caches refetch */
  private void clearHandler() {
    invalidateCapabilities();
  }

  @Override
  public void onMasterLoad(IMasterLogic master) {
    clearHandler();
  }

  @Override
  protected void setMaster(@Nullable BlockPos master, @Nullable Block block) {
    assert level != null;

    // if we have a new master, invalidate handlers
    boolean masterChanged = !Objects.equals(getMasterPos(), master);
    super.setMaster(master, block);
    if (masterChanged) {
      clearHandler();
      // notify neighbors of the change (state change skips the notify flag)
      level.blockUpdated(worldPosition, getBlockState().getBlock());
    }
  }

  /**
   * Gets the capability to store in this IO block
   * @param parent  Parent tile entity
   * @return  Capability from parent, or null if absent
   */
  @Nullable
  protected abstract T getCapability(BlockEntity parent);

  /**
   * PORT (DJ3 1.21.1): capability exposure, registered in a RegisterCapabilitiesEvent.
   * Fetches the handler from the master each time.
   */
  @Nullable
  public T getHandler(@Nullable Direction side) {
    if (validateMaster()) {
      BlockPos master = getMasterPos();
      if (master != null && this.level != null) {
        BlockEntity te = level.getBlockEntity(master);
        if (te != null) {
          return getCapability(te);
        }
      }
    }
    return null;
  }


  /* Retexturing */

  @Override
  @Nonnull
  public ModelData getModelData() {
    return RetexturedHelper.getModelData(getTexture());
  }

  @Override
  public String getTextureName() {
    return RetexturedHelper.getTextureName(texture);
  }

  /** PORT (DJ3 1.21.1): Mantle's IRetexturedBlockEntity now updates by block */
  @Override
  public void updateTexture(Block newTexture) {
    Block oldTexture = texture;
    texture = newTexture;
    if (oldTexture != texture) {
      setChangedFast();
      RetexturedHelper.onTextureUpdated(this);
    }
  }

  /** PORT (DJ3 1.21.1): texture is stored on items as a data component */
  @Override
  protected void applyImplicitComponents(DataComponentInput input) {
    super.applyImplicitComponents(input);
    IRetexturedBlockEntity.applyImplicitComponents(this, input);
  }

  @Override
  protected void collectImplicitComponents(DataComponentMap.Builder builder) {
    super.collectImplicitComponents(builder);
    IRetexturedBlockEntity.collectImplicitComponents(this, builder);
  }


  /* NBT */

  @Override
  protected boolean shouldSyncOnUpdate() {
    return true;
  }

  @Override
  protected void saveSynced(CompoundTag tags, HolderLookup.Provider registries) {
    super.saveSynced(tags, registries);
    if (texture != Blocks.AIR) {
      tags.putString(TAG_TEXTURE, getTextureName());
    }
  }

  @Override
  public void loadAdditional(CompoundTag tags, HolderLookup.Provider registries) {
    super.loadAdditional(tags, registries);
    if (tags.contains(TAG_TEXTURE, Tag.TAG_STRING)) {
      texture = RetexturedHelper.getBlock(tags.getString(TAG_TEXTURE));
      RetexturedHelper.onTextureUpdated(this);
    }
  }


  /** Fluid implementation of smeltery IO */
  public static abstract class SmelteryFluidIO extends SmelteryInputOutputBlockEntity<IFluidHandler> {
    protected SmelteryFluidIO(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state, EmptyFluidHandler.INSTANCE);
    }

    /** Wraps the given capability */
    protected IFluidHandler makeWrapper(IFluidHandler capability) {
      return capability;
    }

    @Nullable
    @Override
    protected IFluidHandler getCapability(BlockEntity parent) {
      // fluid capability is not exposed directly in the smeltery
      if (parent instanceof ISmelteryTankHandler tankHandler) {
        IFluidHandler capability = tankHandler.getFluidCapability();
        if (capability != null) {
          return makeWrapper(capability);
        }
      }
      return null;
    }
  }

  /** Item implementation of smeltery IO */
  public static class ChuteBlockEntity extends SmelteryInputOutputBlockEntity<IItemHandler> {
    public ChuteBlockEntity(BlockPos pos, BlockState state) {
      this(TinkerSmeltery.chute.get(), pos, state);
    }

    protected ChuteBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state, EmptyItemHandler.INSTANCE);
    }

    @Nullable
    @Override
    protected IItemHandler getCapability(BlockEntity parent) {
      assert level != null;
      return level.getCapability(Capabilities.ItemHandler.BLOCK, parent.getBlockPos(), parent.getBlockState(), parent, null);
    }
  }

}
