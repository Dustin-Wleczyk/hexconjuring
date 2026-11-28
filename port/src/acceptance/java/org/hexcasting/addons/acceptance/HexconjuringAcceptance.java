package org.hexcasting.addons.acceptance;
import at.petrak.hexcasting.api.HexRegistries;
import at.petrak.hexcasting.api.casting.*;
import at.petrak.hexcasting.api.casting.arithmetic.Arithmetic;
import at.petrak.hexcasting.api.casting.eval.*;
import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv;
import at.petrak.hexcasting.api.casting.eval.vm.*;
import at.petrak.hexcasting.api.casting.iota.*;
import at.petrak.hexcasting.api.casting.math.*;
import at.petrak.hexcasting.api.utils.TreeList;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import at.petrak.hexcasting.common.msgs.MsgNewSpellPatternS2C;
import net.hexconjuring.items.*;
import net.hexconjuring.entities.*;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import at.petrak.hexcasting.common.lib.HexItems;



import io.netty.buffer.Unpooled;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import java.nio.file.*;
import java.util.*;

@Mod("hexconjuring_acceptance")
public final class HexconjuringAcceptance {
 private static final boolean FOLLOW = Boolean.getBoolean("hexconjuring.follow");
 private ServerPlayer followOwner;
 private ConjuredBirdEntity followBird;
 private double initialDistance;
 private int shoulderTick;
 public HexconjuringAcceptance(){
  NeoForge.EVENT_BUS.addListener((ServerStartedEvent e)->{
   e.getServer().overworld().setChunkForced(0,0,true);
   e.getServer().overworld().getChunk(0,0);
  });
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e)->{
   int tick=e.getServer().getTickCount();
   if(tick==(FOLLOW?65:10))started(new ServerStartedEvent(e.getServer()));
   else if(FOLLOW && followOwner!=null && tick>65)follow(e.getServer().overworld(),tick);
  });
 }
 static void check(boolean b,String m){if(!b)throw new IllegalStateException(m);}
 @SuppressWarnings("unchecked") static Registry<ActionRegistryEntry> actions(){return (Registry<ActionRegistryEntry>)BuiltInRegistries.REGISTRY.getValue(HexRegistries.ACTION.identifier());}
 static HexPattern pattern(String id){var e=actions().getValue(Identifier.fromNamespaceAndPath("hexconjuring",id));check(e!=null,"registered "+id);return e.prototype();}
 static CastingImage image(List<Iota> stack){return new CastingImage(TreeList.from(stack),0,TreeList.empty(),false,false,0,Map.of());}
 static CastingVM run(ServerPlayer p,CastingImage image,List<Iota> program,boolean success){var vm=new CastingVM(image,new StaffCastEnv(p,InteractionHand.MAIN_HAND));var result=vm.queueExecuteAndWrapIotas(program,p.level());check(result.getResolutionType().getSuccess()==success,"VM resolution "+result.getResolutionType()+" program="+program);return vm;}
 static CastingVM cast(ServerPlayer p,List<Iota> stack,HexPattern pattern,boolean success){return run(p,image(stack),List.of(new PatternIota(pattern)),success);}
 static Iota top(CastingVM vm){return vm.getImage().getStack().getLast();}
 static ListIota list(double... values){return new ListIota(Arrays.stream(values).mapToObj(v->(Iota)new DoubleIota(v)).toList());}
 static void numbers(Iota actual,double... expected){check(actual instanceof ListIota,"list result");var a=((ListIota)actual).getList();check(a.size()==expected.length,"list size "+a);for(int i=0;i<expected.length;i++)check(a.get(i).equals(new DoubleIota(expected[i])),"ordered list element "+i);}

 static void dust(ServerPlayer p,int count){p.getInventory().clearContent();for(int slot=9;count>0;slot++){int n=Math.min(64,count);p.getInventory().setItem(slot,new ItemStack(HexItems.AMETHYST_DUST.get(),n));count-=n;}}
 static List<ItemEntity> items(ServerLevel l){var out=new ArrayList<ItemEntity>();for(var e:l.getAllEntities())if(e instanceof ItemEntity item)out.add(item);return out;}
 static List<ConjuredBirdEntity> birds(ServerLevel l){var out=new ArrayList<ConjuredBirdEntity>();for(var e:l.getAllEntities())if(e instanceof ConjuredBirdEntity bird)out.add(bird);return out;}
 static HexPattern great(ServerLevel l){var key=ResourceKey.create(HexRegistries.ACTION,Identifier.fromNamespaceAndPath("hexconjuring","conjurebird"));check(at.petrak.hexcasting.server.ScrungledPatternsSave.open(l).lookupReverse(key)==null,"original fixed bird signature is not per-world");return pattern("conjurebird");}
 static Vec3Iota pos(int x,int y,int z){return new Vec3Iota(new net.minecraft.world.phys.Vec3(x,y,z));}
 void first(ServerPlayer p,ServerLevel l,Path dir)throws Exception {
  for(double n:new double[]{-3,0,8})check(top(cast(p,List.of(new DoubleIota(n)),pattern("signum"),true)).equals(new DoubleIota(Math.signum(n))),"signum native VM");
  ItemStack saved=null;for(var name:List.of("pickaxe","axe","hoe","shovel","sword")){
   dust(p,20);var previous=new HashSet<UUID>();for(var e:items(l))previous.add(e.getUUID());cast(p,List.of(new EntityIota(p),new DoubleIota(20)),pattern("conjure"+name),true);
   var produced=items(l).stream().filter(e->!previous.contains(e.getUUID())).toList();check(produced.size()==1,"one conjured "+name);var tool=produced.getFirst().getItem();check(tool.is(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("hexconjuring","conjured_"+name)))&&tool.getMaxDamage()==20&&tool.getDamageValue()==0,"tool identity/dynamic durability "+name);check(tool.hasFoil()&&!tool.has(net.minecraft.core.component.DataComponents.ENCHANTABLE),"original foil and zero enchantability");check(p.getInventory().countItem(HexItems.AMETHYST_DUST.get())==16,"tool cost2dust + durability/10");
   tool.getItem().mineBlock(tool,l,Blocks.STONE.defaultBlockState(),new BlockPos(5,80,5),p);check(tool.getDamageValue()>0,"native tool mining consumes durability");saved=tool.copy();produced.getFirst().discard();
  }
  dust(p,20);cast(p,List.of(new EntityIota(p),new DoubleIota(-1)),pattern("conjurepickaxe"),false);
  var before=items(l).stream().map(Entity::getUUID).collect(java.util.stream.Collectors.toSet());cast(p,List.of(new EntityIota(p),new DoubleIota(0)),pattern("conjurepickaxe"),true);var zero=items(l).stream().filter(e->!before.contains(e.getUUID())).findFirst().orElseThrow().getItem();check(zero.getMaxDamage()==0,"upstream zero durability remains legal");check(new ItemStack(Items.DIAMOND_PICKAXE).getMaxDamage()==1561,"unrelated ItemStack max damage unchanged");
  var ops=RegistryOps.create(NbtOps.INSTANCE,l.registryAccess());var tag=ItemStack.CODEC.encodeStart(ops,saved).getOrThrow();NbtIo.writeCompressed((CompoundTag)tag,dir.resolve("conjured-tool.dat"));var zeroTag=ItemStack.CODEC.encodeStart(ops,zero).getOrThrow();check(ItemStack.CODEC.parse(ops,zeroTag).getOrThrow().getMaxDamage()==0,"zero durability roundtrip");
  var buf=new RegistryFriendlyByteBuf(Unpooled.buffer(),l.registryAccess());try{ItemStack.STREAM_CODEC.encode(buf,saved);var decoded=ItemStack.STREAM_CODEC.decode(buf);check(decoded.getMaxDamage()==20&&decoded.getDamageValue()==saved.getDamageValue()&&buf.readableBytes()==0,"tool native wire codec");}finally{buf.release();}
  var birdPattern=great(l);dust(p,0);cast(p,List.of(pos(7,80,5)),birdPattern,false);check(birds(l).isEmpty(),"unfunded unenlightened attempt rejects");dust(p,1000);var attempt=l.getServer().getAdvancements().get(Identifier.fromNamespaceAndPath("hexconjuring_acceptance","bird_attempt"));check(attempt!=null,"real failed-great fixture advancement");cast(p,List.of(pos(7,80,5)),birdPattern,true);check(birds(l).isEmpty()&&p.getInventory().countItem(HexItems.AMETHYST_DUST.get())==0,"funded unenlightened attempt pays1000dust without bird");check(p.getAdvancements().getOrStartProgress(attempt).isDone(),"unenlightened attempt fires actual failed-great-spell trigger");var advancement=l.getServer().getAdvancements().get(Identifier.fromNamespaceAndPath("hexcasting","enlightenment"));for(var c:advancement.value().criteria().keySet())p.getAdvancements().award(advancement,c);
  cast(p,List.of(pos(7,80,5)),birdPattern,false);check(birds(l).isEmpty(),"unfunded great bird rejects");dust(p,1000);cast(p,List.of(pos(7,80,5)),birdPattern,true);check(p.getInventory().countItem(HexItems.AMETHYST_DUST.get())==0,"bird original1000dust cost");check(birds(l).size()==1,"one conjured bird");var bird=birds(l).getFirst();check(bird.isTame()&&bird.getOwner()==p&&bird.getMaxHealth()==100,"bird tamed owner and100health");check(!bird.isFood(new ItemStack(Items.WHEAT_SEEDS))&&!bird.canMate(bird),"bird cannot breed");
  bird.setNoGravity(true);bird.setHealth(70);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.WHEAT_SEEDS,2));bird.mobInteract(p,InteractionHand.MAIN_HAND);check(bird.getHealth()==80&&p.getMainHandItem().getCount()==1,"seed consumption heals10");p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);bird.setOnGround(true);bird.mobInteract(p,InteractionHand.MAIN_HAND);check(bird.isOrderedToSit(),"owner can order grounded bird to sit");bird.hurtServer(l,l.damageSources().generic(),1);check(!bird.isOrderedToSit(),"damage clears sitting");bird.setOrderedToSit(true);Files.writeString(dir.resolve("bird-uuid.txt"),bird.getUUID().toString());
 }
 void restart(ServerPlayer p,ServerLevel l,Path dir)throws Exception {
  var ops=RegistryOps.create(NbtOps.INSTANCE,l.registryAccess());var tool=ItemStack.CODEC.parse(ops,NbtIo.readCompressed(dir.resolve("conjured-tool.dat"),NbtAccounter.unlimitedHeap())).getOrThrow();check(tool.getMaxDamage()==20&&tool.getDamageValue()>0&&tool.getItem() instanceof ConjuredTool,"conjured tool durability survives JVM restart");
  var bird=(ConjuredBirdEntity)l.getEntity(UUID.fromString(Files.readString(dir.resolve("bird-uuid.txt"))));check(bird!=null&&bird.isTame()&&bird.getOwner()==p&&bird.isOrderedToSit()&&bird.getMaxHealth()==100,"registered bird/owner/sitting/attributes survive JVM restart");check(bird.getHealth()==79,"bird health persists");
 }
 static HexPattern addonPattern(String namespace,String id){var a=actions().getValue(Identifier.fromNamespaceAndPath(namespace,id));check(a!=null,"batch registered "+namespace+":"+id);return a.prototype();}
 void batch(ServerPlayer p,ServerLevel l)throws Exception {
  var source=new BlockPos(3,80,3);var destination=new BlockPos(8,80,8);l.setBlockAndUpdate(source,Blocks.GOLD_BLOCK.defaultBlockState());
  var structure=top(cast(p,List.of(pos(3,80,3),pos(3,80,3)),addonPattern("hexstruction","save_structure"),true));check(l.getBlockState(source).isAir()&&structure.isTruthy(new StaffCastEnv(p,net.minecraft.world.InteractionHand.MAIN_HAND)),"batch real capture live UUID");
  dust(p,20);var previous=items(l).stream().map(Entity::getUUID).collect(java.util.stream.Collectors.toSet());cast(p,List.of(new EntityIota(p),new DoubleIota(20)),pattern("conjurepickaxe"),true);var conjured=items(l).stream().filter(e->!previous.contains(e.getUUID())).findFirst().orElseThrow().getItem();check(conjured.getMaxDamage()==20,"batch native conjured durability");
  var tool=new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("hexchanting","amethyst_pickaxe")));check(tool.getMaxDamage()==1200,"conditional conjured mixin preserves imbued tool durability");p.getInventory().clearContent();p.getInventory().setItem(9,new ItemStack(HexItems.CHARGED_AMETHYST.get(),64));p.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND,tool);
  var program=List.<Iota>of(new PatternIota(HexActions.ESCAPE.value().prototype()),pos(8,80,8),new PatternIota(HexActions.ESCAPE.value().prototype()),structure,new PatternIota(addonPattern("hexstruction","load_structure")));
  cast(p,List.of(new ListIota(program)),addonPattern("hexchanting","imbue_equipment"),true);
  var buf=new RegistryFriendlyByteBuf(Unpooled.buffer(),l.registryAccess());try{ItemStack.STREAM_CODEC.encode(buf,tool);tool=ItemStack.STREAM_CODEC.decode(buf);check(buf.readableBytes()==0,"custom structure iota inside imbued equipment wire");}finally{buf.release();}
  var ops=RegistryOps.create(NbtOps.INSTANCE,l.registryAccess());tool=ItemStack.CODEC.parse(ops,ItemStack.CODEC.encodeStart(ops,tool).getOrThrow()).getOrThrow();p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,tool);p.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND,ItemStack.EMPTY);
  tool.getItem().mineBlock(tool,l,Blocks.STONE.defaultBlockState(),new BlockPos(4,80,4),p);check(l.getBlockState(destination).is(Blocks.GOLD_BLOCK)&&!structure.isTruthy(new StaffCastEnv(p,net.minecraft.world.InteractionHand.MAIN_HAND)),"imbued native tool executes stored Hexstruction program and consumes UUID");check(tool.getMaxDamage()==1200&&conjured.getMaxDamage()==20,"three addon component and mixin coexistence");
  p.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND,tool);cast(p,List.of(new ListIota(List.of(new PatternIota(HexActions.ESCAPE.value().prototype()),pos(8,80,8),new PatternIota(HexActions.BREAK_BLOCK.value().prototype())))),addonPattern("hexchanting","imbue_equipment"),true);p.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND,ItemStack.EMPTY);
  tool.getItem().mineBlock(tool,l,Blocks.STONE.defaultBlockState(),new BlockPos(4,80,4),p);check(l.getBlockState(destination).isAir(),"packaged tool native block-drop wrapper coexists with structure engine");check(items(l).stream().anyMatch(e->e.getItem().is(Items.GOLD_BLOCK)),"gold drops use actual imbued diamond-level tool");
 }
 void started(ServerStartedEvent event) {
  var dir = FMLPaths.GAMEDIR.get();
  try {
   var level = event.getServer().overworld();
   var player = new ServerPlayer(event.getServer(), level,
           new com.mojang.authlib.GameProfile(UUID.fromString("2571a895-306c-4543-9df5-e1ac83bb4adb"), "ConjureFixture"),
           ClientInformation.createDefault());
   player.connection = FakePlayerFactory.getMinecraft(level).connection;
   player.connection.markClientLoaded();
   player.setPos(5, 81, 5);
   level.addNewPlayer(player);
   if (dir.getFileName().toString().contains("batch")) batch(player, level);
   else if (Files.exists(dir.resolve("bird-uuid.txt"))) restart(player, level, dir);
   else first(player, level, dir);
   if (FOLLOW) {
    startFollow(level, player, dir);
    return;
   }
   pass(dir);
  } catch (Throwable failure) {
   org.slf4j.LoggerFactory.getLogger("HexconjuringAcceptance").error("HEXCONJURING ACCEPTANCE FAIL", failure);
  }
  event.getServer().halt(false);
 }

 private void startFollow(ServerLevel level, ServerPlayer owner, Path directory) throws Exception {
  var bird = (ConjuredBirdEntity) level.getEntity(UUID.fromString(Files.readString(directory.resolve("bird-uuid.txt"))));
  check(bird != null && bird.getOwner() == owner, "start with the original owned bird");
  for (var tile : BlockPos.betweenClosed(0, 80, 3, 15, 80, 12)) {
   level.setBlockAndUpdate(tile, Blocks.STONE.defaultBlockState());
  }
  followOwner = owner;
  followBird = bird;
  owner.setPos(12.5, 81, 8.5);
  owner.setNoGravity(true);
  owner.setOnGround(true);
  bird.setPos(3.5, 82, 8.5);
  bird.setOrderedToSit(false);
  initialDistance = bird.distanceToSqr(owner);
  var tool = ItemStack.CODEC.parse(RegistryOps.create(NbtOps.INSTANCE, level.registryAccess()),
          NbtIo.readCompressed(directory.resolve("conjured-tool.dat"), NbtAccounter.unlimitedHeap())).getOrThrow();
  tool.setDamageValue(tool.getMaxDamage() - 1);
  owner.setItemInHand(InteractionHand.MAIN_HAND, tool);
  tool.getItem().mineBlock(tool, level, Blocks.STONE.defaultBlockState(), new BlockPos(5, 80, 5), owner);
  check(tool.isEmpty() && new ItemStack(Items.DIAMOND_PICKAXE).getMaxDamage() == 1561,
          "the last durability point breaks the conjured tool and leaves native durability intact");
 }

 private void follow(ServerLevel level, int tick) {
  try {
   followOwner.setOnGround(true);
   if (tick == 175) {
    check(followBird.distanceToSqr(followOwner) < initialDistance - 9, "airborne bird moved toward its owner using native navigation");
    if (!followBird.isRemoved()) followBird.setPos(followOwner.position());
   }
   if (shoulderTick == 0 && !followOwner.getShoulderEntityLeft().isEmpty()) {
    check(followBird.isRemoved() && followOwner.getShoulderEntityLeft().getStringOr("id", "")
            .equals(BuiltInRegistries.ENTITY_TYPE.getKey(followBird.getType()).toString()),
            "native goal transfers the actual conjured bird to its owner's shoulder");
    shoulderTick = tick;
   }
   if (shoulderTick != 0 && tick >= Math.max(175, shoulderTick + 25)) {
    followOwner.fallDistance = 1;
    followOwner.handleShoulderEntities();
    var rejoined = (ConjuredBirdEntity) level.getEntity(followBird.getUUID());
    check(followOwner.getShoulderEntityLeft().isEmpty() && rejoined != null && rejoined.getOwner() == followOwner
            && rejoined.getHealth() == 79, "native shoulder release restores the same pet and its health");
    rejoined.setOrderedToSit(true);
    pass(FMLPaths.GAMEDIR.get());
    level.getServer().halt(false);
   } else if (tick == 225) {
    throw new IllegalStateException("the bird never reached the native shoulder slot");
   }
  } catch (Throwable failure) {
   org.slf4j.LoggerFactory.getLogger("HexconjuringAcceptance").error("HEXCONJURING FOLLOW FAIL", failure);
   level.getServer().halt(false);
  }
 }

 private static void pass(Path directory) throws Exception {
  Files.writeString(directory.resolve("acceptance-result.txt"), "PASS " + Files.readString(directory.resolve("expected-token.txt")));
  org.slf4j.LoggerFactory.getLogger("HexconjuringAcceptance").info("HEXCONJURING ACCEPTANCE PASS");
 }
}
