package semester1.practice12.homework;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

abstract class ZoneItem {
    private final String id;
    private final String name;
    private final double weightKg;

    protected ZoneItem(String id, String name, double weightKg) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID предмета не може бути порожнім");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Назва предмета не може бути порожньою");
        }
        if (weightKg <= 0) {
            throw new IllegalArgumentException("Вага предмета повинна бути більшою за 0 кг");
        }
        this.id = id;
        this.name = name;
        this.weightKg = weightKg;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public abstract String getItemType();

    public abstract boolean isUsable();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ZoneItem other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

class Artifact extends ZoneItem {
    private final double radiation;
    private final int protection;

    public Artifact(String id, String name, double weightKg, double radiation, int protection) {
        super(id, name, weightKg);
        this.radiation = radiation;
        this.protection = protection;
    }

    public double getRadiation() {
        return radiation;
    }

    public int getProtection() {
        return protection;
    }

    @Override
    public String getItemType() {
        return "Артефакт";
    }

    @Override
    public boolean isUsable() {
        return true;
    }
}

class Medkit extends ZoneItem {
    private int usesLeft;

    public Medkit(String id, String name, double weightKg, int usesLeft) {
        super(id, name, weightKg);
        if (usesLeft < 0) {
            throw new IllegalArgumentException("Кількість зарядів не може бути від'ємною");
        }
        this.usesLeft = usesLeft;
    }

    public int getUsesLeft() {
        return usesLeft;
    }

    public boolean use() {
        if (usesLeft > 0) {
            usesLeft--;
            return true;
        }
        return false;
    }

    @Override
    public String getItemType() {
        return "Аптечка";
    }

    @Override
    public boolean isUsable() {
        return usesLeft > 0;
    }
}

class Detector extends ZoneItem {
    private int batteryPercent;

    public Detector(String id, String name, double weightKg, int batteryPercent) {
        super(id, name, weightKg);
        if (batteryPercent < 0 || batteryPercent > 100) {
            throw new IllegalArgumentException("Заряд батареї має бути в межах 0..100%");
        }
        this.batteryPercent = batteryPercent;
    }

    public int getBatteryPercent() {
        return batteryPercent;
    }

    @Override
    public String getItemType() {
        return "Детектор";
    }

    @Override
    public boolean isUsable() {
        return batteryPercent > 0;
    }
}

class Stalker {
    public static final int MAX_BELT_ARTIFACTS = 4;

    private final String callSign;
    private final HashSet<Artifact> artifactBelt = new HashSet<>();
    private final ArrayList<ZoneItem> backpack = new ArrayList<>();
    private final HashSet<String> visitedLocations = new LinkedHashSet<>();

    public Stalker(String callSign) {
        this.callSign = callSign;
    }

    public String getCallSign() {
        return callSign;
    }

    public boolean equipArtifact(Artifact art) {
        if (art == null || artifactBelt.size() >= MAX_BELT_ARTIFACTS) {
            return false;
        }
        return artifactBelt.add(art);
    }

    public boolean hasArtifactEquipped(Artifact art) {
        return artifactBelt.contains(art);
    }

    public int getBeltSize() {
        return artifactBelt.size();
    }

    public void addToBackpack(ZoneItem item) {
        if (item != null) {
            backpack.add(item);
        }
    }

    public int getBackpackSize() {
        return backpack.size();
    }

    public List<ZoneItem> getBackpackItemsCopy() {
        return new ArrayList<>(backpack);
    }

    public int cleanBackpack() {
        int removed = 0;
        Iterator<ZoneItem> it = backpack.iterator();
        while (it.hasNext()) {
            ZoneItem item = it.next();
            if (!item.isUsable()) {
                String reason = describeUnusableReason(item);
                System.out.printf("  🗑️ Викинуто [%s]:  %s (%s)%n", item.getItemType(), item.getName(), reason);
                it.remove();
                removed++;
            }
        }
        return removed;
    }

    private String describeUnusableReason(ZoneItem item) {
        if (item instanceof Medkit medkit) {
            return "непридатна: " + medkit.getUsesLeft() + " зарядів";
        }
        if (item instanceof Detector detector) {
            return "непридатний: батарея " + detector.getBatteryPercent() + "%";
        }
        return "непридатний";
    }

    public double getTotalWeightKg() {
        double total = 0.0;
        for (Artifact art : artifactBelt) {
            total += art.getWeightKg();
        }
        for (ZoneItem item : backpack) {
            total += item.getWeightKg();
        }
        return total;
    }

    public double getNetRadiation() {
        double net = 0.0;
        for (Artifact art : artifactBelt) {
            net += art.getRadiation();
        }
        return net;
    }

    public int getTotalProtection() {
        int total = 0;
        for (Artifact art : artifactBelt) {
            total += art.getProtection();
        }
        return total;
    }

    public void addVisitedLocation(String location) {
        if (location != null && !location.isBlank()) {
            visitedLocations.add(location);
        }
    }

    public HashSet<String> getVisitedLocationsCopy() {
        return new LinkedHashSet<>(visitedLocations);
    }

    public HashSet<String> getCommonLocations(HashSet<String> ally) {
        HashSet<String> common = new LinkedHashSet<>(visitedLocations);
        common.retainAll(ally);
        return common;
    }

    public HashSet<String> getNewLocationsFromAlly(HashSet<String> ally) {
        HashSet<String> newTargets = new LinkedHashSet<>(ally);
        newTargets.removeAll(visitedLocations);
        return newTargets;
    }
}

public class Task5StalkerInventorySim {

    public static void main(String[] args) {
        Stalker skif = new Stalker("Скіф");

        System.out.println("================ ☢️ S.T.A.L.K.E.R. 2: СПОРЯДЖЕННЯ СТАЛКЕРА ☢️ ================");
        System.out.printf("Сталкер: %s | Максимум слотів на поясі: %d%n%n", skif.getCallSign(), Stalker.MAX_BELT_ARTIFACTS);

        System.out.println("--- 1. Пояс артефактів (HashSet) ---");
        Artifact medusa = new Artifact("ART-1", "Медуза", 0.4, -2.0, 15);
        Artifact soul = new Artifact("ART-2", "Душа", 0.5, +3.5, 25);
        Artifact medusaDuplicate = new Artifact("ART-1", "Медуза", 0.4, -2.0, 15);
        Artifact compass = new Artifact("ART-3", "Компас", 0.6, +2.5, 40);

        equipAndLog(skif, medusa, medusaDuplicate);
        equipAndLog(skif, soul, medusaDuplicate);
        equipAndLog(skif, medusaDuplicate, medusaDuplicate);
        equipAndLog(skif, compass, medusaDuplicate);
        System.out.println();

        System.out.println("--- 2. Ревізія рюкзака через Iterator.remove() ---");
        Medkit regularMedkit = new Medkit("MED-1", "Звичайна аптечка", 0.3, 1);
        regularMedkit.use();
        Medkit armyMedkit = new Medkit("MED-2", "Армійська аптечка", 0.4, 2);
        Detector echoDetector = new Detector("DET-1", "Детектор Відгук", 0.5, 0);
        Detector velesDetector = new Detector("DET-2", "Детектор Велес", 0.7, 85);

        skif.addToBackpack(regularMedkit);
        skif.addToBackpack(armyMedkit);
        skif.addToBackpack(echoDetector);
        skif.addToBackpack(velesDetector);

        int removedCount = skif.cleanBackpack();
        System.out.printf("Підсумок ревізії: видалено %d предмети, у рюкзаку залишилось %d.%n%n", removedCount, skif.getBackpackSize());

        System.out.println("--- 3. Загальний стан сталкера ---");
        System.out.printf(
                Locale.US,
                "- Пояс: %d артефакти | Сумарний захист: %d%% | Радіація: %+.2f мЗв/хв%n",
                skif.getBeltSize(), skif.getTotalProtection(), skif.getNetRadiation()
        );
        System.out.printf("- Рюкзак: %s%n", formatBackpackSummary(skif.getBackpackItemsCopy()));
        System.out.printf(Locale.US, "- Загальна вага спорядження: %.2f кг%n%n", skif.getTotalWeightKg());

        System.out.println("--- 4. Синхронізація КПК (HashSet) ---");
        skif.addVisitedLocation("Залісся");
        skif.addVisitedLocation("Кордон");
        skif.addVisitedLocation("Звалище");
        skif.addVisitedLocation("Янтар");

        HashSet<String> allyLocations = new LinkedHashSet<>();
        allyLocations.add("Залісся");
        allyLocations.add("Янтар");
        allyLocations.add("Росток");
        allyLocations.add("Прип'ять");

        HashSet<String> skifLocations = skif.getVisitedLocationsCopy();
        HashSet<String> commonLocations = skif.getCommonLocations(allyLocations);
        HashSet<String> newTargets = skif.getNewLocationsFromAlly(allyLocations);

        System.out.printf("  Локації Скіфа [%d]:          %s%n", skifLocations.size(), skifLocations);
        System.out.printf("  Локації союзника [%d]:       %s%n", allyLocations.size(), allyLocations);
        System.out.printf("  Спільні локації (A ∩ B):    %s%n", commonLocations);
        System.out.printf("  Нові цілі розвідки (B \\ A): %s%n", newTargets);
        System.out.println("==============================================================================");
    }

    private static void equipAndLog(Stalker stalker, Artifact candidate, Artifact duplicateCheck) {
        if (stalker.equipArtifact(candidate)) {
            System.out.printf(
                    Locale.US,
                    "  ✅ Надіто: %-7s [%.1f кг | Радіація: %+.1f мЗв/хв | Захист: +%d%%]%n",
                    candidate.getName(), candidate.getWeightKg(), candidate.getRadiation(), candidate.getProtection()
            );
        } else if (stalker.hasArtifactEquipped(candidate)) {
            System.out.printf(
                    "  ⚠️ Відхилено (дублікат!): %s (%s) вже є на поясі!%n",
                    duplicateCheck.getName(), duplicateCheck.getId()
            );
        } else {
            System.out.printf("  ⚠️ Відхилено: пояс заповнений або предмет недоступний (%s).%n", candidate.getName());
        }
    }

    private static String formatBackpackSummary(List<ZoneItem> items) {
        List<String> parts = new ArrayList<>();
        for (ZoneItem item : items) {
            if (item instanceof Medkit medkit) {
                parts.add(medkit.getName() + " (" + medkit.getUsesLeft() + " заряди)");
            } else if (item instanceof Detector detector) {
                parts.add(detector.getName() + " (" + detector.getBatteryPercent() + "%)");
            } else {
                parts.add(item.getName());
            }
        }
        return String.join(", ", parts);
    }
}