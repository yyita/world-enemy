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
        super.tick();
        LivingEntity target = this.enderMan.getTarget();
        if (target == null)
            return;
        if (this.enderMan.isPassenger())
            return;
        if (this.enderMan.isLookingAtMe((Player) this.target))
        {
            if (this.enderMan.distanceToSqr(this.target) < 16.0D)
                this.enderMan.teleport();
            this.teleportTime = 0;
        }
        if (this.enderMan.distanceToSqr(target) <= 256.0D)
            return;
        if (this.adjustedTickDelay(30) < this.teleportTime++)
            return;
        if (this.enderMan.teleportTowards(target))
            this.teleportTime = 0;
    }
}
