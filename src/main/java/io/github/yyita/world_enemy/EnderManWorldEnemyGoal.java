package io.github.yyita.world_enemy;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;

public class EnderManWorldEnemyGoal extends NearestAttackableTargetGoal<Player>
{
    private EnderMan enderMan;
    private int teleportTime;

    public EnderManWorldEnemyGoal(EnderMan enderMan)
    {
        super(enderMan, Player.class, false);
        this.enderMan = enderMan;
    }

    public void start()
    {
        super.start();
        this.teleportTime = 0;
    }

    public void tick()
    {
        if (this.target != null
         && !this.enderMan.isPassenger())
        {
            if (this.enderMan.isLookingAtMe((Player) this.target))
            {
                if (this.target.distanceToSqr(this.enderMan) < 16.0D)
                {
                    this.enderMan.teleport();
                }
                this.teleportTime = 0;
            }
            else if (256.0D < this.target.distanceToSqr(this.enderMan)
                  && this.adjustedTickDelay(30) <= this.teleportTime++
                  && this.enderMan.teleportTowards(this.target))
            {
                this.teleportTime = 0;
            }
        }
        super.tick();
    }
}
