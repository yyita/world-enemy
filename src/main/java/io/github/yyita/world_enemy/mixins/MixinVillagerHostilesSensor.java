package io.github.yyita.world_enemy.mixins;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.sensing.VillagerHostilesSensor;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VillagerHostilesSensor.class)
public abstract class MixinVillagerHostilesSensor
{
    @Inject(method = "isMatchingEntity", at = @At("HEAD"), cancellable = true)
    private void isMatchingEntity(LivingEntity pAttacker, LivingEntity pTarget, CallbackInfoReturnable<Boolean> callbackInfoReturnable)
    {
        if (pTarget instanceof Player player && !(player.isCreative() || player.isSpectator()))
        {
            double followRange = pAttacker.getAttributeValue(Attributes.FOLLOW_RANGE);
            if (player.distanceToSqr(pAttacker) <= followRange * followRange)
                callbackInfoReturnable.setReturnValue(true);
        }
    }
}
