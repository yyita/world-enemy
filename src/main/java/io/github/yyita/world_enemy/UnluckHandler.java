package io.github.yyita.world_enemy;

import com.mojang.logging.LogUtils;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod.EventBusSubscriber(modid = WorldEnemy.MOD_ID)
public class UnluckHandler
{
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int AMPLIFIER = 127;

    private static void tryAddUnluckEffect(Player player)
    {
        if (player.level().isClientSide)
            return;
        MobEffectInstance unluckEffect = player.getEffect(MobEffects.UNLUCK);
        if (unluckEffect == null || unluckEffect.getAmplifier() < AMPLIFIER || 0 <= unluckEffect.getDuration())
        {
            LOGGER.info("玩家 {} 霉运上身", player.getName().getString());
            player.addEffect(new MobEffectInstance(MobEffects.UNLUCK, MobEffectInstance.INFINITE_DURATION, AMPLIFIER, false, false, false));
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedInEvent(PlayerLoggedInEvent event)
    {
        tryAddUnluckEffect(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerRespawnEvent(PlayerRespawnEvent event)
    {
        tryAddUnluckEffect(event.getEntity());
    }
}
