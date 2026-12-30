package net.hexconjuring.entities;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.animal.parrot.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.navigation.*;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.sounds.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
/** Original non-breeding, flying shoulder pet, retaining its food/seed and sitting rules. */
public class ConjuredBirdEntity extends ShoulderRidingEntity {
 public ConjuredBirdEntity(EntityType<? extends ShoulderRidingEntity> type,Level level){super(type,level);moveControl=new FlyingMoveControl(this,10,false);}
 public static AttributeSupplier.Builder createAttributes(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,100).add(Attributes.MOVEMENT_SPEED,.4).add(Attributes.FLYING_SPEED,.8);}
 @Override protected void registerGoals() {
  goalSelector.addGoal(0, new PanicGoal(this, 1.25));
  goalSelector.addGoal(0, new FloatGoal(this));
  goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8));
  goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
  goalSelector.addGoal(10, new FollowOwnerGoal(this, 1, 5, 1));
  goalSelector.addGoal(11, new LandOnOwnersShoulderGoal(this));
 }
 @Override protected PathNavigation createNavigation(Level level){var navigation=new FlyingPathNavigation(this,level);navigation.setCanOpenDoors(false);navigation.setCanFloat(true);navigation.getNodeEvaluator().setCanPassDoors(true);return navigation;}
 @Override protected boolean canFlyToOwner(){return true;}
 @Override public AgeableMob getBreedOffspring(ServerLevel level,AgeableMob partner){return null;}
 @Override public boolean isFood(ItemStack stack){return false;}
 @Override public boolean canMate(Animal other){return false;}
 @Override public boolean causeFallDamage(double distance,float multiplier,DamageSource source){return false;}
 @Override public InteractionResult mobInteract(Player player,InteractionHand hand){var stack=player.getItemInHand(hand);if(stack.has(net.minecraft.core.component.DataComponents.FOOD)||stack.is(Items.WHEAT_SEEDS)||stack.is(Items.MELON_SEEDS)||stack.is(Items.PUMPKIN_SEEDS)||stack.is(Items.BEETROOT_SEEDS)){if(!player.getAbilities().instabuild)stack.shrink(1);if(!isSilent()){heal(10);level().broadcastEntityEvent(this,EntityEvent.TAMING_SUCCEEDED);level().playSound(null,getX(),getY(),getZ(),SoundEvents.PARROT_EAT,getSoundSource(),1,1+(random.nextFloat()-random.nextFloat())*.2f);}return InteractionResult.SUCCESS;}if(onGround()&&isTame()&&isOwnedBy(player)){if(!level().isClientSide())setOrderedToSit(!isOrderedToSit());return InteractionResult.SUCCESS;}return super.mobInteract(player,hand);}
 @Override public SoundEvent getAmbientSound(){return Parrot.getAmbient(level(),level().getRandom());}
 @Override protected SoundEvent getHurtSound(DamageSource source){return SoundEvents.PARROT_HURT;}
 @Override protected SoundEvent getDeathSound(){return SoundEvents.PARROT_DEATH;}
 @Override protected void playStepSound(BlockPos pos,BlockState state){playSound(SoundEvents.PARROT_STEP,.15f,1);}
 @Override public float getVoicePitch(){return (random.nextFloat()-random.nextFloat())*.2f+1;}
 @Override public SoundSource getSoundSource(){return SoundSource.NEUTRAL;}
 @Override public boolean isPushable(){return true;}
 @Override protected void doPush(Entity entity){if(!(entity instanceof Player))super.doPush(entity);}
 @Override public boolean hurtServer(ServerLevel level,DamageSource source,float amount){if(isInvulnerableTo(level,source))return false;setOrderedToSit(false);return super.hurtServer(level,source,amount);}
 public boolean isInAir(){return !onGround();}
}
