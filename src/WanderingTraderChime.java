import java.time.Duration;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class WanderingTraderChime extends JavaPlugin implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private final Set<UUID> announced = new HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("Enabled. Wandering trader spawn alerts active (chat + title + chime).");
    }

    @EventHandler
    public void onEntitySpawn(EntitySpawnEvent event) {
        Entity entity = event.getEntity();
        if (entity.getType() != EntityType.WANDERING_TRADER) {
            return;
        }
        if (!announced.add(entity.getUniqueId())) {
            return;
        }
        Location loc = entity.getLocation();
        String world = entity.getWorld().getName();
        for (Player player : Bukkit.getOnlinePlayers()) {
            String lang = languageOf(player);
            notifyChat(player, loc, world, lang);
            notifyTitle(player, loc, world, lang);
            playChime(player);
        }
        getLogger().info("Announced wandering trader at " + world + " "
                + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ());
    }

    /** 玩家客户端语言的主子标签（zh / en / ...），取不到时返回空串走回退。 */
    private static String languageOf(Player player) {
        Locale locale = player.locale();
        return locale == null ? "" : locale.getLanguage();
    }

    /** 按 玩家语言 -> locale-default -> 空 的优先级取模板；配置缺失时返回空串（跳过该通道）。 */
    private String template(String path, String lang) {
        String s = getConfig().getString(path + "." + lang);
        if (s == null) {
            s = getConfig().getString(path + "." + getConfig().getString("locale-default", "en"));
        }
        return s == null ? "" : s;
    }

    private static String apply(String raw, Location loc, String world) {
        return raw.replace("{x}", String.valueOf(loc.getBlockX()))
                .replace("{y}", String.valueOf(loc.getBlockY()))
                .replace("{z}", String.valueOf(loc.getBlockZ()))
                .replace("{world}", world);
    }

    private static long millis(double seconds) {
        return Math.round(seconds * 1000.0);
    }

    private void notifyChat(Player player, Location loc, String world, String lang) {
        String raw = apply(template("chat", lang), loc, world);
        if (!raw.isEmpty()) {
            player.sendMessage(MM.deserialize(raw));
        }
    }

    private void notifyTitle(Player player, Location loc, String world, String lang) {
        String rawMain = apply(template("title.main", lang), loc, world);
        String rawSub = apply(template("title.sub", lang), loc, world);
        if (rawMain.isEmpty() && rawSub.isEmpty()) {
            return;
        }
        Title.Times times = Title.Times.times(
                Duration.ofMillis(millis(getConfig().getDouble("title.fade-in-seconds", 0.5))),
                Duration.ofMillis(millis(getConfig().getDouble("title.duration-seconds", 3.0))),
                Duration.ofMillis(millis(getConfig().getDouble("title.fade-out-seconds", 1.0))));
        Component main = MM.deserialize(rawMain);
        Component sub = MM.deserialize(rawSub);
        player.showTitle(Title.title(main, sub, times));
    }

    private void playChime(Player player) {
        if (!getConfig().getBoolean("sound.enabled", true)) {
            return;
        }
        String sound = getConfig().getString("sound.name", "block.amethyst_block.chime");
        if (sound.isEmpty()) {
            return;
        }
        float vol = (float) getConfig().getDouble("sound.volume", 1.0);
        float pitch = (float) getConfig().getDouble("sound.pitch", 1.0);
        player.playSound(player.getLocation(), sound, SoundCategory.MASTER, vol, pitch);
    }
}
