package semester1.practice10.homework;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

class Artifact {
    private final String name;
    private final int costKarbovanets;
    private final double radiationLevel;

    public Artifact(String name, int costKarbovanets, double radiationLevel) {
        this.name = name;
        this.costKarbovanets = costKarbovanets;
        this.radiationLevel = radiationLevel;
    }

    public String getName() {
        return name;
    }

    public int getCostKarbovanets() {
        return costKarbovanets;
    }

    public double getRadiationLevel() {
        return radiationLevel;
    }

    public boolean isRadioactiveDud(double maxSafeRadiation) {
        return radiationLevel > maxSafeRadiation || costKarbovanets <= 0;
    }

    @Override
    public String toString() {
        return String.format(
                Locale.US,
                "[Артефакт: '%s' | Ціна: %6d крб | Радіація: %5.1f мкЗв/год]",
                name, costKarbovanets, radiationLevel
        ).replace(",", " ");
    }
}

public class Task5StalkerBackpackAndSidorovichLoot {

    public static final double MAX_SAFE_RADIATION = 50.0;
    private static final int LEAD_CONTAINER_THRESHOLD = 15_000;

    public static void main(String[] args) {
        var backpack = new ArrayList<Artifact>();
        backpack.add(new Artifact("Бенгальський вогонь", 9_500, 14.5));
        backpack.add(new Artifact("Фоняча Пустушка", 0, 92.0));
        backpack.add(new Artifact("Крівник", 18_500, 26.0));
        backpack.add(new Artifact("Аномальний Шлак", 1_200, 135.4));
        backpack.add(new Artifact("Виверт", 11_000, 18.0));
        backpack.add(new Artifact("Іржава Пустушка", 500, 78.5));
        backpack.add(new Artifact("Компас", 45_000, 32.0));

        System.out.println("================ ☢️ S.T.A.L.K.E.R. 2: РЕЙД ДИКИМ СХОДОМ ЗОНИ ТА ЛАВКА СИДОРОВИЧА ☢️ ================");
        System.out.printf(
                Locale.US,
                "Сталкер: Скіф | Маршрут: Дикий Схід Зони -> Бункер Сидоровича | Допустима норма радіації: %.1f мкЗв/год%n%n",
                MAX_SAFE_RADIATION
        );

        System.out.printf("[1. ВМІСТ РЮКЗАКА ПІСЛЯ ВИЛАЗКИ (ДО ЧИСТКИ — %d об'єктів у ArrayList)]:%n", backpack.size());
        double initialRadiation = 0.0;
        for (int i = 0; i < backpack.size(); i++) {
            Artifact item = backpack.get(i);
            initialRadiation += item.getRadiationLevel();
            System.out.printf(Locale.US, "%d. %s%n", i + 1, item);
        }
        String dangerWarning = initialRadiation > MAX_SAFE_RADIATION ? " (⚠️ НЕБЕЗПЕЧНИЙ РІВЕНЬ!)" : " (✅ Безпечний рівень)";
        System.out.println("---------------------------------------------------------------------------------------------------");
        System.out.printf(
                Locale.US,
                "Всього знахідок у рюкзаку: %d шт. | Сумарний фон рюкзака: %.1f мкЗв/год%s%n%n",
                backpack.size(), initialRadiation, dangerWarning
        );

        System.out.println("[2. ДЕЗАКТИВАЦІЯ ТА ВІДСІЮВАННЯ ПУСТУШОК ЧЕРЕЗ ITERATOR]:");
        demonstrateFailFastOnBackpack(backpack);
        System.out.println("  -> Запускаємо безпечне очищення рюкзака через Iterator<Artifact> та iterator.remove()...");
        int removedCount = purgeRadioactiveDudsWithIterator(backpack, MAX_SAFE_RADIATION);

        double cleanRadiation = 0.0;
        for (int i = 0; i < backpack.size(); i++) {
            cleanRadiation += backpack.get(i).getRadiationLevel();
        }
        System.out.printf("  ✅ Очищення завершено! Вилучено радіоактивних пустушок: %d шт.%n", removedCount);
        System.out.printf(
                Locale.US,
                "  Залишилося чистих артефактів у рюкзаку: %d шт. | Безпечний фон: %.1f мкЗв/год%n%n",
                backpack.size(), cleanRadiation
        );

        System.out.println("[3. КОНТЕЙНЕРИ АРТЕФАКТІВ ТА РАНЖУВАННЯ ЗНАХІДОК ДЛЯ СИДОРОВИЧА]:");
        var leadSpecialContainer = new ArrayList<Artifact>();
        var standardBeltContainer = new ArrayList<Artifact>();
        distributeAndRankForSidorovich(backpack, leadSpecialContainer, standardBeltContainer);

        System.out.printf(
                "  🛡️ Свинцевий спецконтейнер (>= 15 000 крб, %d шт.): %s%n",
                leadSpecialContainer.size(), formatContainerPreview(leadSpecialContainer)
        );
        System.out.printf(
                "  🎒 Стандартний контейнер   (<  15 000 крб, %d шт.): %s%n%n",
                standardBeltContainer.size(), formatContainerPreview(standardBeltContainer)
        );

        findTopArtifactAndPrintReceipt(backpack);
        System.out.println("===================================================================================================");
    }

    public static void demonstrateFailFastOnBackpack(List<Artifact> backpack) {
        List<Artifact> copy = new ArrayList<>(backpack);
        try {
            for (Artifact artifact : copy) {
                if (artifact.isRadioactiveDud(MAX_SAFE_RADIATION)) {
                    copy.remove(artifact);
                }
            }
        } catch (ConcurrentModificationException e) {
            System.out.println("  ⚡ [Перевірка КПК]: Спроба прямого backpack.remove() у циклі for-each перехоплена -> ConcurrentModificationException!");
        }
    }

    public static int purgeRadioactiveDudsWithIterator(List<Artifact> backpack, double maxRadiation) {
        Iterator<Artifact> iterator = backpack.iterator();
        int removedDuds = 0;
        while (iterator.hasNext()) {
            Artifact current = iterator.next();
            if (current.isRadioactiveDud(maxRadiation)) {
                System.out.printf(
                        Locale.US,
                        "  ☢️ [Iterator.remove] Викинуто небезпечну пустушку: '%s' (Радіація: %.1f мкЗв/год > %.1f)%n",
                        current.getName(), current.getRadiationLevel(), maxRadiation
                );
                iterator.remove();
                removedDuds++;
            }
        }
        return removedDuds;
    }

    public static void distributeAndRankForSidorovich(
            List<Artifact> cleanLoot,
            List<Artifact> leadContainer,
            List<Artifact> standardPouch
    ) {
        leadContainer.clear();
        standardPouch.clear();

        // Сортування чистих артефактів за спаданням вартості через get та set
        for (int i = 0; i < cleanLoot.size(); i++) {
            int maxIndex = i;
            for (int j = i + 1; j < cleanLoot.size(); j++) {
                if (cleanLoot.get(j).getCostKarbovanets() > cleanLoot.get(maxIndex).getCostKarbovanets()) {
                    maxIndex = j;
                }
            }
            if (maxIndex != i) {
                Artifact temp = cleanLoot.get(i);
                cleanLoot.set(i, cleanLoot.get(maxIndex));
                cleanLoot.set(maxIndex, temp);
            }
        }

        // Розподіл по контейнерах базовим методом add
        for (int i = 0; i < cleanLoot.size(); i++) {
            Artifact item = cleanLoot.get(i);
            if (item.getCostKarbovanets() >= LEAD_CONTAINER_THRESHOLD) {
                leadContainer.add(item);
            } else {
                standardPouch.add(item);
            }
        }
    }

    public static void findTopArtifactAndPrintReceipt(List<Artifact> cleanLoot) {
        System.out.println("  📋 Фінальний чек та ранжований список хабару у Сидоровича:");
        String[] medals = {"🥇", "🥈", "🥉", "  "};

        int maxCost = Integer.MIN_VALUE;
        Artifact topArtifact = null;
        int totalCost = 0;

        for (int i = 0; i < cleanLoot.size(); i++) {
            Artifact item = cleanLoot.get(i);
            int cost = item.getCostKarbovanets();
            totalCost += cost;

            if (cost > maxCost) {
                maxCost = cost;
                topArtifact = item;
            }

            String medal = i < medals.length ? medals[i] : "  ";
            System.out.printf(
                    Locale.US,
                    "    %s #%d. %-19s — %6d крб (Фон: %4.1f мкЗв/год)%n",
                    medal, i + 1, "'" + item.getName() + "'", cost, item.getRadiationLevel()
            );
        }

        System.out.println("---------------------------------------------------------------------------------------------------");
        if (topArtifact != null) {
            System.out.printf(
                    "  👑 Найдорожчий артефакт рейду: '%s' (%s крб)%n",
                    topArtifact.getName(), formatKarbovanets(topArtifact.getCostKarbovanets())
            );
        }
        System.out.printf("  💰 ПІДСУМКОВА ВАРТІСТЬ ЧИСТОГО ХАБАРУ: %s крб%n", formatKarbovanets(totalCost));
        System.out.printf(
                "  💬 Сидорович: «Непоганий улов із Дикого Сходу, Скіфе! Добре, що радіоактивні пустушки відсіяв — тримай свої %s карбованців!»%n",
                formatKarbovanets(totalCost)
        );
    }

    private static String formatContainerPreview(List<Artifact> container) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < container.size(); i++) {
            Artifact item = container.get(i);
            if (i > 0) {
                sb.append(", ");
            }
            sb.append("'").append(item.getName()).append("' (")
                    .append(formatKarbovanets(item.getCostKarbovanets())).append(" крб)");
        }
        sb.append("]");
        return sb.toString();
    }

    private static String formatKarbovanets(int amount) {
        return String.format(Locale.US, "%,d", amount).replace(",", " ");
    }
}