package dev.suolis.scosmetics;

import dev.suolis.scosmetics.manager.CosmeticsListeners;
import org.bukkit.*;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.stream.Collectors;

import static dev.suolis.scosmetics.manager.CosmeticsListeners.cosmeticsMap;

public final class SCosmetics extends JavaPlugin {
    public static SCosmetics plugin;
    public static FileConfiguration config;
//    public static YamlConfiguration playersData;
    private BukkitTask task;

    @Override
    public void onEnable() {
        plugin = this;
        saveDefaultConfig();
        config = getConfig();

        getServer().getPluginManager().registerEvents(new CosmeticsListeners(), this);

        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            cosmeticsMap.keySet().forEach(p -> {
                List<String> str = cosmeticsMap.get(p);

                str.forEach(s -> {
                    String[] as = s.split(":");

                    try {
                        switch (as[0].toLowerCase()) {
                            case "cloaks":
                                Vector backVec = p.getLocation().getDirection().normalize().multiply(-0.3);
                                double width = 0.3;
                                double height = 1.2;

                                double yawRad = Math.toRadians(p.getLocation().getYaw() + 90);
                                Vector rightVec = new Vector(Math.cos(yawRad), 0, Math.sin(yawRad));

                                for (double h = 0; h <= height; h += 0.1) {
                                    for (double w = -width; w <= width; w += 0.1) {
                                        Location particleLoc = p.getLocation().clone().add(0, 1, 0)
                                                .add(backVec)
                                                .add(rightVec.clone().multiply(w))
                                                .add(0, -h, 0);

                                        p.getWorld().playEffect(particleLoc, Effect.valueOf(as[1]), 0);
                                    }
                                }
                                break;
                            case "particle-auras":
                                Location center = p.getLocation().clone().add(0, 1, 0);
                                double radius = 1.1;

                                for (double angle = 0; angle < Math.PI * 2; angle += Math.PI / 8) {
                                    double x = Math.cos(angle) * radius;
                                    double z = Math.sin(angle) * radius;

                                    Location particleLoc = center.clone().add(x, 0, z);
                                    p.getWorld().playEffect(particleLoc, Effect.valueOf(as[1]), 0);
                                }
                                break;
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            });
        }, 20L, config.getInt("ticks"));
    }

    @Override
    public void onDisable() {
        if (task != null) {
            task.cancel();
        }
    }

    public static void giveMainItem(Player player) {
        String path = "items-on-join";

        if (!config.getBoolean(path + ".enabled")) return;

        ItemStack i = new ItemStack(Material.valueOf(config.getString(path + ".material")
                .toUpperCase()), config.getInt(path + ".amount"));
        ItemMeta meta = i.getItemMeta();

        meta.setDisplayName(translateTxt(config.getString(path + ".display-name")));
        meta.setLore(config.getStringList(path + ".lore")
                .stream()
                .map(SCosmetics::translateTxt).collect(Collectors.toList()));

        if (config.getBoolean(path + ".enchanted")) {
            meta.addEnchant(Enchantment.DURABILITY, 1, false);
        }

        i.setItemMeta(meta);
        i.setDurability((short) config.getInt(path + ".data"));

        player.getInventory().setItem(config.getInt(path + ".slot"), i);
        player.updateInventory();
    }

    public static String translateTxt(String txt) {
        return ChatColor.translateAlternateColorCodes('&', txt);
    }

//    private void loadData() {
//        File file = new File(getDataFolder(), "players.yml");
//
//        try {
//            if (!file.exists()) {
//                file.getParentFile().mkdirs();
//                file.createNewFile();
//            }
//
//            playersData = new YamlConfiguration();
//            playersData.load(file);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

}
