package net.hexconjuring.items
import net.minecraft.world.item.*
import net.minecraft.core.registries.Registries
import net.minecraft.core.component.DataComponentType
import net.neoforged.neoforge.registries.DeferredRegister
object HexconjuringItemRegistry {
 val ITEMS=DeferredRegister.createItems("hexconjuring")
 val COMPONENTS=DeferredRegister.create(Registries.DATA_COMPONENT_TYPE,"hexconjuring")
 @JvmField val DURABILITY=COMPONENTS.register("durability",java.util.function.Supplier { DataComponentType.builder<Int>().persistent(com.mojang.serialization.Codec.intRange(0,Int.MAX_VALUE)).networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.VAR_INT).build() })
 val MATERIAL=ConjuredProperties.MATERIAL
 @JvmField val CONJURED_PICKAXE=ITEMS.registerItem("conjured_pickaxe",java.util.function.Function { ConjuredPickaxeItem(it) })
 @JvmField val CONJURED_AXE=ITEMS.registerItem("conjured_axe",java.util.function.Function { ConjuredAxeItem(it) })
 @JvmField val CONJURED_HOE=ITEMS.registerItem("conjured_hoe",java.util.function.Function { ConjuredHoeItem(it) })
 @JvmField val CONJURED_SHOVEL=ITEMS.registerItem("conjured_shovel",java.util.function.Function { ConjuredShovelItem(it) })
 @JvmField val CONJURED_SWORD=ITEMS.registerItem("conjured_sword",java.util.function.Function { ConjuredSwordItem(it) })
}
