package dev.suolis.scosmetics.manager;

import org.bukkit.Bukkit;
import org.bukkit.Effect;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static dev.suolis.scosmetics.SCosmetics.*;

public class CosmeticsListeners implements Listener {
    public static final Map<Player, List<String>> cosmeticsMap = new ConcurrentHashMap<>();

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Bukkit.getScheduler().runTaskLater(plugin, () -> giveMainItem(e.getPlayer()), 10L);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player) || !e.getInventory().getName()
                        .equalsIgnoreCase(translateTxt(config.getString("inventory-settings.title")))) return;

        ItemStack i = e.getCurrentItem();

        if (i == null || i.getItemMeta() == null || i.getItemMeta().getDisplayName() == null) return;

        e.setCancelled(true);

        Player p = (Player) e.getWhoClicked();

        for (String k : config.getConfigurationSection("main").getKeys(false)) {
            if (i.getItemMeta().getDisplayName().equalsIgnoreCase(translateTxt(config
                    .getString("main." + k + ".display-name")))) {
                CosmeticsManager.openCosmetics(p, "cosmetics." + k);
                return;
            }
        }

        for (String k : config.getConfigurationSection("cosmetics").getKeys(false)) {
            for (String k2 : config.getConfigurationSection("cosmetics." + k).getKeys(false)) {
                if (i.getItemMeta().getDisplayName()
                        .equalsIgnoreCase(translateTxt(config.getString("cosmetics." +
                                k + "." + k2 + ".display-name")))) {
                    if (!cosmeticsMap.containsKey(p)) {
                        cosmeticsMap.put(p, new ArrayList<>());
                    }

                    cosmeticsMap.get(p).removeIf(s -> s.toLowerCase().contains(k2));
                    cosmeticsMap.get(p).add(k + ":" + config.getString("cosmetics." +
                            k + "." + k2 + ".effect").toUpperCase());
                    p.closeInventory();
                    return;
                }
            }
        }
    }

    @EventHandler
    public void commandFunction(PlayerCommandPreprocessEvent e) {
        String msg = e.getMessage();

        if (!msg.toLowerCase().startsWith("/cosmetics")) return;

        e.setCancelled(true);

        CosmeticsManager.openCosmetics(e.getPlayer(), "main");
    }

    @SuppressWarnings("deprecation")
    @EventHandler
    public void onBowShoot(EntityShootBowEvent e) {
        if (!(e.getEntity() instanceof Player)) return;

        Player p = (Player) e.getEntity();
        
        if (!cosmeticsMap.containsKey(p)) return;
        
        for (String s : cosmeticsMap.get(p)) {
            if (s.startsWith("projectile-trails")) {
                Arrow arrow = (Arrow) e.getProjectile();

                Bukkit.getScheduler().runTaskTimer(plugin, new BukkitRunnable() {
                    @Override
                    public void run() {
                        if (arrow.isDead() || arrow.isOnGround()) {
                            cancel();
                            return;
                        }

                        arrow.getWorld().playEffect(arrow.getLocation(), Effect.valueOf(s.split(":")[1]), 0);
                    }
                }, 10, 1L);
                break;
            }
        }
    }

}
