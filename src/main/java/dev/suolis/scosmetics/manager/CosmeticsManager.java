package dev.suolis.scosmetics.manager;

import dev.suolis.scosmetics.SCosmetics;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.stream.Collectors;

import static dev.suolis.scosmetics.SCosmetics.config;
import static dev.suolis.scosmetics.SCosmetics.translateTxt;

public class CosmeticsManager {
    public static void openCosmetics(Player p, String type) {
        Inventory inv = Bukkit.createInventory(p, config.getInt("inventory-settings.size"),
                translateTxt(config.getString("inventory-settings.title")));

        for (String k : config.getConfigurationSection(type).getKeys(false)) {
            inv.setItem(config.getInt(type + "." + k + ".slot"), createItem(type + "." + k));
        }

        p.openInventory(inv);
        p.updateInventory();
    }

    private static ItemStack createItem(String path) {
        ItemStack i = new ItemStack(Material.valueOf(config.getString(path + ".material")
                .toUpperCase()), config.getInt(path + ".amount"));
        ItemMeta meta = i.getItemMeta();

        String name = config.getString(path + ".display-name");

        if (name != null && !name.isEmpty()) {
            meta.setDisplayName(translateTxt(name));
        }

        List<String> lore = config.getStringList(path + ".lore");

        if (lore != null && !lore.isEmpty()) {
            meta.setLore(lore.stream().map(SCosmetics::translateTxt).collect(Collectors.toList()));
        }

        i.setItemMeta(meta);
        i.setDurability((short) config.getInt(path + ".data"));

        return i;
    }

}
