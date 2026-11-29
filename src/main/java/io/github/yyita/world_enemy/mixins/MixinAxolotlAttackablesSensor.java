package io.github.yyita.world_enemy.mixins;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.sensing.AxolotlAttackablesSensor;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AxolotlAttackablesSensor.class)
public abstract class MixinAxolotlAttackablesSensor
{
    @Inject(method = "isMatchingEntity", at = @At("HEAD"), cancellable = true)
    private void isMatchingEntity(LivingEntity pAttacker, LivingEntity pTarget, CallbackInfoReturnable<Boolean> callbackInfoReturnable)
    {
        if (pTarget instanceof Player player
         && !(player.isCreative() || player.isSpectator())
         && player.isInWaterOrBubble()
         && player.distanceToSqr(pAttacker) <= 64.0D
         && Sensor.isEntityAttackable(pAttacker, player))
            callbackInfoReturnable.setReturnValue(true);
    }
}
