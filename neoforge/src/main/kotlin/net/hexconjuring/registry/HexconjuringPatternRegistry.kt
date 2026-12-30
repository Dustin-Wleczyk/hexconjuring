package net.hexconjuring.registry
import at.petrak.hexcasting.api.casting.*
import at.petrak.hexcasting.api.casting.math.*
import at.petrak.hexcasting.api.casting.castables.Action
import net.hexconjuring.casting.patterns.spells.*
object HexconjuringPatternRegistry {
 val ACTIONS=net.neoforged.neoforge.registries.DeferredRegister.create(at.petrak.hexcasting.api.HexRegistries.ACTION,"hexconjuring")
 private fun register(id:String,s:String,dir:HexDir,a:Action):HexPattern {val p=HexPattern.fromAngleString(s,dir);ACTIONS.register(id,java.util.function.Supplier { ActionRegistryEntry(p,a) });return p}
 @JvmField val CONJUREPICKAXE=register("conjurepickaxe","wwdwaqwqwqawq",HexDir.NORTH_EAST,OpConjurePickaxe())
 @JvmField val CONJUREAXE=register("conjureaxe","wweqqwqqwqqqw",HexDir.NORTH_EAST,OpConjureAxe())
 @JvmField val CONJUREHOE=register("conjurehoe","wweawqwaqe",HexDir.NORTH_EAST,OpConjureHoe())
 @JvmField val CONJURESHOVEL=register("conjureshovel","wwdawqqqwaq",HexDir.NORTH_EAST,OpConjureShovel())
 @JvmField val CONJURESWORD=register("conjuresword","wdqqadwqqqwdaqqqw",HexDir.NORTH_EAST,OpConjureSword())
 @JvmField val CONJUREBIRD=register("conjurebird","qeweeewedw",HexDir.NORTH_EAST,OpConjureBird())
 @JvmField val SIGNUM=register("signum","edd",HexDir.NORTH_WEST,net.hexconjuring.casting.patterns.math.OpSignum())
 fun init(bus:net.neoforged.bus.api.IEventBus)=ACTIONS.register(bus)
}
