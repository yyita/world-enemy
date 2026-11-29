package io.github.yyita.world_enemy;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WorldEnemy.MOD_ID)
public class BossBarHandler
{
    private static final Map<UUID, ServerBossEvent> BARS = new HashMap<>();

    private static ServerBossEvent createBar(ServerPlayer player)
    {
        ServerBossEvent bar = new ServerBossEvent(
            player.getName(),
            BossEvent.BossBarColor.WHITE,
            BossEvent.BossBarOverlay.PROGRESS
        );
        bar.setDarkenScreen(true);
        bar.setProgress(player.getHealth() / player.getMaxHealth());
        bar.addPlayer(player);
        BARS.put(player.getUUID(), bar);
        return bar;
    }

    private static void destroyBar(UUID uuid)
    {
        ServerBossEvent bar = BARS.remove(uuid);
        if (bar == null)
            return;
        bar.removeAllPlayers();
    }

    private static void reattachBar(ServerPlayer player)
    {
        ServerBossEvent bar = BARS.get(player.getUUID());
        if (bar == null)
            createBar(player);
        else
        {
            bar.removeAllPlayers();
            bar.addPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event)
    {
        if (event.getEntity() instanceof ServerPlayer player)
            reattachBar(player);
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event)
    {
        destroyBar(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event)
    {
        if (event.getEntity() instanceof ServerPlayer player)
            reattachBar(player);
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event)
    {
        if (event.getEntity() instanceof ServerPlayer player)
            reattachBar(player);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event)
    {
        if (event.phase == TickEvent.Phase.END)
        {
            if (event.player.level().isClientSide)
                return;
            ServerBossEvent bar = BARS.get(event.player.getUUID());
            if (bar == null)
                return;
            bar.setProgress(event.player.getHealth() / event.player.getMaxHealth());
        }
    }
}
