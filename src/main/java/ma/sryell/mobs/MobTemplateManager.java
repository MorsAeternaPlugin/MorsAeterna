package ma.sryell.mobs;

import org.bukkit.entity.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class MobTemplateManager {

    private final List<MobTemplate<?>> templates = new ArrayList<>();
    private final Random random = new Random();

    public void register(MobTemplate<?> template) {
        templates.add(template);
    }

    public void applyRandom(Entity entity) {

        List<MobTemplate<?>> valid = templates.stream()
                .filter(t -> t.matches(entity))
                .toList();

        if (valid.isEmpty()) return;

        double r = random.nextDouble();
        double cumulative = 0;

        for (MobTemplate<?> t : valid) {
            cumulative += t.getProbability();
            if (r <= cumulative) {
                t.apply(entity);
                return;
            }
        }
    }

    public Optional<MobTemplate<?>> pickRandomTemplate() {
        if (templates.isEmpty()) return Optional.empty();

        double r = random.nextDouble();
        double cumulative = 0.0;
        for (MobTemplate<?> t : templates) {
            cumulative += t.getProbability();
            if (r <= cumulative) return Optional.of(t);
        }
        // por seguridad (por si suman < 1), devuelve la última
        return Optional.of(templates.getLast());
    }
}