package io.github.yyita.world_enemy;

import com.google.common.collect.ImmutableList;
import java.util.Optional;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetAwayFrom;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = WorldEnemy.MOD_ID)
public class WorldEnemyHandler
{
    @SubscribeEvent
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event)
    {
        if (event.getLevel().isClientSide())
            return;
        if (event.getEntity() instanceof PathfinderMob mob)
        {
            double followRange = mob.getAttributeValue(Attributes.FOLLOW_RANGE);
            // 逃离世界公敌的速度倍率与Panic行为对齐
            if (mob instanceof net.minecraft.world.entity.animal.Pig
             || mob instanceof net.minecraft.world.entity.animal.Sheep)
                mob.goalSelector.addGoal(1, new AvoidEntityGoal<Player>(mob, Player.class, (float) followRange, 1.25D, 1.25D));
            else if (mob instanceof net.minecraft.world.entity.animal.Cow)  // 牛、哞菇
                mob.goalSelector.addGoal(1, new AvoidEntityGoal<Player>(mob, Player.class, (float) followRange, 2.0D, 2.0D));
            else if (mob instanceof net.minecraft.world.entity.animal.Chicken)
                mob.goalSelector.addGoal(1, new AvoidEntityGoal<Player>(mob, Player.class, (float) followRange, 1.4D, 1.4D));
            else if (mob instanceof net.minecraft.world.entity.animal.Cat)
                mob.goalSelector.addGoal(1, new AvoidEntityGoal<Player>(mob, Player.class, (float) followRange, 1.5D, 1.5D));
            else if (mob instanceof net.minecraft.world.entity.animal.Wolf wolf)
                mob.targetSelector.addGoal(1, new NearestAttackableTargetGoal<Player>(mob, Player.class, 10, true, false, (player) -> !wolf.isOwnedBy(player)));
            else if (mob instanceof net.minecraft.world.entity.animal.Bee)
                mob.targetSelector.addGoal(2, new NearestAttackableTargetGoal<Player>(mob, Player.class, true));
            else if (mob instanceof net.minecraft.world.entity.animal.Fox)
                mob.goalSelector.addGoal(2, new AvoidEntityGoal<Player>(mob, Player.class, (float) followRange, 2.2D, 2.2D));
            else if (mob instanceof net.minecraft.world.entity.animal.Dolphin)
            {
                mob.goalSelector.addGoal(3, new MeleeAttackGoal(mob, 1.2D, true));
                mob.targetSelector.addGoal(2, new NearestAttackableTargetGoal<Player>(mob, Player.class, true));
            }
            else if (mob instanceof net.minecraft.world.entity.animal.Panda)
                mob.goalSelector.addGoal(2, new AvoidEntityGoal<Player>(mob, Player.class, (float) followRange, 2.0D, 2.0D));
            else if (mob instanceof net.minecraft.world.entity.animal.PolarBear)
                mob.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Player>(mob, Player.class, true));
            else if (mob instanceof net.minecraft.world.entity.animal.Parrot)
                mob.goalSelector.addGoal(0, new AvoidEntityGoal<Player>(mob, Player.class, (float) followRange, 1.25D, 1.25D));
            else if (mob instanceof net.minecraft.world.entity.animal.Turtle)
                mob.goalSelector.addGoal(0, new AvoidEntityGoal<Player>(mob, Player.class, (float) followRange, 1.2D, 1.2D));
            else if (mob instanceof net.minecraft.world.entity.animal.frog.Frog)
            {
                Brain brain = mob.getBrain();
                brain.sensors.put(SensorType.NEAREST_PLAYERS, SensorType.NEAREST_PLAYERS.create());
                brain.memories.put(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, Optional.empty());
                brain.addActivity(Activity.CORE, 0, ImmutableList.of(SetWalkTargetAwayFrom.entity(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, 2.0F, (int) followRange, true)));
            }
            else if (mob instanceof net.minecraft.world.entity.animal.horse.TraderLlama)
                mob.goalSelector.addGoal(1, new AvoidEntityGoal<Player>(mob, Player.class, (float) followRange, 2.0D, 2.0D));
            else if (mob instanceof net.minecraft.world.entity.animal.horse.Donkey
                  || mob instanceof net.minecraft.world.entity.animal.horse.Horse
                  || mob instanceof net.minecraft.world.entity.animal.horse.Llama
                  || mob instanceof net.minecraft.world.entity.animal.horse.Mule
                  || mob instanceof net.minecraft.world.entity.animal.horse.SkeletonHorse
                  || mob instanceof net.minecraft.world.entity.animal.horse.ZombieHorse)
                mob.goalSelector.addGoal(1, new AvoidEntityGoal<Player>(mob, Player.class, (float) followRange, 1.2D, 1.2D));
            else if (mob instanceof net.minecraft.world.entity.animal.SnowGolem)
                // 对于“玩家免疫雪球”这点，优先采纳侵入程度更小的可行方案，不对免疫进行解除。
                mob.targetSelector.addGoal(1, new NearestAttackableTargetGoal<Player>(mob, Player.class, true));
            else if (mob instanceof net.minecraft.world.entity.animal.IronGolem ironGolem)
                mob.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Player>(mob, Player.class, 10, true, false, (player) -> !ironGolem.isPlayerCreated()));
            else if (mob instanceof net.minecraft.world.entity.animal.camel.Camel)
            {
                Brain brain = mob.getBrain();
                brain.sensors.put(SensorType.NEAREST_PLAYERS, SensorType.NEAREST_PLAYERS.create());
                brain.memories.put(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, Optional.empty());
                brain.addActivity(Activity.CORE, 0, ImmutableList.of(SetWalkTargetAwayFrom.entity(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, 4.0F, (int) followRange, true)));
            }
            else if (mob instanceof net.minecraft.world.entity.npc.WanderingTrader)
                mob.goalSelector.addGoal(1, new AvoidEntityGoal<Player>(mob, Player.class, (float) followRange, 0.5D, 0.5D));
            else if (mob instanceof net.minecraft.world.entity.monster.Spider)  // 蜘蛛、洞穴蜘蛛
                mob.targetSelector.addGoal(2, new NearestAttackableTargetGoal<Player>(mob, Player.class, true));
            else if (mob instanceof net.minecraft.world.entity.monster.EnderMan enderMan)
                mob.targetSelector.addGoal(1, new EnderManWorldEnemyGoal(enderMan));
            else if (mob instanceof net.minecraft.world.entity.monster.ZombifiedPiglin)
                mob.targetSelector.addGoal(2, new NearestAttackableTargetGoal<Player>(mob, Player.class, true));
            else if (mob instanceof net.minecraft.world.entity.monster.Strider)
                mob.goalSelector.addGoal(1, new AvoidEntityGoal<Player>(mob, Player.class, (float) followRange, 1.65D, 1.65D));
        }
    }
}
