package pl.fuzjajadrowa.locatorbar.client;

import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import pl.fuzjajadrowa.locatorbar.LocatorBar;
import pl.fuzjajadrowa.locatorbar.config.LocatorBarConfig;
import pl.fuzjajadrowa.locatorbar.waypoint.WaypointData;
import pl.fuzjajadrowa.locatorbar.waypoint.WaypointData.CompassWaypoint;
import pl.fuzjajadrowa.locatorbar.waypoint.WaypointInventory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class ClientWaypointInventory {
    private static final int INVENTORY_REFRESH_INTERVAL_TICKS = 5;
    private static Player owner;
    private static Object level;
    private static int ticksUntilRefresh;
    private static List<CompassWaypoint> waypoints = List.of();
    private static boolean recoveryCompass;
    private static GlobalPos recoveryCompassTarget;
    private static boolean recoveryCompassTargetLookupSupported;
    private static final Set<UUID> unlinkedIds = new HashSet<>();

    private ClientWaypointInventory() {}

    public static void tick(Player player) {
        if (player == null) {
            owner = null;
            level = null;
            ticksUntilRefresh = 0;
            waypoints = List.of();
            recoveryCompass = false;
            recoveryCompassTarget = null;
            recoveryCompassTargetLookupSupported = false;
            unlinkedIds.clear();
            return;
        }
        if (owner == player && level == player.level() && ticksUntilRefresh > 0) {
            ticksUntilRefresh--;
            return;
        }
        refreshNow(player);
    }

    private static void refreshNow(Player player) {
        owner = player;
        level = player.level();
        ticksUntilRefresh = INVENTORY_REFRESH_INTERVAL_TICKS - 1;
        recoveryCompass = false;
        recoveryCompassTarget = null;
        recoveryCompassTargetLookupSupported = false;
        if (!LocatorBarConfig.isEnabled() || !LocatorBarConfig.isShowWaypoints()) {
            waypoints = List.of();
            return;
        }
        List<CompassWaypoint> snapshot = new ArrayList<>();
        WaypointInventory.forEachLeaf(
                player,
                stack -> {
                    if (stack.is(Items.RECOVERY_COMPASS)) {
                        recoveryCompass = true;
                        RecoveryCompassTarget.Lookup target = RecoveryCompassTarget.read(stack, player);
                        if (target.supported()) {
                            recoveryCompassTargetLookupSupported = true;
                            if (recoveryCompassTarget == null) {
                                recoveryCompassTarget = target.pos();
                            }
                        }
                    }
                    CompassWaypoint compass = WaypointData.readCompass(stack);
                    if (compass != null && !unlinkedIds.contains(compass.id())) {
                        snapshot.add(compass);
                    }
                },
                tag -> {
                    if (WaypointData.isRecoveryCompassTag(tag)) {
                        recoveryCompass = true;
                    }
                    CompassWaypoint compass = WaypointData.readCompassFromTag(tag);
                    if (compass != null && !unlinkedIds.contains(compass.id())) {
                        snapshot.add(compass);
                    }
                }
        );
        waypoints = List.copyOf(snapshot);
    }

    public static void unlink(Player player, UUID waypointId) {
        if (waypointId == null) {
            return;
        }
        unlinkedIds.add(waypointId);
        if (player != null) {
            WaypointData.unlinkWaypoint(player, waypointId);
        }
        LocatorBar.sendUnlinkWaypoint(waypointId);
        if (player != null) {
            tick(player);
        }
    }

    public static void onLodestoneLinked(UUID waypointId) {
        if (waypointId != null) {
            unlinkedIds.remove(waypointId);
            if (owner != null) {
                refreshNow(owner);
            }
        }
    }

    static List<CompassWaypoint> waypoints(Player player) {
        return owner == player && level == player.level() ? waypoints : List.of();
    }

    static boolean hasRecoveryCompass(Player player) {
        return owner == player && level == player.level() && recoveryCompass;
    }

    static RecoveryCompassTarget.Lookup recoveryCompassTarget(Player player) {
        if (owner != player || level != player.level() || !recoveryCompass) {
            return new RecoveryCompassTarget.Lookup(false, null);
        }
        return new RecoveryCompassTarget.Lookup(recoveryCompassTargetLookupSupported, recoveryCompassTarget);
    }
}