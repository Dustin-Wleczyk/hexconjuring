package net.hexconjuring.casting.patterns.spells
import at.petrak.hexcasting.api.casting.*
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
class OpConjureBird:SpellAction {
 override val argc=1
 override fun hasCastingSound(env:CastingEnvironment)=env.isEnlightened
 override fun awardsCastingStat(env:CastingEnvironment)=env.isEnlightened
 override fun execute(args:List<Iota>,env:CastingEnvironment):SpellAction.Result {val pos=args.getVec3(0,argc);env.assertVecInRange(pos);val bird=net.hexconjuring.entities.ConjuredBirdEntity(net.hexconjuring.entities.HexconjuringEntityRegistry.CONJURED_BIRD_ENTITY_TYPE.get(),env.world);bird.setPos(pos);val owner=env.castingEntity as? net.minecraft.world.entity.player.Player;if(owner!=null)bird.tame(owner)else bird.setOwner(null);env.world.broadcastEntityEvent(bird,net.minecraft.world.entity.EntityEvent.TAMING_SUCCEEDED);return SpellAction.Result(object:RenderedSpell{override fun cast(env:CastingEnvironment){if(env.isEnlightened)env.world.addFreshEntity(bird)else {
 val player=env.castingEntity as? net.minecraft.server.level.ServerPlayer
 player?.sendSystemMessage(net.minecraft.network.chat.Component.translatable("hexcasting.message.cant_great_spell"))
 if(player!=null)at.petrak.hexcasting.api.advancements.HexAdvancementTriggers.FAIL_GREAT_SPELL_TRIGGER.get().trigger(player)
 }}},1000*at.petrak.hexcasting.api.misc.MediaConstants.DUST_UNIT,listOf())}
}
