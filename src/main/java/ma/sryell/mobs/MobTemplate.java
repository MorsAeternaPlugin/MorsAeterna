package ma.sryell.mobs;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

import java.util.function.Consumer;

public class MobTemplate<T extends LivingEntity> {

    private final double probability;
    private final Class<T> type;
    private final Consumer<T> modifier;

    public MobTemplate(Class<T> type, double probability, Consumer<T> modifier) {
        this.type = type;
        this.probability = probability;
        this.modifier = modifier;
    }

    public double getProbability() {
        return probability;
    }

    public boolean matches(Entity entity) {
        return type.isInstance(entity);
    }

    public void apply(Entity entity) {
        modifier.accept(type.cast(entity));
    }

    public Class<? extends org.bukkit.entity.Entity> getSpawnClass() {
        return (Class<? extends org.bukkit.entity.Entity>) type;
    }

}