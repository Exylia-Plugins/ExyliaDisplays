package net.exylia.exyliaDisplays.npc;

import net.exylia.exyliaDisplays.ExyliaDisplays;
import net.exylia.exyliaDisplays.hologram.HologramModule;
import net.exylia.lib.hologram.HologramLine;
import net.exylia.lib.model.ModelLibrary;
import net.exylia.lib.model.Models;
import net.exylia.lib.model.PluginModels;
import net.exylia.lib.text.Values;
import net.exylia.lib.ui.UiEntry;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Supplier;

/**
 * What the NPC screens show, and opening them.
 *
 * <p>Every state word comes from {@code messages/npcs.yml}, so one palette or wording change
 * restyles every screen and message at once.
 */
public final class NpcViews {

    /** The context key every screen about one NPC carries. */
    public static final String NAME = "npc_name";
    /** The context key of the model picker's filter: {@link #ALL_MODELS}, {@link #OWN_MODELS} or a kind's name. */
    static final String MODEL_FILTER = "model_filter_id";
    static final String ALL_MODELS = "ALL";
    static final String OWN_MODELS = "OWN";

    private NpcViews() {
        throw new AssertionError("No instances.");
    }

    private static ExyliaDisplays plugin() {
        return ExyliaDisplays.getInstance();
    }

    // ------------------------------------------------------------------
    // Screens
    // ------------------------------------------------------------------

    public static void openList(Player player) {
        List<UiEntry> rows = new ArrayList<>();
        NpcModule.get().store().all().forEach((name, npc) -> rows.add(UiEntry.of(name)
                .with("npc_name", name)
                .with("npc_icon", npc.skin().head())
                .with("npc_world", npc.location().world())
                .with("npc_xyz", xyz(npc))
                .withFormatted("npc_skin", skin(npc))
                .withFormatted("npc_preview", preview(npc))
                .withFormatted("npc_actions", actions(npc))
                .withFormatted("npc_status", status(name, npc))
                .build()));
        plugin().getMenus().show(player, NpcModule.MENU_LIST, Map.of("npc_count", rows.size()), rows);
    }

    public static void openHub(Player player, String name) {
        StoredNpc npc = NpcModule.get().store().get(name).orElse(null);
        if (npc == null) {
            openList(player);
            return;
        }
        plugin().getMenus().show(player, NpcModule.MENU_HUB, context(name, npc), null);
    }

    public static void openEquipment(Player player, String name) {
        StoredNpc npc = NpcModule.get().store().get(name).orElse(null);
        if (npc == null) {
            openList(player);
            return;
        }
        NpcsMessages.States states = NpcsMessages.get().states();
        Map<String, Object> context = context(name, npc);
        for (String slot : StoredNpc.SLOTS) {
            String icon = worn(npc, slot);
            context.put("npc_eq_" + slot, icon.isEmpty() ? "LIGHT_GRAY_STAINED_GLASS_PANE" : icon);
            context.put("npc_eq_" + slot + "_state", icon.isEmpty() ? states.emptySlot() : states.wornSlot());
        }
        plugin().getMenus().show(player, NpcModule.MENU_EQUIPMENT, context, null);
    }

    /**
     * The performance picker: every ExyliaEmotes emote and every animation file, a row each, to
     * put on one of the NPC's triggers or to try on it.
     */
    public static void openPerformances(Player player, String name) {
        StoredNpc npc = NpcModule.get().store().get(name).orElse(null);
        if (npc == null) {
            openList(player);
            return;
        }
        NpcsMessages.Animations words = NpcsMessages.get().animations();
        List<UiEntry> rows = new ArrayList<>();
        NpcPerformances.catalog().emotes().values().forEach(emote -> rows.add(UiEntry.of("emote:" + emote.id())
                .with("perf_icon", emote.material())
                .withFormatted("perf_name", emote.name())
                .withVerbatim("perf_value", "emote:" + emote.id())
                .withFormatted("perf_kind", words.kindEmote())
                .build()));
        NpcPerformances.catalog().animations().forEach(file -> rows.add(UiEntry.of("anim:" + file)
                .with("perf_icon", "MUSIC_DISC_CAT")
                .withFormatted("perf_name", "{primary}&l" + Values.inert(file.toUpperCase(java.util.Locale.ROOT)))
                .withVerbatim("perf_value", "anim:" + file)
                .withFormatted("perf_kind", words.kindAnimation())
                .build()));
        Map<String, Object> context = context(name, npc);
        context.put("perf_count", rows.size());
        plugin().getMenus().show(player, NpcModule.MENU_PERFORMANCES, context, rows);
    }

    /**
     * The model picker: the server's own Blockbench models first, then the ones ExyliaLib ships
     * with, narrowed to one kind. No library model is read to list it.
     */
    public static void openModels(Player player, String name, String filter) {
        StoredNpc npc = NpcModule.get().store().get(name).orElse(null);
        if (npc == null) {
            openList(player);
            return;
        }
        NpcsMessages.ModelPicker words = NpcsMessages.get().models();
        PluginModels models = Models.of(plugin().getPlugin());
        List<UiEntry> rows = new ArrayList<>();
        if (filter.equals(ALL_MODELS) || filter.equals(OWN_MODELS)) {
            new TreeMap<>(models.models()).forEach((id, model) -> rows.add(modelRow(npc, id)
                    .with("model_icon", "PAINTING")
                    .withFormatted("model_kind", words.own())
                    .with("model_cubes", model.parts())
                    .with("model_animations", model.animations().size())
                    .withFormatted("model_author", words.yours())
                    .withFormatted("model_click", words.useOwn())
                    .build()));
        }
        var own = models.names();
        for (ModelLibrary.Kind kind : ModelLibrary.Kind.values()) {
            if (!filter.equals(ALL_MODELS) && !filter.equals(kind.name())) continue;
            ModelLibrary.entries().stream()
                    .filter(entry -> entry.kind() == kind && !own.contains(entry.name()))
                    .forEach(entry -> rows.add(modelRow(npc, entry.name())
                            .with("model_icon", entry.icon().name())
                            .withFormatted("model_kind", words.kind(kind))
                            .with("model_cubes", entry.cubes())
                            .with("model_animations", entry.animations().size())
                            .with("model_author", entry.author())
                            .withFormatted("model_click", words.useLibrary())
                            .build()));
        }
        Map<String, Object> context = context(name, npc);
        context.put(MODEL_FILTER, filter);
        context.put("model_filter", filterName(filter));
        context.put("model_count", rows.size());
        plugin().getMenus().show(player, NpcModule.MENU_MODELS, context, rows);
    }

    private static UiEntry.Builder modelRow(StoredNpc npc, String model) {
        return UiEntry.of(model).with("model_name", model.replace('_', ' '))
                .with("model_glow", String.valueOf(npc.model().name().equalsIgnoreCase(model)));
    }

    /** The filter one step after or before another, round and round. */
    static String modelFilter(String shown, int step) {
        List<String> order = new ArrayList<>(List.of(ALL_MODELS, OWN_MODELS));
        for (ModelLibrary.Kind kind : ModelLibrary.Kind.values()) order.add(kind.name());
        return order.get(Math.floorMod(Math.max(0, order.indexOf(shown)) + step, order.size()));
    }

    private static String filterName(String filter) {
        NpcsMessages.ModelPicker words = NpcsMessages.get().models();
        return switch (filter) {
            case ALL_MODELS -> words.all();
            case OWN_MODELS -> words.own();
            default -> words.kind(ModelLibrary.Kind.valueOf(filter));
        };
    }

    /** The model drawn instead of the player body, or the words for the player body. */
    static String model(StoredNpc npc) {
        NpcsMessages.ModelPicker words = NpcsMessages.get().models();
        if (!npc.model().isSet()) return words.playerBody();
        return Values.of().putText("model", npc.model().name())
                .apply(Models.of(plugin().getPlugin()).available().contains(npc.model().name().toLowerCase(java.util.Locale.ROOT))
                        ? words.worn() : words.missing());
    }

    // ------------------------------------------------------------------
    // Values
    // ------------------------------------------------------------------

    /** Everything a screen about one NPC may show. */
    public static Map<String, Object> context(String name, StoredNpc npc) {
        Map<String, Object> context = new HashMap<>(values(name, npc).map());
        context.put(NAME, name);
        context.put("npc_icon", npc.skin().head());
        context.put("npc_preview", preview(npc));
        context.put("npc_height", number(npc.label().heightOffset()));
        // Changes while the screen is open, so it is read every time the screen redraws.
        context.put("npc_viewers", (Supplier<Object>) () -> NpcModule.get() == null ? 0
                : NpcModule.get().renderer().viewers(name));
        // Live while the screen is open: an edit from a window or a command changes it.
        context.put("npc_undo", (Supplier<Object>) () -> NpcModule.get() == null ? 0 : NpcModule.get().store().undoable(name));
        // Paused from another screen or a command, and a performance that starts and ends on its own.
        context.put("npc_motion", (Supplier<Object>) () -> motion(name));
        context.put("npc_performing", (Supplier<Object>) () -> NpcModule.get() != null
                && NpcModule.get().renderer().isPerforming(name) ? NpcsMessages.get().states().yes() : NpcsMessages.get().states().no());
        return context;
    }

    /** The values a message about one NPC may name. */
    public static Values values(String name, StoredNpc npc) {
        NpcsMessages.States states = NpcsMessages.get().states();
        StoredNpc.Interactions click = npc.interactions();
        return Values.of()
                .putText("name", name)
                .put("world", npc.location().world())
                .put("x", number(npc.location().x()))
                .put("y", number(npc.location().y()))
                .put("z", number(npc.location().z()))
                .put("yaw", number(npc.location().yaw()))
                .put("pitch", number(npc.location().pitch()))
                .put("xyz", xyz(npc))
                .put("status", status(name, npc))
                .put("skin", skin(npc))
                .put("model", model(npc))
                .put("pose", npc.pose().name())
                .put("scale", number(npc.scale()))
                .put("glow", glow(npc))
                .put("look", npc.look().mode().name())
                .put("look_range", number(npc.look().range()))
                .put("view_distance", number(npc.viewDistance()))
                .put("permission", permission(npc.permission()))
                .put("label", npc.label().lines().isEmpty() ? states.nothing()
                        : Values.of("count", npc.label().lines().size()).apply(states.labelLines()))
                .put("link", link(npc))
                .put("actions", actions(npc))
                .put("use_permission", permission(click.permission()))
                .put("cooldown", number(click.cooldown() / 1000.0))
                .put("face_clicker", click.faceClicker() ? states.yes() : states.no())
                .put("equipment", npc.equipment().isEmpty() ? states.nothing()
                        : Values.of("count", npc.equipment().size()).apply(states.equipmentCount()))
                .put("sitting", npc.sitting() ? states.yes() : states.no())
                .put("anim_left", animation(npc.animations().leftClick()))
                .put("anim_right", animation(npc.animations().rightClick()))
                .put("anim_idle", animation(npc.animations().idle()))
                .put("anim_idle_every", seconds(npc.animations().idleEvery()))
                .put("anim_greet", animation(npc.animations().greet()))
                .put("anim_greet_range", number(npc.animations().greetRange()))
                .put("anim_greet_cooldown", seconds(npc.animations().greetCooldown()))
                .put("anim_perform_range", number(npc.animations().performRange()))
                .put("anim_idle_continuous", npc.animations().idleContinuous() ? states.yes() : states.no())
                .put("group", npc.group().isBlank() ? states.nothing() : "{info}" + Values.inert(npc.group()))
                .put("motion", motion(name));
    }

    /** Whether it acts on its own or was paused, in the words of messages/npcs.yml. */
    static String motion(String name) {
        NpcsMessages.Playback words = NpcsMessages.get().playback();
        return NpcModule.get() != null && NpcModule.get().renderer().isPaused(name) ? words.statePaused() : words.stateAuto();
    }

    /** What a trigger plays, or the word for nothing; frames written in place are too long for a lore line. */
    static String animation(String text) {
        if (text.isBlank()) return NpcsMessages.get().states().nothing();
        if (text.toLowerCase(java.util.Locale.ROOT).contains("keys:")) return NpcsMessages.get().animations().customPerformance();
        return Values.of().putText("animation", text).apply(NpcsMessages.get().animations().playing());
    }

    /** A length of time as the windows take it back: {@code 20s}, {@code 0.5s}. */
    static String seconds(java.time.Duration duration) {
        return number(duration.toMillis() / 1000.0) + "s";
    }

    /** What is worn in a slot, as its icon string, or empty. */
    static String worn(StoredNpc npc, String slot) {
        return npc.equipment().entrySet().stream()
                .filter(entry -> StoredNpc.slot(entry.getKey()) == StoredNpc.slot(slot))
                .map(Map.Entry::getValue).findFirst().orElse("");
    }

    static String skin(StoredNpc npc) {
        NpcsMessages.States states = NpcsMessages.get().states();
        StoredNpc.Skin skin = npc.skin();
        return switch (skin.type()) {
            case PLAYER -> skin.player().isBlank() ? states.skinNone()
                    : Values.of().putText("player", skin.player()).apply(states.skinPlayer());
            case TEXTURE -> skin.texture().isBlank() ? states.skinNone() : states.skinTexture();
            case MIRROR -> states.skinMirror();
            case NONE -> states.skinNone();
        };
    }

    /** The first label line with text, as the label writes it, for a list row. */
    static String preview(StoredNpc npc) {
        for (String raw : npc.label().lines()) {
            HologramLine line = HologramLine.parse(raw);
            if (!line.isModel() && !line.text().isBlank()) return line.text();
        }
        return NpcsMessages.get().states().nothing();
    }

    static String actions(StoredNpc npc) {
        int count = npc.interactions().actions().size();
        NpcsMessages.States states = NpcsMessages.get().states();
        return count == 0 ? states.nothing() : Values.of("count", count).apply(states.actionCount());
    }

    static String status(String name, StoredNpc npc) {
        NpcsMessages.States states = NpcsMessages.get().states();
        if (!npc.enabled()) return states.disabled();
        return NpcModule.get().renderer().isWaiting(name) ? states.waiting() : states.enabled();
    }

    private static String link(StoredNpc npc) {
        NpcsMessages.States states = NpcsMessages.get().states();
        String hologram = npc.linkedHologram();
        if (hologram.isBlank()) return states.nothing();
        HologramModule holograms = HologramModule.get();
        if (holograms != null && !holograms.store().exists(hologram)) {
            return Values.of().putText("hologram", hologram).apply(states.linkMissing());
        }
        return "{info}" + Values.inert(hologram);
    }

    /** The outline colour, written in itself. */
    private static String glow(StoredNpc npc) {
        int rgb = npc.glowRgb();
        if (rgb < 0) return NpcsMessages.get().states().noGlow();
        String hex = String.format("#%06x", rgb);
        return "<" + hex + ">" + hex;
    }

    private static String permission(String node) {
        return node.isBlank() ? NpcsMessages.get().states().everyone() : "{info}" + Values.inert(node);
    }

    static String xyz(StoredNpc npc) {
        return number(npc.location().x()) + " " + number(npc.location().y()) + " " + number(npc.location().z());
    }

    /** A number as people write it: {@code 2}, {@code 0.25}, never {@code 2.0} or {@code 1E+1}. */
    public static String number(double value) {
        return net.exylia.lib.format.Numbers.trimmed(value, 2);
    }
}
