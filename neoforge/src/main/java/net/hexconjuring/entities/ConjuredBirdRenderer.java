package net.hexconjuring.entities;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.hexconjuring.entities.models.ConjuredBirdEntityModel;
import net.minecraft.resources.Identifier;
public class ConjuredBirdRenderer extends MobRenderer<ConjuredBirdEntity,LivingEntityRenderState,ConjuredBirdEntityModel> {
 public ConjuredBirdRenderer(EntityRendererProvider.Context context){super(context,new ConjuredBirdEntityModel(context.bakeLayer(net.hexconjuring.HexconjuringClient.MODEL_BIRD_LAYER)),.2f);}
 @Override public LivingEntityRenderState createRenderState(){return new LivingEntityRenderState();}
 @Override public Identifier getTextureLocation(LivingEntityRenderState state){return Identifier.parse("hexconjuring:textures/entity/conjured_bird/conjured_bird.png");}
}
