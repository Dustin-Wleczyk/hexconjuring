package net.hexconjuring.casting.patterns.spells
import at.petrak.hexcasting.api.casting.*
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.misc.MediaConstants
import net.hexconjuring.items.HexconjuringItemRegistry
class OpConjurePickaxe:SpellAction {
 override val argc=2
 override fun execute(args:List<Iota>,env:CastingEnvironment):SpellAction.Result {val player=args.getPlayer(env.world,0,argc);val position=player.position();env.assertVecInRange(position);val durability=args.getPositiveInt(1,argc);val stack=HexconjuringItemRegistry.CONJURED_PICKAXE.get().defaultInstance;stack.set(HexconjuringItemRegistry.DURABILITY.get(),durability);stack.set(net.minecraft.core.component.DataComponents.MAX_DAMAGE,kotlin.math.max(1,durability));stack.set(net.minecraft.core.component.DataComponents.DAMAGE,0);val entity=net.minecraft.world.entity.item.ItemEntity(env.world,position.x,position.y,position.z,stack);return SpellAction.Result(object:RenderedSpell{override fun cast(env:CastingEnvironment){env.world.addFreshEntity(entity)}},(MediaConstants.DUST_UNIT/10)*durability+2*MediaConstants.DUST_UNIT,listOf())}
}
