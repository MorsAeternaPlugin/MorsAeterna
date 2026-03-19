package ma.sryell.mobs;

import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.util.List;
import java.util.Objects;

import static ma.sryell.events.entity.SpiderModifier.RANDOM;

public class MobRegistry {

    public static MobTemplateManager SPIDER_JOCKEY;
    public static MobTemplateManager PHANTOM_MODIFIER;
    public static MobTemplateManager SLIME_MODIFIER;
    public static MobTemplateManager MAGMACUBE_MODIFIER;
    public static MobTemplateManager GHAST_MODIFIER;


    public static void init() {

        SPIDER_JOCKEY = new MobTemplateManager();
        PHANTOM_MODIFIER = new MobTemplateManager();
        SLIME_MODIFIER = new MobTemplateManager();
        MAGMACUBE_MODIFIER = new MobTemplateManager();
        GHAST_MODIFIER = new MobTemplateManager();

        loadSpiderJockeys();
        loadPhantomModifier();
        loadSlimeModifier();
        loadGhastModifier();
        loadMagmaCubeModifier();
    }

    private static void loadSpiderJockeys() {

        MobTemplate<Skeleton> diamondSkeleton = new MobTemplate<>(Skeleton.class,0.2, skeleton ->{
            skeleton.getEquipment().setHelmet(new ItemStack(Material.DIAMOND_HELMET));
            skeleton.getEquipment().setChestplate(new ItemStack(Material.DIAMOND_CHESTPLATE));
            skeleton.getEquipment().setLeggings(new ItemStack(Material.DIAMOND_LEGGINGS));
            skeleton.getEquipment().setBoots(new ItemStack(Material.DIAMOND_BOOTS));

            Objects.requireNonNull(skeleton.getAttribute(Attribute.MAX_HEALTH)).setBaseValue(20);
            skeleton.setHealth(20);
            skeleton.getEquipment().setItemInMainHandDropChance(1.0F);
        });
        MobTemplate<WitherSkeleton> chainmailSkeleton = new MobTemplate<>(WitherSkeleton.class,0.2, witherSkeleton ->{
            witherSkeleton.getEquipment().setHelmet(new ItemStack(Material.CHAINMAIL_HELMET));
            witherSkeleton.getEquipment().setChestplate(new ItemStack(Material.CHAINMAIL_CHESTPLATE));
            witherSkeleton.getEquipment().setLeggings(new ItemStack(Material.CHAINMAIL_LEGGINGS));
            witherSkeleton.getEquipment().setBoots(new ItemStack(Material.CHAINMAIL_BOOTS));
            ItemStack bow = new ItemStack(Material.BOW);
            bow.addUnsafeEnchantment(Enchantment.PUNCH, 20);
            witherSkeleton.getEquipment().setItemInMainHand(bow);

            Objects.requireNonNull(witherSkeleton.getAttribute(Attribute.MAX_HEALTH)).setBaseValue(40);
            witherSkeleton.setHealth(40);
            witherSkeleton.getEquipment().setItemInMainHandDropChance(1.0F);
        });

        MobTemplate<Skeleton> ironSkeleton = new MobTemplate<>(Skeleton.class,0.2, skeleton ->{
            skeleton.getEquipment().setHelmet(new ItemStack(Material.IRON_HELMET));
            skeleton.getEquipment().setChestplate(new ItemStack(Material.IRON_CHESTPLATE));
            skeleton.getEquipment().setLeggings(new ItemStack(Material.IRON_LEGGINGS));
            skeleton.getEquipment().setBoots(new ItemStack(Material.IRON_BOOTS));
            ItemStack axe = new ItemStack(Material.IRON_AXE);
            axe.addUnsafeEnchantment(Enchantment.FIRE_ASPECT, 2);
            skeleton.getEquipment().setItemInMainHand(axe);

            Objects.requireNonNull(skeleton.getAttribute(Attribute.MAX_HEALTH)).setBaseValue(20);
            skeleton.setHealth(20);
            skeleton.getEquipment().setItemInMainHandDropChance(1.0F);
        });

        MobTemplate<Skeleton> goldenSkeleton = new MobTemplate<>(Skeleton.class,0.2, skeleton ->{
            skeleton.getEquipment().setHelmet(new ItemStack(Material.GOLDEN_HELMET));
            skeleton.getEquipment().setChestplate(new ItemStack(Material.GOLDEN_CHESTPLATE));
            skeleton.getEquipment().setLeggings(new ItemStack(Material.GOLDEN_LEGGINGS));
            skeleton.getEquipment().setBoots(new ItemStack(Material.GOLDEN_BOOTS));
            ItemStack crossbow = new ItemStack(Material.CROSSBOW);
            crossbow.addUnsafeEnchantment(Enchantment.SHARPNESS, 20);
            skeleton.getEquipment().setItemInMainHand(crossbow);

            Objects.requireNonNull(skeleton.getAttribute(Attribute.MAX_HEALTH)).setBaseValue(40);
            skeleton.setHealth(40);
            skeleton.getEquipment().setItemInMainHandDropChance(1.0F);
        });

        MobTemplate<WitherSkeleton> redSkeleton = new MobTemplate<>(WitherSkeleton.class,0.2, witherSkeleton ->{

            for (Material material : List.of(
                    Material.LEATHER_HELMET,
                    Material.LEATHER_CHESTPLATE,
                    Material.LEATHER_LEGGINGS,
                    Material.LEATHER_BOOTS
            )) {
                ItemStack item = new ItemStack(material);

                LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
                if (meta != null) {
                    meta.setColor(Color.RED);
                    item.setItemMeta(meta);
                }

                switch (material) {
                    case LEATHER_HELMET -> witherSkeleton.getEquipment().setHelmet(item);
                    case LEATHER_CHESTPLATE -> witherSkeleton.getEquipment().setChestplate(item);
                    case LEATHER_LEGGINGS -> witherSkeleton.getEquipment().setLeggings(item);
                    case LEATHER_BOOTS -> witherSkeleton.getEquipment().setBoots(item);
                }
            }
            ItemStack bow = new ItemStack(Material.BOW);
            bow.addUnsafeEnchantment(Enchantment.POWER, 10);
            witherSkeleton.getEquipment().setItemInMainHand(bow);
            witherSkeleton.getEquipment().setItemInMainHandDropChance(1.0F);
        });
        SPIDER_JOCKEY.register(diamondSkeleton);
        SPIDER_JOCKEY.register(chainmailSkeleton);
        SPIDER_JOCKEY.register(ironSkeleton);
        SPIDER_JOCKEY.register(goldenSkeleton);
        SPIDER_JOCKEY.register(redSkeleton);
    }

    private static void loadPhantomModifier() {
        MobTemplate<Phantom> gigaPhantom = new MobTemplate<>(Phantom.class, 1.0, phantom -> {
            AttributeInstance attr = phantom.getAttribute(Attribute.MAX_HEALTH);
            assert attr != null;
            attr.setBaseValue(attr.getBaseValue() * 2);
            phantom.setHealth(attr.getBaseValue());
            phantom.setSize(9);
        });
        PHANTOM_MODIFIER.register(gigaPhantom);
    }
    private static void loadSlimeModifier(){
        MobTemplate<Slime> gigaSlime = new MobTemplate<>(Slime.class, 1.0, slime -> {
            AttributeInstance attr = slime.getAttribute(Attribute.MAX_HEALTH);
            assert attr != null;
            attr.setBaseValue(attr.getBaseValue() * 2);
            slime.setHealth(attr.getBaseValue());
            slime.setSize(15);
        });
        SLIME_MODIFIER.register(gigaSlime);
    }
    private static void loadMagmaCubeModifier(){
        MobTemplate<MagmaCube> gigaMagmaCube = new MobTemplate<>(MagmaCube.class, 1.0, magmaCube -> {
            AttributeInstance attr = magmaCube.getAttribute(Attribute.MAX_HEALTH);
            assert attr != null;
            attr.setBaseValue(attr.getBaseValue() * 2);
            magmaCube.setHealth(attr.getBaseValue());
            magmaCube.setSize(16);
        });
        MAGMACUBE_MODIFIER.register(gigaMagmaCube);
    }
    private static void loadGhastModifier(){
        MobTemplate<Ghast> demonicGhast = new MobTemplate<>(Ghast.class, 1.0, ghast -> {
            int randomHealth = (int) (Math.random() * 20) + 1;
            int randomExplosionPower  = RANDOM.nextInt(3) + 3;
            AttributeInstance attr = ghast.getAttribute(Attribute.MAX_HEALTH);
            assert attr != null;
            attr.setBaseValue((40+randomHealth)*2);
            ghast.setHealth(attr.getBaseValue());
            ghast.setExplosionPower(randomExplosionPower);
        });
        GHAST_MODIFIER.register(demonicGhast);
    }
}
