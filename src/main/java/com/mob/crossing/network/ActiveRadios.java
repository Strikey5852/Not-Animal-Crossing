package com.mob.crossing.network;

import com.mob.crossing.MobCrossing;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@EventBusSubscriber(modid = MobCrossing.MODID)
public class ActiveRadios {
    private static Set<UUID> active = new HashSet<>();
    private static Set<UUID> ticked = new HashSet<>();

    public static void tick(UUID id) {
        ticked.add(id);
    }

    @SubscribeEvent
    static void onServerTick(ServerTickEvent.Post event) {
        active.removeAll(ticked);
        active.forEach(id -> PacketDistributor.sendToAllPlayers(new RadioStopPayload(id)));
        active = ticked;
        ticked = new HashSet<>();
    }

    @SubscribeEvent
    static void onServerStopped(ServerStoppedEvent event) {
        active.clear();
        ticked.clear();
    }
}
