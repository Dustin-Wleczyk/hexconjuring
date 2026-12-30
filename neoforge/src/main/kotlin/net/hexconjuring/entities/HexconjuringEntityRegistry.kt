package net.hexconjuring.entities
import net.minecraft.world.entity.*
import net.minecraft.core.registries.Registries
import net.neoforged.neoforge.registries.DeferredRegister
object HexconjuringEntityRegistry {
 val TYPES=DeferredRegister.create(Registries.ENTITY_TYPE,"hexconjuring")
 @JvmField val CONJURED_BIRD_ENTITY_TYPE=TYPES.register("conjured_bird",java.util.function.Supplier { EntityType.Builder.of(EntityType.EntityFactory<ConjuredBirdEntity> { type,level -> ConjuredBirdEntity(type,level) },MobCategory.MISC).sized(.35f,.5f).eyeHeight(.4f).build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE,net.hexconjuring.Hexconjuring.id("conjured_bird"))) })
 fun init(bus:net.neoforged.bus.api.IEventBus){TYPES.register(bus);bus.addListener { e:net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent -> e.put(CONJURED_BIRD_ENTITY_TYPE.get(),ConjuredBirdEntity.createAttributes().build()) }}
}
