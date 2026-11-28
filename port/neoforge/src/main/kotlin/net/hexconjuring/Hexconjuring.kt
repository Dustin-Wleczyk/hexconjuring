package net.hexconjuring
import net.neoforged.fml.common.Mod
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModContainer
@Mod(Hexconjuring.MOD_ID)
class Hexconjuring(bus:IEventBus,container:ModContainer){
 init { net.hexconjuring.items.HexconjuringItemRegistry.ITEMS.register(bus);net.hexconjuring.items.HexconjuringItemRegistry.COMPONENTS.register(bus);net.hexconjuring.entities.HexconjuringEntityRegistry.init(bus);net.hexconjuring.registry.HexconjuringPatternRegistry.init(bus);HexconjuringConfigNeoForge.init(container) }
 companion object { const val MOD_ID="hexconjuring";@JvmField val LOGGER=org.slf4j.LoggerFactory.getLogger(MOD_ID);@JvmStatic fun id(path:String)=net.minecraft.resources.Identifier.fromNamespaceAndPath(MOD_ID,path) }
}
