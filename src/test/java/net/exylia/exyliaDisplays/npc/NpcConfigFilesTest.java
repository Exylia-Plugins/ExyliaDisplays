package net.exylia.exyliaDisplays.npc;

import net.exylia.exyliaDisplays.common.store.Place;
import net.exylia.exyliaDisplays.config.DisplaysConfig;
import net.exylia.lib.config.ConfigFile;
import net.exylia.lib.config.Configs;
import net.exylia.lib.npc.NpcAnimations;
import net.exylia.lib.npc.NpcLook;
import net.exylia.lib.npc.NpcPose;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import net.exylia.lib.model.ModelReactions;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** npcs.yml, the npcs section of config.yml and messages/npcs.yml, through ExyliaLib's config module. */
class NpcConfigFilesTest {

    @TempDir
    Path folder;

    private Plugin plugin() {
        return (Plugin) Proxy.newProxyInstance(Plugin.class.getClassLoader(), new Class<?>[]{Plugin.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getName" -> "ExyliaDisplaysTest";
                    case "getDataFolder" -> folder.toFile();
                    case "getLogger" -> Logger.getLogger("ExyliaDisplaysTest");
                    case "getResource" -> NpcConfigFilesTest.class.getClassLoader().getResourceAsStream((String) args[0]);
                    case "isEnabled" -> true;
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    case "toString" -> "ExyliaDisplaysTest";
                    default -> null;
                });
    }

    @AfterEach
    void release() {
        Configs.releaseAll();
    }

    @Test
    @DisplayName("an NPC saved to npcs.yml reads back the same, every section included")
    void npcsRoundTrip() throws IOException {
        ConfigFile<NpcFile> file = Configs.define(plugin(), "npcs", NpcFile.class).load();
        StoredNpc guide = new StoredNpc()
                .withLocation(new Place("lobby", 0.5, 64, -3.5, 180, 0))
                .withSkin(StoredNpc.Skin.texture("dGV4dHVyZQ==", "c2lnbmF0dXJl"))
                .withPose(NpcPose.SNEAKING)
                .withScale(1.5)
                .withGlow("#8a51c4")
                .withEquipment(Map.of("hand", "DIAMOND_SWORD"))
                .withLook(new StoredNpc.Look(NpcLook.NEAREST, 6))
                .withPermission("vip.see")
                .withLabelLines(List.of("<size:1.2>{primary}&lGUIDE"))
                .withLinkedHologram("spawn")
                .withInteractions(new StoredNpc.Interactions(List.of("right: [SAY] Hi;3s", "left: spawn"),
                        "guide.use", 2500, "{error}No.", "", false));
        file.update(current -> new NpcFile(Map.of("guide", guide)));

        String written = Files.readString(folder.resolve("npcs.yml"));
        assertTrue(written.contains("linked-hologram: spawn"), written);
        assertTrue(written.contains("face-clicker: false"), written);

        Configs.releaseAll();
        NpcFile read = Configs.define(plugin(), "npcs", NpcFile.class).load().get();
        assertEquals(guide, read.npcs().get("guide"));
    }

    @Test
    @DisplayName("animations and sitting are written to npcs.yml and read back the same")
    void animationsRoundTrip() throws IOException {
        ConfigFile<NpcFile> file = Configs.define(plugin(), "npcs", NpcFile.class).load();
        StoredNpc guide = new StoredNpc().withLocation(new Place("lobby", 0.5, 64, -3.5, 180, 0))
                .withSitting(true)
                .withAnimations(new NpcAnimations("wave", "swing, 250ms, hurt", "emote:bow", Duration.ofSeconds(15),
                        "follow:2;keys:0.3 arm_r=150,0,20 | 0.4 stand", 6.0, Duration.ofSeconds(45), 12.5));
        file.update(current -> new NpcFile(Map.of("guide", guide)));

        String written = Files.readString(folder.resolve("npcs.yml"));
        assertTrue(written.contains("sitting: true"), written);
        assertTrue(written.contains("left-click: wave"), written);

        Configs.releaseAll();
        StoredNpc read = Configs.define(plugin(), "npcs", NpcFile.class).load().get().npcs().get("guide");
        assertEquals(guide, read);
        assertEquals(Duration.ofSeconds(15), read.animations().idleEvery());
        assertEquals(12.5, read.animations().performRange());
        assertTrue(written.contains("perform-range: 12.5"), written);
        // An edit of one trigger keeps the perform range.
        assertEquals(12.5, read.withAnimation("idle", "nod").animations().performRange());
        assertTrue(written.contains("idle-continuous: false"), written);
    }

    @Test
    @DisplayName("a model NPC is written to npcs.yml and read back, and a file without one keeps the player body")
    void modelRoundTrip() throws IOException {
        ConfigFile<NpcFile> file = Configs.define(plugin(), "npcs", NpcFile.class).load();
        StoredNpc knight = new StoredNpc().withLocation(new Place("lobby", 0.5, 64, -3.5, 180, 0))
                .withModel(new StoredNpc.ModelLook("practice", new StoredNpc.Hover(6, 1.2, "#ffd700", ""),
                        "notice", "greet", "join", "ENTITY_PLAYER_ATTACK_CRIT|0.8|1.1"));
        file.update(current -> new NpcFile(Map.of("knight", knight, "bob", new StoredNpc())));

        String written = Files.readString(folder.resolve("npcs.yml"));
        assertTrue(written.contains("name: practice"), written);
        assertTrue(written.contains("on-click: join"), written);

        Configs.releaseAll();
        Map<String, StoredNpc> read = Configs.define(plugin(), "npcs", NpcFile.class).load().get().npcs();
        assertEquals(knight, read.get("knight"));
        assertTrue(read.get("knight").model().isSet());
        assertFalse(read.get("bob").model().isSet());
        ModelReactions reactions = read.get("knight").model().reactions(read.get("knight").animations());
        assertEquals(0xffd700, reactions.hoverGlow());
        assertEquals(1.2, reactions.hoverScale());
        assertEquals("join", reactions.clickAnimation());
        assertEquals(4.0, reactions.greetRange());
    }

    @Test
    @DisplayName("a continuous idle and a group are written to npcs.yml and read back")
    void continuousIdleRoundTrip() throws IOException {
        ConfigFile<NpcFile> file = Configs.define(plugin(), "npcs", NpcFile.class).load();
        StoredNpc dancer = new StoredNpc().withLocation(new Place("lobby", 0.5, 64, -3.5, 180, 0))
                .withAnimation("idle", "anim:wave");
        dancer = dancer.withAnimations(dancer.animations().withIdleContinuous(true)).withGroup("stage");
        StoredNpc saved = dancer;
        file.update(current -> new NpcFile(Map.of("dancer", saved)));

        String written = Files.readString(folder.resolve("npcs.yml"));
        assertTrue(written.contains("idle-continuous: true"), written);
        assertTrue(written.contains("idle-group: stage"), written);

        Configs.releaseAll();
        StoredNpc read = Configs.define(plugin(), "npcs", NpcFile.class).load().get().npcs().get("dancer");
        assertEquals(saved, read);
        assertTrue(read.animations().idleContinuous());
        assertEquals("stage", read.group());
    }

    @Test
    @DisplayName("a hand-written NPC with only a location gets the defaults, and durations read as written")
    void sparseNpc() throws IOException {
        Files.writeString(folder.resolve("npcs.yml"), """
                npcs:
                  bob:
                    location:
                      world: lobby
                      x: 1
                      y: 65
                      z: 2
                    skin:
                      type: PLAYER
                      player: Notch
                    interactions:
                      actions:
                        - 'right: spawn'
                      cooldown: 2s
                """);
        StoredNpc bob = Configs.define(plugin(), "npcs", NpcFile.class).load().get().npcs().get("bob");
        assertEquals("lobby", bob.location().world());
        assertEquals(0, bob.location().yaw());
        assertTrue(bob.enabled());
        assertEquals(NpcPose.STANDING, bob.pose());
        assertEquals(StoredNpc.Skin.player("Notch"), bob.skin());
        assertEquals(List.of("right: spawn"), bob.interactions().actions());
        assertEquals(2000, bob.interactions().cooldown());
        assertTrue(bob.interactions().faceClicker());
        assertTrue(bob.label().lines().isEmpty());
        assertEquals(48.0, bob.viewDistance());
        assertFalse(bob.sitting());
        assertTrue(bob.animations().isEmpty());
        assertFalse(bob.animations().idleContinuous(), "an NPC written before 2.15 keeps idle-every");
        assertEquals("", bob.group());
    }

    @Test
    @DisplayName("config.yml generates the npcs section with its presets")
    void config() {
        DisplaysConfig config = Configs.define(plugin(), "config", DisplaysConfig.class).load().get();
        assertEquals(new NpcsConfig().presets().keySet(), config.npcs().presets().keySet());
        assertEquals(Duration.ofSeconds(5), config.npcs().sayDuration());
        assertEquals(NpcLook.EACH_VIEWER, config.npcs().defaultLook());
    }

    @Test
    @DisplayName("messages/npcs.yml generates, and every translation has every key")
    void messages() throws IOException {
        Configs.define(plugin(), "messages/npcs", NpcsMessages.class).load();
        String english = Files.readString(folder.resolve("messages/npcs.yml"));
        List<String> keys = english.lines()
                .filter(line -> line.matches("^ {0,2}[a-z-]+:.*") && !line.startsWith("config-version"))
                .map(line -> line.substring(0, line.indexOf(':')))
                .toList();
        for (String code : List.of("es", "fr", "pt", "ru", "tr", "pl", "it", "nb")) {
            var stream = NpcConfigFilesTest.class.getClassLoader().getResourceAsStream("lang/" + code + "/messages/npcs.yml");
            assertTrue(stream != null, "no lang/" + code + "/messages/npcs.yml");
            String translated = new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            for (String key : keys) {
                assertTrue(translated.lines().anyMatch(line -> line.startsWith(key + ":")
                                || line.startsWith(key.replaceFirst("^( *)([a-z-]+)$", "$1'$2'") + ":")),
                        "lang/" + code + "/messages/npcs.yml has no " + key.trim());
            }
        }
    }
}
