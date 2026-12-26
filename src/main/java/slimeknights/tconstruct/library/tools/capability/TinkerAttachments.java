package slimeknights.tconstruct.library.tools.capability;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import slimeknights.mantle.registration.deferred.AttachmentTypeDeferredRegister;
import slimeknights.mantle.registration.holder.DeferredAttachment;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.tools.capability.EntityModifierCapability.EntityModifiers;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;

import javax.annotation.Nullable;

/**
 * PORT (DJ3 1.21.1): entity capabilities became data attachments in NeoForge 1.21.
 * All Tinkers attachment types live here so they are registered before the registry event regardless of class loading order.
 */
public final class TinkerAttachments {
  private TinkerAttachments() {}

  private static final AttachmentTypeDeferredRegister REGISTER = new AttachmentTypeDeferredRegister(TConstruct.MOD_ID);

  /** Data for {@link TinkerDataCapability}, not saved, filled by equipment events */
  public static final DeferredAttachment<TinkerDataCapability.Holder> TINKER_DATA = REGISTER.registerType("modifier_data", () -> AttachmentType.builder(TinkerDataCapability.Holder::new));

  /** Data for {@link PersistentDataCapability}, saved and kept on death */
  public static final DeferredAttachment<ModDataNBT> PERSISTENT_DATA = REGISTER.registerType("persistent_data", () -> AttachmentType.builder(() -> new ModDataNBT()).serialize(new IAttachmentSerializer<CompoundTag,ModDataNBT>() {
    @Override
    public ModDataNBT read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider provider) {
      return ModDataNBT.readFromNBT(tag);
    }

    @Nullable
    @Override
    public CompoundTag write(ModDataNBT attachment, HolderLookup.Provider provider) {
      CompoundTag tag = attachment.getCopy();
      return tag.isEmpty() ? null : tag;
    }
  }).copyOnDeath());

  /** Data for {@link EntityModifierCapability}, saved on the entity */
  public static final DeferredAttachment<EntityModifiers> ENTITY_MODIFIERS = REGISTER.registerType("modifiers", () -> AttachmentType.<EntityModifiers>builder(EntityModifierCapability.Data::new).serialize(new IAttachmentSerializer<ListTag,EntityModifiers>() {
    @Override
    public EntityModifiers read(IAttachmentHolder holder, ListTag tag, HolderLookup.Provider provider) {
      EntityModifiers data = new EntityModifierCapability.Data();
      data.setModifiers(ModifierNBT.readFromNBT(tag));
      return data;
    }

    @Nullable
    @Override
    public ListTag write(EntityModifiers attachment, HolderLookup.Provider provider) {
      ModifierNBT modifiers = attachment.getModifiers();
      return modifiers.isEmpty() ? null : modifiers.serializeToNBT();
    }
  }));

  /** Registers the attachments with the mod bus */
  public static void register(IEventBus bus) {
    REGISTER.register(bus);
  }
}
