package net.hexconjuring
import net.hexconjuring.api.config.HexconjuringConfig
object HexconjuringConfigNeoForge {
 fun init(container:net.neoforged.fml.ModContainer){val b=net.neoforged.neoforge.common.ModConfigSpec.Builder();b.push("costs");val congrats=b.defineInRange("congratsCost",1.5,.0001,10000.0);val signum=b.defineInRange("signumCost",1.0,.0001,10000.0);b.pop();val spec=b.build();HexconjuringConfig.setCommon(object:HexconjuringConfig.CommonConfigAccess{});HexconjuringConfig.setClient(object:HexconjuringConfig.ClientConfigAccess{});HexconjuringConfig.setServer(object:HexconjuringConfig.ServerConfigAccess{override fun getCongratsCost()=(congrats.get()*at.petrak.hexcasting.api.misc.MediaConstants.DUST_UNIT).toInt();override fun getSignumCost()=(signum.get()*at.petrak.hexcasting.api.misc.MediaConstants.DUST_UNIT).toInt()});container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SYNCED,spec)}
}
