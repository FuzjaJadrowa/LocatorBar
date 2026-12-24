package pl.fuzjajadrowa.locatorbar.config;

import com.google.gson.annotations.SerializedName;
import pl.fuzjajadrowa.locatorbar.config.LocatorBarEnums.CoordinatesFormat;
import pl.fuzjajadrowa.locatorbar.config.LocatorBarEnums.DaysDisplayOrder;
import pl.fuzjajadrowa.locatorbar.config.LocatorBarEnums.LocatorBarStyle;
import pl.fuzjajadrowa.locatorbar.config.LocatorBarEnums.PlayerMarkerType;
import pl.fuzjajadrowa.locatorbar.config.LocatorBarServerConfig.ServerSettings;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class LocatorBarConfig {
    private static final Path CONFIG_PATH = Path.of("config", "locatorbar.json");
    public static final float INFINITE_PLAYER_HEAD_DISTANCE = 60_000_000.0F;
    private static LocatorBarConfigData data = new LocatorBarConfigData();
    private static volatile ServerSettings serverSettings;
    private static final ConfigFile<LocatorBarConfigData> FILE = new ConfigFile<>(CONFIG_PATH, LocatorBarConfigData.class);

    private LocatorBarConfig() {
    }

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }

        data = FILE.read(LocatorBarConfigData::new);
        normalize();
        save();
    }

    private static void normalize() {
        if (data.style == null) {
            data.style = LocatorBarStyle.REWORKED;
        }
        if (data.coordinatesFormat == null) {
            data.coordinatesFormat = CoordinatesFormat.XYZ;
        }
        if (data.daysDisplayOrder == null) {
            data.daysDisplayOrder = DaysDisplayOrder.DAYS_UNDER_COORDS;
        }
        if (data.waypoints == null) {
            data.waypoints = new HashMap<>();
        }

        if (data.version < 2) {
            if (!data.showPlayerHeads) {
                data.playerMarkerType = PlayerMarkerType.OFF;
            } else {
                data.playerMarkerType = PlayerMarkerType.HEADS;
            }
            data.playerMarkersScale = data.playerHeadsScale;
            data.playerMarkerOutline = data.playerHeadOutline;
            data.version = 2;
        }

        if (data.playerMarkerType == null) data.playerMarkerType = PlayerMarkerType.HEADS;
        data.waypoints.entrySet().removeIf(entry -> entry.getValue() == null || entry.getValue().world == null);

        data.scale = clamp(data.scale, 0.5F, 2.0F);
        data.customOffsetX = clampInt(data.customOffsetX, -500, 500);
        data.customOffsetY = clampInt(data.customOffsetY, -500, 500);
        data.viewAngle = clamp(data.viewAngle, 30.0F, 180.0F);
        data.worldDirectionsScale = clamp(data.worldDirectionsScale, 0.5F, 2.0F);
        data.playerMarkersScale = clamp(data.playerMarkersScale, 0.5F, 2.0F);
        data.playerMarkerFadeStartDistance = clamp(data.playerMarkerFadeStartDistance, 0.0F, INFINITE_PLAYER_HEAD_DISTANCE);
        data.playerMarkerFadeToMinDistance = clamp(data.playerMarkerFadeToMinDistance, data.playerMarkerFadeStartDistance, INFINITE_PLAYER_HEAD_DISTANCE);
        data.playerMarkerHideDistance = clamp(data.playerMarkerHideDistance, data.playerMarkerFadeToMinDistance, INFINITE_PLAYER_HEAD_DISTANCE);
        data.playerMarkerMinAlphaPercent = clamp(data.playerMarkerMinAlphaPercent, 0.0F, 100.0F);
        data.maxVisiblePlayers = clampInt(data.maxVisiblePlayers, 1, 64);
        data.waypointsScale = clamp(data.waypointsScale, 0.5F, 2.0F);
        data.maxVisibleWaypoints = clampInt(data.maxVisibleWaypoints, 1, 64);
        data.deathWaypointHideDistance = clamp(data.deathWaypointHideDistance, 0.0F, 128.0F);

    }

    public static void save() {
        normalize();
        FILE.save(data);
    }

    public static LocatorBarStyle getStyle() {
        ServerSettings server = serverSettings;
        return server == null ? data.style : server.style();
    }

    public static void setStyle(LocatorBarStyle style) {
        data.style = style;
    }

    public static boolean isEnabled() {
        return getStyle() != LocatorBarStyle.OFF;
    }

    public static float getScale() {
        return data.scale;
    }

    public static void setScale(float scale) {
        data.scale = clamp(scale, 0.5F, 2.0F);
    }

    public static int getCustomOffsetX() {
        return data.customOffsetX;
    }

    public static void setCustomOffsetX(int customOffsetX) {
        data.customOffsetX = clampInt(customOffsetX, -500, 500);
    }

    public static int getCustomOffsetY() {
        return data.customOffsetY;
    }

    public static void setCustomOffsetY(int customOffsetY) {
        data.customOffsetY = clampInt(customOffsetY, -500, 500);
    }

    public static float getViewAngle() {
        return data.viewAngle;
    }

    public static void setViewAngle(float viewAngle) {
        data.viewAngle = clamp(viewAngle, 30.0F, 180.0F);
    }

    public static boolean isShowCoordinates() {
        ServerSettings server = serverSettings;
        return server == null ? data.showCoordinates : server.showCoordinates();
    }

    public static void setShowCoordinates(boolean showCoordinates) {
        data.showCoordinates = showCoordinates;
    }

    public static boolean isElementsOnXpBar() {
        return data.elementsOnXpBar;
    }

    public static void setElementsOnXpBar(boolean elementsOnXpBar) {
        data.elementsOnXpBar = elementsOnXpBar;
    }

    public static CoordinatesFormat getCoordinatesFormat() {
        return data.coordinatesFormat;
    }

    public static void setCoordinatesFormat(CoordinatesFormat coordinatesFormat) {
        data.coordinatesFormat = coordinatesFormat;
    }

    public static boolean isShowDays() {
        ServerSettings server = serverSettings;
        return server == null ? data.showDays : server.showDays();
    }

    public static void setShowDays(boolean showDays) {
        data.showDays = showDays;
    }

    public static DaysDisplayOrder getDaysDisplayOrder() {
        return data.daysDisplayOrder;
    }

    public static void setDaysDisplayOrder(DaysDisplayOrder daysDisplayOrder) {
        data.daysDisplayOrder = daysDisplayOrder;
    }

    public static boolean isShowWorldDirections() {
        ServerSettings server = serverSettings;
        return server == null ? data.showWorldDirections : server.showWorldDirections();
    }

    public static void setShowWorldDirections(boolean showWorldDirections) {
        data.showWorldDirections = showWorldDirections;
    }

    public static float getWorldDirectionsScale() {
        return data.worldDirectionsScale;
    }

    public static void setWorldDirectionsScale(float worldDirectionsScale) {
        data.worldDirectionsScale = clamp(worldDirectionsScale, 0.5F, 2.0F);
    }

    public static PlayerMarkerType getPlayerMarkerType() {
        ServerSettings server = serverSettings;
        return server == null ? data.playerMarkerType : server.playerMarkerType();
    }

    public static void setPlayerMarkerType(PlayerMarkerType type) {
        data.playerMarkerType = type;
    }

    public static float getPlayerMarkersScale() {
        return data.playerMarkersScale;
    }

    public static void setPlayerMarkersScale(float scale) {
        data.playerMarkersScale = clamp(scale, 0.5F, 2.0F);
    }

    public static boolean isPlayerMarkerOutline() {
        return data.playerMarkerOutline;
    }

    public static void setPlayerMarkerOutline(boolean outline) {
        data.playerMarkerOutline = outline;
    }

    public static int getMaxVisiblePlayers() {
        ServerSettings server = serverSettings;
        return server == null ? data.maxVisiblePlayers : server.maxVisiblePlayers();
    }

    public static void setMaxVisiblePlayers(int maxVisiblePlayers) {
        data.maxVisiblePlayers = clampInt(maxVisiblePlayers, 1, 64);
    }

    public static float getPlayerMarkerFadeStartDistance() {
        ServerSettings server = serverSettings;
        return server == null ? data.playerMarkerFadeStartDistance : server.playerMarkerFadeStartDistance();
    }

    public static void setPlayerMarkerFadeStartDistance(float val) {
        data.playerMarkerFadeStartDistance = clamp(val, 0.0F, INFINITE_PLAYER_HEAD_DISTANCE);
        normalize();
    }

    public static float getPlayerMarkerFadeToMinDistance() {
        ServerSettings server = serverSettings;
        return server == null ? data.playerMarkerFadeToMinDistance : server.playerMarkerFadeToMinDistance();
    }

    public static void setPlayerMarkerFadeToMinDistance(float val) {
        data.playerMarkerFadeToMinDistance = clamp(val, 0.0F, INFINITE_PLAYER_HEAD_DISTANCE);
        normalize();
    }

    public static float getPlayerMarkerHideDistance() {
        ServerSettings server = serverSettings;
        return server == null ? data.playerMarkerHideDistance : server.playerMarkerHideDistance();
    }

    public static void setPlayerMarkerHideDistance(float val) {
        data.playerMarkerHideDistance = clamp(val, 0.0F, INFINITE_PLAYER_HEAD_DISTANCE);
        normalize();
    }

    public static float getPlayerMarkerMinAlpha() {
        ServerSettings server = serverSettings;
        float percent = server == null ? data.playerMarkerMinAlphaPercent : server.playerMarkerMinAlphaPercent();
        return clamp(percent, 0.0F, 100.0F) / 100.0F;
    }

    public static void setPlayerMarkerMinAlphaPercent(float val) {
        data.playerMarkerMinAlphaPercent = clamp(val, 0.0F, 100.0F);
    }

    public static boolean isShowWaypoints() {
        ServerSettings server = serverSettings;
        return server == null ? data.showWaypoints : server.showWaypoints();
    }

    public static void setShowWaypoints(boolean showWaypoints) {
        data.showWaypoints = showWaypoints;
    }

    public static boolean isShowDeathWaypoint() {
        ServerSettings server = serverSettings;
        return server == null ? data.showDeathWaypoint : server.showDeathWaypoint();
    }

    public static void setShowDeathWaypoint(boolean showDeathWaypoint) {
        data.showDeathWaypoint = showDeathWaypoint;
    }

    public static float getDeathWaypointHideDistance() {
        return data.deathWaypointHideDistance;
    }

    public static float getWaypointsScale() {
        return data.waypointsScale;
    }

    public static void setWaypointsScale(float waypointsScale) {
        data.waypointsScale = clamp(waypointsScale, 0.5F, 2.0F);
    }

    public static int getMaxVisibleWaypoints() {
        ServerSettings server = serverSettings;
        return server == null ? data.maxVisibleWaypoints : server.maxVisibleWaypoints();
    }

    public static void setMaxVisibleWaypoints(int maxVisibleWaypoints) {
        data.maxVisibleWaypoints = clampInt(maxVisibleWaypoints, 1, 64);
    }

    public static Map<UUID, WaypointConfig> getWaypoints() {
        return data.waypoints;
    }

    public static WaypointConfig getWaypointConfig(UUID id) {
        return data.waypoints.get(id);
    }

    public static void setWaypointConfig(UUID id, WaypointConfig config) {
        data.waypoints.put(id, config);
    }

    public static void removeWaypointConfig(UUID id) {
        data.waypoints.remove(id);
    }

    public static boolean hasServerSettings() {
        return serverSettings != null;
    }

    public static ServerSettings getServerSettings() {
        return serverSettings;
    }

    public static void applyServerSettings(ServerSettings settings) {
        serverSettings = settings;
    }

    public static void clearServerSettings() {
        serverSettings = null;
    }

    private static float clamp(float value, float min, float max) {
        return Float.isNaN(value) ? min : Math.max(min, Math.min(max, value));
    }

    private static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static final class WaypointConfig {
        @SerializedName("world")
        public String world;
        @SerializedName("color")
        public int color;
        @SerializedName("character")
        public String character;
        @SerializedName("visible")
        public boolean visible = true;

        public WaypointConfig(String world, int color, String character, boolean visible) {
            this.world = world;
            this.color = color;
            this.character = character == null || character.isEmpty() ? null : character.substring(0, Character.charCount(character.codePointAt(0)));
            this.visible = visible;
        }
    }

    private static final class LocatorBarConfigData {
        @SerializedName("version")
        private int version = 1;

        @SerializedName("style")
        private LocatorBarStyle style = LocatorBarStyle.REWORKED;

        @SerializedName("scale")
        private float scale = 1.0F;

        @SerializedName("customOffsetX")
        private int customOffsetX = 0;

        @SerializedName("customOffsetY")
        private int customOffsetY = 0;

        @SerializedName("viewAngle")
        private float viewAngle = 90.0F;

        @SerializedName("showCoordinates")
        private boolean showCoordinates = true;

        @SerializedName("elementsOnXpBar")
        private boolean elementsOnXpBar = true;

        @SerializedName("coordinatesFormat")
        private CoordinatesFormat coordinatesFormat = CoordinatesFormat.XYZ;

        @SerializedName("showDays")
        private boolean showDays = false;

        @SerializedName("daysDisplayOrder")
        private DaysDisplayOrder daysDisplayOrder = DaysDisplayOrder.DAYS_UNDER_COORDS;

        @SerializedName("showWorldDirections")
        private boolean showWorldDirections = true;

        @SerializedName("worldDirectionsScale")
        private float worldDirectionsScale = 1.0F;

        // Deprecated fields for migration
        @SerializedName("showPlayerHeads")
        private boolean showPlayerHeads = true;
        @SerializedName("playerHeadsScale")
        private float playerHeadsScale = 1.0F;
        @SerializedName("playerHeadOutline")
        private boolean playerHeadOutline = false;
        // ---

        @SerializedName("playerMarkerType")
        private PlayerMarkerType playerMarkerType = PlayerMarkerType.HEADS;

        @SerializedName("playerMarkersScale")
        private float playerMarkersScale = 1.0F;

        @SerializedName("playerMarkerOutline")
        private boolean playerMarkerOutline = false;

        @SerializedName("playerMarkerFadeStartDistance")
        private float playerMarkerFadeStartDistance = ServerSettings.DEFAULT_PLAYER_MARKER_FADE_START_DISTANCE;

        @SerializedName("playerMarkerFadeToMinDistance")
        private float playerMarkerFadeToMinDistance = ServerSettings.DEFAULT_PLAYER_MARKER_FADE_TO_MIN_DISTANCE;

        @SerializedName("playerMarkerHideDistance")
        private float playerMarkerHideDistance = ServerSettings.DEFAULT_PLAYER_MARKER_HIDE_DISTANCE;

        @SerializedName("playerMarkerMinAlphaPercent")
        private float playerMarkerMinAlphaPercent = ServerSettings.DEFAULT_PLAYER_MARKER_MIN_ALPHA_PERCENT;

        @SerializedName("maxVisiblePlayers")
        private int maxVisiblePlayers = 16;

        @SerializedName("showWaypoints")
        private boolean showWaypoints = true;

        @SerializedName("showDeathWaypoint")
        private boolean showDeathWaypoint = true;

        @SerializedName("deathWaypointHideDistance")
        private float deathWaypointHideDistance = 4.0F;

        @SerializedName("waypointsScale")
        private float waypointsScale = 1.0F;

        @SerializedName("maxVisibleWaypoints")
        private int maxVisibleWaypoints = 16;

        @SerializedName("waypoints")
        private Map<UUID, WaypointConfig> waypoints = new HashMap<>();
    }
}
