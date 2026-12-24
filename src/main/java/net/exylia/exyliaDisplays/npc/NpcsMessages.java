package net.exylia.exyliaDisplays.npc;

import net.exylia.lib.config.Comment;
import net.exylia.lib.config.ConfigFile;

import java.util.List;

/**
 * Everything a player or an admin reads about NPCs, in {@code lang/<code>/messages/npcs.yml}.
 *
 * @param states  the words menus and messages show for a state
 * @param dialogs the titles, labels and hints of every window that asks something
 * @param adjust  fine adjustment with the mouse wheel: its messages, boss bars and axis names
 */
@Comment("Messages of the NPC module of ExyliaDisplays.")
@Comment("")
@Comment("Colours use palette tokens such as {primary}, {error} or {highlight},")
@Comment("so recolouring the server never means editing this file.")
@Comment("")
@Comment("A message may open with an effect tag, which is an instruction and never")
@Comment("reaches the screen: [sound:NAME|volume|pitch] plays a sound to the player.")
@Comment("")
@Comment("%prefix% is the prefix set in messages.yml.")
public record NpcsMessages(
        @Comment("Placeholders in the messages below: %name% is the NPC's name.")
        String created,
        String deleted,
        String notFound,
        String alreadyExists,
        @Comment("A name that is not lowercase letters, numbers, - and _ (32 at most).")
        String invalidName,
        @Comment("Placeholders: %name%, %new%.")
        String renamed,
        @Comment("Placeholders: %name%, %new%.")
        String cloned,
        String moved,
        String faced,
        String teleported,
        @Comment("The NPC's world is not loaded. Placeholder: %world%.")
        String worldMissing,
        @Comment("Placeholders: %name%, %status%.")
        String stateChanged,
        @Comment("Told after any change to how it looks or behaves. Placeholder: %name%.")
        String saved,
        @Comment("Not an account name, a placeholder, @mirror or @none. Placeholder: %skin%.")
        String invalidSkin,
        @Comment("Not a #RRGGBB colour. Placeholder: %value%.")
        String invalidColour,
        @Comment("A look mode that does not exist. Placeholder: %value%.")
        String invalidLook,
        @Comment("Placeholders: %slot%, %slots%.")
        String invalidSlot,
        @Comment("Placeholders: %name%, %slot%.")
        String equipped,
        String unequipped,
        String equipmentCleared,
        @Comment("Placeholders: %name%, %count%.")
        String labelSaved,
        String labelCleared,
        @Comment("Placeholders: %name%, %index%.")
        String actionAdded,
        String actionRemoved,
        String actionsCleared,
        @Comment("An action number that does not exist. Placeholders: %index%, %count%.")
        String actionNotFound,
        @Comment("/npc <name> action list. Placeholders: %name%, %count%.")
        String actionsHeader,
        @Comment("Placeholders: %index%, %action%.")
        String actionLine,
        String actionsEmpty,
        @Comment("Placeholders: %name%, %hologram%.")
        String linked,
        String unlinked,
        @Comment("Placeholder: %hologram%.")
        String hologramNotFound,
        @Comment("Linking needs the hologram module running.")
        String hologramsOff,
        @Comment("Told to a player who clicks an NPC without its interaction permission.")
        String interactionDenied,
        @Comment("Told to a player who clicks again too soon. Placeholder: %remaining% (seconds).")
        String interactionCooldown,
        @Comment("How a [SAY] bubble is drawn: a hologram line, so line tags work. Placeholder: %text%.")
        String sayBubble,
        @Comment("Placeholders: %count%, %issues%.")
        String reloaded,
        @Comment("Told to admins when npcs.yml was edited by hand and applied. Placeholder: %count%.")
        String fileApplied,
        @Comment("Told when npcs.yml has a mistake. Placeholder: %issues%.")
        String fileIssues,
        @Comment("Placeholders: %source%, %count%, %skipped%.")
        String importDone,
        @Comment("Nothing found to import. Placeholders: %source%, %folder%.")
        String importNothing,
        @Comment("/npc help and /npcadmin help. Lines with <click> run or suggest the command.")
        List<String> help,
        @Comment("/npcadmin list for the console, and /npcadmin near. Placeholders: %count%, %radius%.")
        String listHeader,
        @Comment("One line per NPC. Placeholders: %name%, %world%, %x%, %y%, %z%, %skin%, %status%, %distance%.")
        String listLine,
        String listEmpty,
        String nearHeader,
        String nearLine,
        String nearEmpty,
        @Comment("/npc <name> info. Placeholders: %name%, %status%, %world%, %x%, %y%, %z%, %skin%, %pose%, %scale%,")
        @Comment("%glow%, %look%, %look_range%, %view_distance%, %permission%, %label%, %link%, %actions%,")
        @Comment("%use_permission%, %cooldown%, %equipment%, %motion%, %group%, %anim_idle_continuous%.")
        List<String> info,
        @Comment("A setting changed with /npc <name> <setting>. Placeholders: %name%, %property%, %value%.")
        String propertySet,
        @Comment("A value a setting does not take. Placeholders: %property%, %value%, %expected%.")
        String invalidValue,
        @Comment("/npc <name> undo and the undo button. Placeholders: %name%, %left% (changes still undoable).")
        String undone,
        String nothingToUndo,
        States states,
        Dialogs dialogs,

        @Comment("Fine adjustment with the mouse wheel: /npc <name> adjust.")
        Adjust adjust,

        @Comment("Animations: /npc <name> animation|play, and their windows.")
        Animations animations,

        @Comment("Pause, stop and groups: /npc <name> pause|resume|stop|group, /npcadmin group|animations.")
        Playback playback,

        @Comment("The model picker, and the words for the model an NPC is drawn as.")
        ModelPicker models) {

    public NpcsMessages {
        if (help == null) help = List.of();
        if (info == null) info = List.of();
        if (states == null) states = new States();
        if (dialogs == null) dialogs = new Dialogs();
        if (adjust == null) adjust = new Adjust();
        if (animations == null) animations = new Animations();
        if (playback == null) playback = new Playback();
        if (models == null) models = new ModelPicker();
    }

    private static final String OK = "[sound:ENTITY_EXPERIENCE_ORB_PICKUP|1.0|1.0]%prefix% ";
    private static final String NO = "[sound:ENTITY_VILLAGER_NO|1.0|1.0]%prefix% ";

    public NpcsMessages() {
        this(OK + "{success}NPC {highlight}%name% {success}created.",
                "%prefix% {warning}NPC {highlight}%name% {warning}deleted.",
                NO + "{error}There is no NPC called {highlight}%name%{error}.",
                NO + "{error}An NPC called {highlight}%name% {error}already exists.",
                NO + "{error}Use lowercase letters, numbers, {highlight}- {error}and {highlight}_{error}, 32 at most.",
                OK + "{success}NPC {highlight}%name% {success}is now {highlight}%new%{success}.",
                OK + "{success}Copied {highlight}%name% {success}as {highlight}%new%{success}.",
                OK + "{success}Moved {highlight}%name% {success}here.",
                OK + "{highlight}%name% {success}now faces you.",
                "%prefix% {letters}Teleported to {highlight}%name%{letters}.",
                NO + "{error}The world {highlight}%world% {error}is not loaded.",
                OK + "{letters}NPC {highlight}%name% {letters_black}» %status%",
                OK + "{success}Saved {highlight}%name%{success}.",
                NO + "{highlight}%skin% {error}is not an account name. Use a name, a placeholder, {highlight}@mirror {error}or {highlight}@none{error}.",
                NO + "{highlight}%value% {error}is not a colour. Use {highlight}#RRGGBB{error}, or {highlight}none{error}.",
                NO + "{highlight}%value% {error}is not a look mode. Use {highlight}fixed{error}, {highlight}nearest {error}or {highlight}each-viewer{error}.",
                NO + "{highlight}%slot% {error}is not a slot. Use {highlight}%slots%{error}.",
                OK + "{success}{highlight}%name% {success}now wears that in {highlight}%slot%{success}.",
                "%prefix% {warning}Emptied {highlight}%slot% {warning}on {highlight}%name%{warning}.",
                "%prefix% {warning}{highlight}%name% {warning}wears nothing now.",
                OK + "{success}Saved {highlight}%count% {success}label lines on {highlight}%name%{success}.",
                "%prefix% {warning}{highlight}%name% {warning}has no label now.",
                OK + "{success}Action {highlight}%index% {success}added to {highlight}%name%{success}.",
                "%prefix% {warning}Action {highlight}%index% {warning}removed from {highlight}%name%{warning}.",
                "%prefix% {warning}{highlight}%name% {warning}does nothing on click now.",
                NO + "{error}There is no action {highlight}%index%{error}; it has {highlight}%count%{error}.",
                "%prefix% {letters}Actions of {highlight}%name% {letters_black}({info}%count%{letters_black})",
                "   {letters_black}%index%. {letters}%action%",
                "%prefix% {letters}It does nothing on click yet. {warning}<click:suggest_command:'/npc %name% action add '>[Add an action]</click>",
                OK + "{highlight}%hologram% {success}now floats above {highlight}%name%{success}.",
                "%prefix% {warning}{highlight}%name% {warning}carries no hologram now.",
                NO + "{error}There is no hologram called {highlight}%hologram%{error}.",
                NO + "{error}The hologram module is switched off in config.yml.",
                NO + "{error}You cannot use this.",
                NO + "{error}Wait {highlight}%remaining%s ⌚ {error}before using it again.",
                "<typewriter:30><background:#66000000>{letters}%text%",
                OK + "{success}Reloaded {highlight}%count% {success}NPCs. {letters_black}(%issues% issues)",
                "%prefix% {letters}npcs.yml changed: {highlight}%count% {letters}NPCs applied.",
                NO + "{error}npcs.yml has {highlight}%issues% {error}mistake(s); see the console.",
                OK + "{success}Imported {highlight}%count% {success}NPCs from {highlight}%source%{success}. {letters_black}(%skipped% skipped)",
                NO + "{error}Nothing to import from {highlight}%source%{error}. Looked in {letters_black}%folder%",
                List.of(
                        "",
                        "[center]{primary}&lEXYLIA NPCS",
                        "[center]{letters_black}Click a command to use it",
                        "",
                        " {secondary}Manage",
                        " <click:run_command:'/npcadmin'>{warning}/npcadmin</click> {letters_black}» {letters}every NPC, on a screen",
                        " <click:suggest_command:'/npcadmin create '>{warning}/npcadmin create <name> [skin]</click> {letters_black}» {letters}a new one here",
                        " <click:run_command:'/npcadmin near'>{warning}/npcadmin near [radius]</click> {letters_black}» {letters}the ones around you",
                        " <click:suggest_command:'/npcadmin import '>{warning}/npcadmin import <plugin> [replace]</click> {letters_black}» {letters}Citizens, FancyNpcs, ZNPCsPlus",
                        " <click:run_command:'/npcadmin reload'>{warning}/npcadmin reload</click> {letters_black}» {letters}read npcs.yml again",
                        " <click:run_command:'/npcadmin group list'>{warning}/npcadmin group list|play|stop|pause|resume</click> {letters_black}» {letters}NPCs moving as one",
                        " <click:run_command:'/npcadmin animations'>{warning}/npcadmin animations [file]</click> {letters_black}» {letters}the clips anim: plays",
                        "",
                        " {secondary}Edit one {letters_black}» {warning}/npc <name> {letters_black}opens its editor",
                        " {warning}info {letters_black}· {warning}tp {letters_black}· {warning}movehere {letters_black}· {warning}move <x> <y> <z> [world] {letters_black}· {warning}center",
                        " {warning}rotate <yaw> [pitch] {letters_black}· {warning}face {letters_black}» {letters}turn it, or turn it to you",
                        " {warning}adjust {letters_black}» {letters}move, turn and scale it with the mouse wheel {muted}(again saves, adjust cancel undoes)",
                        " {warning}rename <new> {letters_black}· {warning}clone <new> {letters_black}· {warning}enable {letters_black}· {warning}disable {letters_black}· {warning}delete",
                        " {warning}undo {letters_black}» {letters}take back the last change",
                        " {warning}skin <player|placeholder|@mirror|@none> [fallback] {letters_black}· {warning}texture <value> [signature]",
                        " {warning}model <name|none> {letters_black}» {letters}draw a Blockbench model instead of the player",
                        " {warning}pose {letters_black}· {warning}scale {letters_black}· {warning}glow <#RRGGBB|none> {letters_black}· {warning}look <mode> [range]",
                        " {warning}equip <slot|clear> [item] {letters_black}» {letters}that item, or the one in your hand {letters_black}· {warning}equipment",
                        " {warning}label set|add <text> {letters_black}· {warning}label remove <n> {letters_black}· {warning}label clear {letters_black}· {warning}label height",
                        " {warning}link <hologram> {letters_black}· {warning}unlink {letters_black}· {warning}viewdistance {letters_black}· {warning}permission [perm]",
                        " {warning}action add <line> {letters_black}· {warning}action remove <n> {letters_black}· {warning}action clear {letters_black}· {warning}action list",
                        " {warning}action permission|cooldown|denymessage|cooldownmessage|faceclicker",
                        " {warning}animation <left-click|right-click|idle|greet> [animation] {letters_black}» {letters}wave, nod, bow... {muted}(none clears)",
                        " {warning}animation idle-every|greet-cooldown <time> {letters_black}· {warning}animation greet-range <blocks>",
                        " {warning}animation perform-range <blocks> {letters_black}» {letters}who is shown a performance",
                        " {warning}animation idle-continuous <on|off> {letters_black}» {letters}loop the idle while anyone is near",
                        " {warning}group <key|none> {letters_black}» {letters}idle in step with its group {muted}(same as animation idle-group)",
                        " {warning}play <animation> {letters_black}» {letters}try one now {letters_black}· {warning}stop {letters_black}· {warning}pause {letters_black}· {warning}resume {letters_black}· {warning}sit <on|off>",
                        " {secondary}Performances {letters_black}» {letters}a whole-body animation instead of moves:",
                        " {info}anim:<clip> {muted}(Blockbench) {letters_black}· {info}emote:<id> {muted}(ExyliaEmotes) {letters_black}· {info}keys:<frames>",
                        ""),
                "%prefix% {letters}NPCs {letters_black}({info}%count%{letters_black})",
                " <click:run_command:'/npc %name%'><hover:show_text:'{letters}Click to edit'>{highlight}%name%</hover></click> {letters_black}» {letters}%world% {info}%x% %y% %z% {letters_black}· %skin% {letters_black}· %status%",
                "%prefix% {letters}There are no NPCs yet. {warning}<click:suggest_command:'/npcadmin create '>[Create one]</click>",
                "%prefix% {letters}NPCs within {info}%radius% {letters}blocks {letters_black}({info}%count%{letters_black})",
                " <click:run_command:'/npc %name%'><hover:show_text:'{letters}Click to edit'>{highlight}%name%</hover></click> {letters_black}» {info}%distance%m {letters_black}· %skin% {letters_black}· <click:run_command:'/npc %name% tp'>{warning}[TP]</click>",
                "%prefix% {letters}No NPCs within {info}%radius% {letters}blocks.",
                List.of(
                        "",
                        "[center]{primary}&l%name%",
                        "",
                        " {letters_black}▎ {letters}State {letters_black}» %status%",
                        " {letters_black}▎ {letters}Where {letters_black}» {letters}%world% {info}%x% %y% %z%",
                        " {letters_black}▎ {letters}Skin {letters_black}» %skin%",
                        " {letters_black}▎ {letters}Pose {letters_black}» {info}%pose% {letters_black}· {letters}Scale {info}%scale% {letters_black}· {letters}Glow %glow%",
                        " {letters_black}▎ {letters}Looks {letters_black}» {info}%look% {letters_black}· {info}%look_range% {letters}blocks",
                        " {letters_black}▎ {letters}Seen by {letters_black}» %permission% {letters_black}· {info}%view_distance% {letters}blocks",
                        " {letters_black}▎ {letters}Wears {letters_black}» %equipment%",
                        " {letters_black}▎ {letters}Label {letters_black}» %label% {letters_black}· {letters}Hologram %link%",
                        " {letters_black}▎ {letters}On click {letters_black}» %actions% {letters_black}· %use_permission% {letters_black}· {info}%cooldown%s ⌚",
                        " {letters_black}▎ {letters}Animations {letters_black}» %motion% {letters_black}· {letters}Group %group% {letters_black}· {letters}Looping idle %anim_idle_continuous%",
                        ""),
                OK + "{highlight}%name% {letters_black}» {letters}%property% {letters_black}» {info}%value%",
                NO + "{highlight}%value% {error}does not fit {highlight}%property%{error}. {letters_black}Use: {info}%expected%",
                OK + "{success}Undid the last change to {highlight}%name%{success}. {letters_black}(%left% more)",
                NO + "{error}Nothing to undo on {highlight}%name%{error}.",
                new States(),
                new Dialogs(),

                new Adjust(),
                new Animations(),
                new Playback(),
                new ModelPicker());
    }

    /**
     * The words shown for a state, in menus and messages alike.
     */
    public record States(
            String enabled,
            String disabled,
            String waiting,
            String yes,
            String no,
            String everyone,
            String nothing,
            @Comment("Placeholder: %count%.")
            String actionCount,
            @Comment("Placeholder: %count%.")
            String labelLines,
            @Comment("Placeholder: %count%.")
            String equipmentCount,
            @Comment("Placeholder: %player%.")
            String skinPlayer,
            String skinTexture,
            String skinMirror,
            String skinNone,
            String noGlow,
            String emptySlot,
            String wornSlot,
            @Comment("A linked hologram that holograms.yml no longer has. Placeholder: %hologram%.")
            String linkMissing) {

        public States() {
            this("{success}Shown", "{error}Hidden", "{warning}Waiting for its world",
                    "{success}Yes", "{error}No", "{letters}Everyone", "{muted}Nothing",
                    "{info}%count% {letters}action(s)", "{info}%count% {letters}line(s)",
                    "{info}%count% {letters}item(s)",
                    "{letters}Player {highlight}%player%", "{letters}Custom texture",
                    "{letters}Mirror {letters_black}(each viewer)", "{muted}Default",
                    "{muted}None", "{muted}Empty", "{success}Worn",
                    "{error}%hologram% {letters_black}(missing)");
        }
    }

    /**
     * The titles, labels and hints of every window that asks something.
     */
    public record Dialogs(
            String createTitle,
            String nameLabel,
            String nameHint,
            String presetLabel,
            String skinLabel,
            String skinHint,
            String appearanceTitle,
            String skinTypeLabel,
            String skinPlayerLabel,
            String textureLabel,
            String textureHint,
            String signatureLabel,
            String poseLabel,
            String scaleLabel,
            String glowLabel,
            String glowHint,
            String labelTitle,
            String labelLinesLabel,
            String labelLinesHint,
            String heightLabel,
            String linkTitle,
            String linkLabel,
            String linkNone,
            String interactionsTitle,
            String actionsLabel,
            String actionsHint,
            String usePermissionLabel,
            String usePermissionHint,
            String cooldownLabel,
            String cooldownHint,
            String denyLabel,
            String cooldownMessageLabel,
            String messageHint,
            String faceClickerLabel,
            String visibilityTitle,
            String lookLabel,
            String lookRangeLabel,
            String viewDistanceLabel,
            String permissionLabel,
            String permissionHint,
            String locationTitle,
            String worldLabel,
            String yawLabel,
            String pitchLabel,
            String renameTitle,
            String cloneTitle,
            @Comment("Placeholder: %name%.")
            String confirmDelete,
            @Comment("The second appearance window: pose, size and outline.")
            String bodyTitle,
            @Comment("The second interactions window: who may use it, how often, and what they are told.")
            String rulesTitle,
            @Comment("The account worn while a placeholder skin names nobody.")
            String skinFallbackLabel) {

        public Dialogs() {
            this("{primary}&lNEW NPC",
                    "Name",
                    "Lowercase letters, numbers, - and _. Used in /npc <name> commands.",
                    "Start from",
                    "Skin",
                    "An account name, a placeholder that names one, @mirror for each viewer's own, or empty for the default.",
                    "{primary}&lAPPEARANCE {letters_black}» {highlight}SKIN",
                    "Skin from",
                    "Account name or placeholder (for PLAYER)",
                    "Texture (for TEXTURE)",
                    "The value and signature mineskin.org gives for an uploaded skin.",
                    "Signature",
                    "Pose",
                    "Scale (1 = a player)",
                    "Glow",
                    "A colour such as #8a51c4, drawn in the nearest team colour. Empty for none.",
                    "{primary}&lLABEL",
                    "Lines",
                    "One per row, top first. Colours, %placeholders% and hologram tags like <size:1.4> work. Empty for no label.",
                    "Gap above its head (blocks)",
                    "{primary}&lLINKED HOLOGRAM",
                    "Hologram",
                    "None",
                    "{primary}&lINTERACTIONS",
                    "Actions",
                    "One per row, run in order. 'right:' or 'left:' first limits a row to that click. A bare line is a command as the player, 'console: ...' from the console; [SERVER] lobby, [MESSAGE] text, [SOUND] name, [DELAY] 1s, [SAY] text;5s, [ANIMATE] swing, [LOOK].",
                    "Permission to use it",
                    "Empty for everyone.",
                    "Cooldown",
                    "Between two uses by the same player, such as 500ms or 2s. 0 for none.",
                    "Message without permission",
                    "Message while waiting",
                    "Empty for the one in messages/npcs.yml.",
                    "Turn to whoever clicks",
                    "{primary}&lVISIBILITY",
                    "Head turns to",
                    "Turn range (blocks)",
                    "View distance (blocks)",
                    "Permission to see it",
                    "Empty for everyone.",
                    "{primary}&lLOCATION",
                    "World",
                    "Yaw (0 south, 90 west, 180 north)",
                    "Pitch",
                    "{primary}Write the new name:",
                    "{primary}Name the copy:",
                    "{error}Delete the NPC {highlight}%name%{error}? This cannot be undone.",
                    "{primary}&lAPPEARANCE {letters_black}» {highlight}BODY",
                    "{primary}&lINTERACTIONS {letters_black}» {highlight}RULES",
                    "Fallback account (while the placeholder names nobody)");
        }
    }

    /**
     * Fine adjustment with the mouse wheel.
     *
     * <p>The boss bars take %subject% (the NPC), %axis%, %value%, %step%, %index% and %count%.
     */
    public record Adjust(
            @Comment("Told when it starts. Placeholder: %name%.")
            String started,
            @Comment("Placeholder: %name%.")
            String saved,
            String cancelled,
            @Comment("The NPC was deleted or renamed while being adjusted. Placeholder: %name%.")
            String gone,
            @Comment("Somebody else is adjusting it. Placeholders: %name%, %player%.")
            String busy,
            @Comment("Placeholder: %name%.")
            String notAdjusting,
            @Comment("The top boss bar.")
            String hud,
            @Comment("The second boss bar, with the keys. Empty to hide it.")
            String hints,
            String x,
            String y,
            String z,
            @Comment("Moves it along where you look.")
            String forward,
            String yaw,
            String pitch,
            String scale,
            @Comment("The gap between its head and the label.")
            String labelHeight) {

        public Adjust() {
            this("[sound:BLOCK_NOTE_BLOCK_PLING|0.6|1.6]%prefix% {letters}Adjusting {highlight}%name%{letters}: scroll to move it, {highlight}F {letters}for the next axis. "
                            + "<click:run_command:'/npc %name% adjust save'>{success}&l[✔ SAVE]</click> "
                            + "<click:run_command:'/npc %name% adjust cancel'>{error}&l[✘ UNDO]</click>",
                    OK + "{success}Adjustment of {highlight}%name% {success}saved.",
                    "%prefix% {warning}Adjustment of {highlight}%name% {warning}undone.",
                    NO + "{highlight}%name% {error}was deleted or renamed; adjustment stopped.",
                    NO + "{highlight}%player% {error}is already adjusting {highlight}%name%{error}.",
                    NO + "{error}You are not adjusting {highlight}%name%{error}.",
                    "{primary}&l%subject% {letters_black}» {secondary}%axis% {info}%value% {letters_black}▎ {letters}Step {info}%step%",
                    "{letters}Scroll {letters_black}» {info}adjust {letters_black}▎ {letters}Sneak+scroll {letters_black}» {info}step "
                            + "{letters_black}▎ {letters}F {letters_black}» {info}axis {letters_black}▎ {letters}Sneak+click {letters_black}» {info}snap "
                            + "{letters_black}▎ {letters}Click {letters_black}» {success}save",
                    "X", "Y", "Z", "Forward", "Turn", "Tilt", "Scale", "Label height");
        }
    }

    /**
     * Animations: what the commands say, the animations windows, and the hub's words.
     */
    public record Animations(
            @Comment("Words an animation does not know. Placeholders: %words%, %presets%.")
            String unknownWords,
            @Comment("/npc <name> play. Placeholders: %name%, %animation%.")
            String played,
            @Comment("/npc <name> play while it is not in the world. Placeholder: %name%.")
            String notShown,
            @Comment("What a trigger plays, in menus. Placeholder: %animation%. A trigger with none shows states.nothing.")
            String playing,
            @Comment("The first window: what a click plays.")
            String clickTitle,
            String leftClickLabel,
            String rightClickLabel,
            @Comment("Under every animation box. Placeholder: %presets%.")
            String animationHint,
            @Comment("The second window: on its own, and to greet a player.")
            String autoTitle,
            String idleLabel,
            String idleEveryLabel,
            String greetLabel,
            String greetRangeLabel,
            String greetCooldownLabel,
            @Comment("Under the lengths of time.")
            String timeHint,
            @Comment("The switch in the body window.")
            String sittingLabel,
            @Comment("emote:<id> while ExyliaEmotes is not installed. Placeholder: %id%.")
            String emotesMissing,
            @Comment("emote:<id> that ExyliaEmotes does not have. Placeholders: %id%, %emotes%.")
            String unknownEmote,
            @Comment("keys:<frames> that do not read. Placeholder: %problems%.")
            String invalidFrames,
            @Comment("A value with a colon that is no performance. Placeholder: %value%.")
            String invalidPerformance,
            @Comment("/npc <name> play of a performance on a sitting NPC, which never performs. Placeholder: %name%.")
            String performSitting,
            @Comment("/npc <name> play while another performance plays. Placeholder: %name%.")
            String performBusy,
            @Comment("/npc <name> play of a performance nobody got: nobody within perform-range, or it draws no body. Placeholders: %name%, %range%.")
            String performSkipped,
            @Comment("What a trigger shows in menus when it plays frames written in place.")
            String customPerformance,
            @Comment("In the second window: how close a player has to be to be shown a performance.")
            String performRangeLabel,
            @Comment("The performance picker: what a row is. Shown as %perf_kind%.")
            String kindEmote,
            String kindAnimation,
            @Comment("The window a picked performance asks in. Placeholder: %performance%.")
            String pickTitle,
            String pickTriggerLabel,
            String pickHint) {

        public Animations() {
            this(NO + "{error}Unknown animation words: {highlight}%words%{error}. Use a preset ({highlight}%presets%{error}) or swing, offhand, hurt, crouch, stand and waits like 250ms.",
                    OK + "{letters}Playing {info}%animation% {letters}on {highlight}%name%{letters}.",
                    NO + "{highlight}%name% {error}is not in the world right now.",
                    "{info}%animation%",
                    "{primary}&lANIMATIONS {letters_black}» {highlight}CLICKS",
                    "On left-click",
                    "On right-click",
                    "A preset (%presets%), moves joined by commas (swing, offhand, hurt, crouch, stand, 250ms), or one performance: anim:<file>, emote:<id>, keys:<frames>. Empty for none.",
                    "{primary}&lANIMATIONS {letters_black}» {highlight}IDLE & GREET",
                    "On its own",
                    "Every (such as 20s, 0 = never)",
                    "To greet a player",
                    "Greet within (blocks)",
                    "Greet the same player again after",
                    "Lengths of time read 500ms, 20s, 1m.",
                    "Sitting",
                    NO + "{error}ExyliaEmotes is not installed, so {highlight}emote:%id% {error}has nothing to play.",
                    NO + "{error}There is no emote {highlight}%id%{error}. Solo emotes: {info}%emotes%",
                    NO + "{error}Those frames do not read: {highlight}%problems%",
                    NO + "{highlight}%value% {error}is no performance. Use {highlight}anim:<file>{error}, {highlight}emote:<id> {error}or {highlight}keys:<frames>{error}.",
                    NO + "{highlight}%name% {error}is sitting, and a sitting NPC never performs.",
                    NO + "{highlight}%name% {error}is already performing; try again when it ends.",
                    NO + "{highlight}%name% {error}performed for nobody: no one within {info}%range% {error}blocks, or it draws no body.",
                    "{info}custom performance",
                    "Show performances within (blocks)",
                    "{secondary}Emote",
                    "{secondary}Animation file",
                    "{primary}&lPERFORMANCE {letters_black}» {highlight}%performance%",
                    "Play it",
                    "A sitting NPC never performs. It replaces what that trigger played.");
        }
    }

    /**
     * The model picker of an NPC, and what its hub says about the model it wears.
     */
    public record ModelPicker(
            @Comment("What the picker is narrowed to, and what kind each row is.")
            String all,
            String own,
            String boss,
            String monster,
            String character,
            String animal,
            String prop,
            @Comment("Shown as the author of a model in plugins/ExyliaDisplays/models.")
            String yours,
            @Comment("The click lines of a row: a model of the server, and one that comes with ExyliaLib.")
            String useOwn,
            String useLibrary,
            @Comment("The model on the hub: none, one that exists, and one whose file is gone. Placeholder: %model%.")
            String playerBody,
            String worn,
            String missing,
            @Comment("A library model copied into plugins/ExyliaDisplays/models. Placeholder: %model%.")
            String exported,
            String exportedAlready) {

        public ModelPicker() {
            this("All models", "Your own", "Boss", "Monster", "Character", "Animal", "Prop",
                    "You",
                    "{info}{icon:click} Click to use it<nl>{letters_black}The NPC is drawn as it right away.",
                    "{info}{icon:click} Left-click {letters_black}· {letters}use it now<nl>"
                            + "{info}{icon:right_click} Right-click {letters_black}· {letters}copy its file to edit",
                    "{muted}Player body", "{info}%model%", "{error}%model% {letters_black}(missing)",
                    OK + "{success}Copied {highlight}%model%{success}. {letters}Open {highlight}plugins/ExyliaDisplays/models/%model%.bbmodel {letters}in Blockbench: your file is the one drawn now.",
                    NO + "{highlight}%model% {error}is already in {highlight}plugins/ExyliaDisplays/models{error}.");
        }

        /** The word for a library model's kind. */
        String kind(net.exylia.lib.model.ModelLibrary.Kind kind) {
            return switch (kind) {
                case BOSS -> boss;
                case MONSTER -> monster;
                case CHARACTER -> character;
                case ANIMAL -> animal;
                case PROP -> prop;
            };
        }
    }

    /**
     * Pausing and stopping an NPC, groups of NPCs, and the animation files.
     */
    public record Playback(
            @Comment("/npc <name> pause and resume. Placeholder: %name%.")
            String paused,
            String resumed,
            @Comment("/npc <name> stop. Placeholder: %name%.")
            String stopped,
            String nothingPlaying,
            @Comment("Whether it acts on its own, in menus and /npc <name> info.")
            String stateAuto,
            String statePaused,
            @Comment("In the idle window.")
            String continuousLabel,
            String groupLabel,
            String continuousHint,
            @Comment("/npcadmin group list. Placeholders: %count%; per line %group%, %count%, %members%.")
            String groupsHeader,
            String groupLine,
            String groupsEmpty,
            @Comment("A group no NPC is in. Placeholder: %group%.")
            String groupNotFound,
            @Comment("/npcadmin group play. Placeholders: %group%, %animation%, %started%, %count%, %skipped%.")
            String groupPlayed,
            @Comment("/npcadmin group stop. Placeholders: %group%, %stopped%, %count%.")
            String groupStopped,
            @Comment("/npcadmin group pause and resume. Placeholders: %group%, %count%.")
            String groupPaused,
            String groupResumed,
            @Comment("/npcadmin animations. Placeholders: %count%; per file %file%, %count%.")
            String filesHeader,
            String fileLine,
            @Comment("After the list of files.")
            String filesFooter,
            String filesEmpty,
            @Comment("/npcadmin animations <file>. Placeholders: %file%, %count%.")
            String fileHeader,
            @Comment("Placeholder: %file%.")
            String fileNotFound,
            @Comment("A file that offers no clip.")
            String fileEmpty,
            @Comment("One clip. Placeholders: %clip%, %loop%, %length%.")
            String clipLine,
            String clipLoops,
            String clipOnce) {

        public Playback() {
            this("%prefix% {warning}{highlight}%name% {warning}is paused: no idle, greeting or click animation until you resume it.",
                    OK + "{highlight}%name% {success}moves on its own again.",
                    OK + "{letters}Stopped what {highlight}%name% {letters}was playing.",
                    NO + "{highlight}%name% {error}is not playing anything.",
                    "{success}Auto",
                    "{warning}Paused",
                    "Loop the idle while anyone is near",
                    "Group (NPCs in one idle in step)",
                    "A looping idle replays without pause; a click or a greeting plays over it and it comes back. Group: a-z, 0-9, - and _; empty for none.",
                    "%prefix% {letters}Groups {letters_black}({info}%count%{letters_black})",
                    " {highlight}%group% {letters_black}» <hover:show_text:'{letters}%members%'>{info}%count% {letters}NPCs</hover> "
                            + "<click:suggest_command:'/npcadmin group play %group% '>{success}[▶ PLAY]</click> "
                            + "<click:run_command:'/npcadmin group stop %group%'>{error}[■ STOP]</click>",
                    "%prefix% {letters}No NPC is in a group yet. {warning}<click:suggest_command:'/npc '>[/npc <name> group <key>]</click>",
                    NO + "{error}No NPC is in the group {highlight}%group%{error}.",
                    OK + "{highlight}%group% {letters_black}» {info}%animation% {letters}started on {success}%started%{letters_black}/{info}%count% {letters}NPCs. "
                            + "{letters_black}(%skipped% skipped: busy, hidden or nobody near)",
                    OK + "{highlight}%group% {letters_black}» {letters}stopped {info}%stopped%{letters_black}/{info}%count% {letters}NPCs.",
                    "%prefix% {highlight}%group% {letters_black}» {warning}%count% NPCs paused.",
                    OK + "{highlight}%group% {letters_black}» {success}%count% NPCs move on their own again.",
                    "%prefix% {letters}Animation files {letters_black}({info}%count%{letters_black}) {muted}plugins/ExyliaDisplays/animations",
                    " <click:run_command:'/npcadmin animations %file%'><hover:show_text:'{letters}Click for its clips'>{highlight}%file%</hover></click> {letters_black}» {info}%count% {letters}clip(s)",
                    " {letters_black}Open a {info}.bbmodel {letters_black}in Blockbench, add clips under Animate and save: no export needed.",
                    "%prefix% {letters}No animation files yet. Drop {highlight}.bbmodel {letters}or {highlight}.json {letters}files in {highlight}plugins/ExyliaDisplays/animations{letters}.",
                    "%prefix% {highlight}%file% {letters_black}({info}%count% {letters}clip(s){letters_black})",
                    NO + "{error}There is no animation file {highlight}%file%{error}.",
                    "   {letters_black}▎ {muted}No clips read; the console says why.",
                    "   {letters_black}▎ <click:copy_to_clipboard:'anim:%clip%'><hover:show_text:'{letters}Click to copy {info}anim:%clip%'>{info}%clip%</hover></click> {letters_black}» %loop% {letters_black}· {info}%length% ⌚",
                    "{success}Loops",
                    "{muted}Once");
        }
    }

    private static ConfigFile<NpcsMessages> file;

    /** Keeps the loaded file so {@link #get()} reads the current snapshot. */
    public static void install(ConfigFile<NpcsMessages> loaded) {
        file = loaded;
    }

    /** The current snapshot, or the defaults while the file has not loaded: never {@code null}. */
    public static NpcsMessages get() {
        return file == null ? new NpcsMessages() : file.get();
    }
}
