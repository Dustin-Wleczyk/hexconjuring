package net.hexconjuring.casting.patterns.math
import at.petrak.hexcasting.api.casting.*
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
class OpSignum:ConstMediaAction {override val argc=1;override fun execute(args:List<Iota>,env:CastingEnvironment)=kotlin.math.sign(args.getDouble(0,argc)).asActionResult}
