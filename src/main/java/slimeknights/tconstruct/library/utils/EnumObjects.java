package slimeknights.tconstruct.library.utils;

import slimeknights.mantle.registration.object.EnumObject;

/**
 * PORT (DJ3 1.21.1): o EnumDeferredRegister do Mantle 1.21 devolve EnumObject&lt;E,Item&gt;, sem o tipo concreto do item.
 * Este helper restaura o tipo usado na 1.20 (os itens registrados sao sempre desse tipo).
 */
public final class EnumObjects {
  private EnumObjects() {}

  /** Cast nao checado de um EnumObject para o tipo concreto dos valores */
  @SuppressWarnings("unchecked")
  public static <E extends Enum<E>, R> EnumObject<E,R> cast(EnumObject<E,?> object) {
    return (EnumObject<E,R>) object;
  }
}
