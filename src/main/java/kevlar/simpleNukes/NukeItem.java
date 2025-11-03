package kevlar.simpleNukes;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;

public class NukeItem {
    private final String name;
    private final Material material;
    private final Integer customModelData;
    private final String displayName;
    private final List<String> lore;
    private final int killRadius;
    private final int effectRadius;
    private final List<PotionEffect> potionEffects;

    public NukeItem(String name, Material material, Integer customModelData, String displayName, 
                   List<String> lore, int killRadius, int effectRadius, List<PotionEffect> potionEffects) {
        this.name = name;
        this.material = material;
        this.customModelData = customModelData;
        this.displayName = displayName;
        this.lore = lore;
        this.killRadius = killRadius;
        this.effectRadius = effectRadius;
        this.potionEffects = potionEffects;
    }

    public static NukeItem fromConfig(ConfigurationSection section, String key) {
        Material material = Material.valueOf(section.getString("material", "TNT").toUpperCase());
        Integer customModelData = section.contains("custom-model-data") ? section.getInt("custom-model-data") : null;
        String displayName = section.getString("display-name", "&cNuke");
        List<String> lore = section.getStringList("lore");
        int killRadius = section.getInt("kill-radius", 50);
        int effectRadius = section.getInt("effect-radius", 30);
        
        List<PotionEffect> effects = new ArrayList<>();
        if (section.contains("potion-effects")) {
            ConfigurationSection effectsSection = section.getConfigurationSection("potion-effects");
            if (effectsSection != null) {
                for (String effectKey : effectsSection.getKeys(false)) {
                    try {
                        PotionEffectType type = null;
                        // Try to get by key first (modern approach)
                        try {
                            type = PotionEffectType.getByKey(org.bukkit.NamespacedKey.minecraft(effectKey.toLowerCase()));
                        } catch (Exception e) {
                            // Fallback to deprecated method for compatibility
                            type = PotionEffectType.getByName(effectKey.toUpperCase());
                        }
                        if (type != null) {
                            ConfigurationSection effectConfig = effectsSection.getConfigurationSection(effectKey);
                            if (effectConfig != null) {
                                int amplifier = effectConfig.getInt("amplifier", 0);
                                int duration = effectConfig.getInt("duration", 200); // in ticks
                                boolean ambient = effectConfig.getBoolean("ambient", true);
                                boolean particles = effectConfig.getBoolean("particles", false);
                                boolean icon = effectConfig.getBoolean("icon", false);
                                
                                effects.add(new PotionEffect(type, duration, amplifier, ambient, particles, icon));
                            }
                        }
                    } catch (IllegalArgumentException e) {
                        // Invalid potion effect type, skip
                    }
                }
            }
        }
        
        return new NukeItem(key, material, customModelData, displayName, lore, killRadius, effectRadius, effects);
    }

    public String getName() {
        return name;
    }

    public Material getMaterial() {
        return material;
    }

    public Integer getCustomModelData() {
        return customModelData;
    }

    public String getDisplayName() {
        return displayName;
    }

    public List<String> getLore() {
        return lore;
    }

    public int getKillRadius() {
        return killRadius;
    }

    public int getEffectRadius() {
        return effectRadius;
    }

    public List<PotionEffect> getPotionEffects() {
        return potionEffects;
    }
}

