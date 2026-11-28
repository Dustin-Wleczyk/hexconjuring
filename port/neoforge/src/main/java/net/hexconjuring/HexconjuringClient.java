package net.hexconjuring;
@net.neoforged.fml.common.EventBusSubscriber(modid="hexconjuring",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class HexconjuringClient {
 public static final net.minecraft.client.model.geom.ModelLayerLocation MODEL_BIRD_LAYER=new net.minecraft.client.model.geom.ModelLayerLocation(Hexconjuring.id("conjured_bird"),"main");
 @net.neoforged.bus.api.SubscribeEvent public static void renderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event){event.registerEntityRenderer(net.hexconjuring.entities.HexconjuringEntityRegistry.CONJURED_BIRD_ENTITY_TYPE.get(),net.hexconjuring.entities.ConjuredBirdRenderer::new);}
 @net.neoforged.bus.api.SubscribeEvent public static void layers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions event){event.registerLayerDefinition(MODEL_BIRD_LAYER,net.hexconjuring.entities.models.ConjuredBirdEntityModel::getTexturedModelData);}
}
