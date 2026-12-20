import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ShiftPlanFixed {

    private static final double MAX_HOURS_PER_SHIFT = 10.0;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public static void main(String[] args) {
        List<Brigade> brigades = new ArrayList<>();
        brigades.add(new Brigade("Иванов", 11.0, true));
        brigades.add(new Brigade("Петров", 0.0, true));
        brigades.add(new Brigade("Сидоров", 4.5, false));
        brigades.add(new Brigade("Козлов", 8.0, true));

        String result = make(brigades, 2);
        check(result.equals("Петров; Козлов; "), "состав наряда сохранён");
        check(brigades.size() == 4, "входной список не изменён");
        check(make(brigades, 0, Path.of("наряд_zero.txt")).isEmpty(), "need=0 возвращает пустую строку");

        checkThrows(() -> make(null, 1), "null-список отклонён");
        checkThrows(() -> make(brigades, -1), "отрицательное need отклонено");
        checkThrows(() -> make(brigades, 3), "need больше доступных бригад отклонён");
        checkThrows(() -> new Brigade("", 1.0, true), "пустая фамилия отклонена");
        checkThrows(() -> new Brigade("Тест", Double.NaN, true), "NaN часы отклонены");
        checkThrows(() -> new Brigade("Тест", Double.POSITIVE_INFINITY, true), "бесконечные часы отклонены");
        checkThrows(() -> make(List.of(new Brigade("Тест", -1.0, true)), 1), "отрицательные часы отклонены");

        System.out.println("Готово. Журнал: " + logMessage("наряд сформирован"));
    }

    public static String make(List<Brigade> brigades, int need) {
        return make(brigades, need, Path.of("наряд.txt"));
    }

    public static String make(List<Brigade> brigades, int need, Path outputPath) {
        if (brigades == null) {
            throw new IllegalArgumentException("Список бригад не может быть null");
        }
        if (need < 0) {
            throw new IllegalArgumentException("Количество бригад не может быть отрицательным");
        }
        if (outputPath == null) {
            throw new IllegalArgumentException("Путь к файлу не может быть null");
        }

        List<Brigade> eligible = new ArrayList<>();
        for (Brigade brigade : brigades) {
            if (brigade == null) {
                throw new IllegalArgumentException("Элемент списка бригад не может быть null");
            }
            if (!brigade.admitted || brigade.hoursPerShift > MAX_HOURS_PER_SHIFT) {
                continue;
            }
            eligible.add(brigade);
        }

        if (need > eligible.size()) {
            throw new IllegalArgumentException(
                    "Недостаточно подходящих бригад: нужно " + need + ", доступно " + eligible.size());
        }

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < need; i++) {
            result.append(eligible.get(i).lastName).append("; ");
        }

        writePlan(outputPath, result.toString());
        return result.toString();
    }

    private static void writePlan(Path outputPath, String content) {
        try (FileWriter writer = new FileWriter(outputPath.toFile())) {
            writer.write(content);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось записать наряд в файл " + outputPath, e);
        }
    }

    private static String logMessage(String text) {
        return LocalDate.now().format(DATE_FORMAT) + " " + text;
    }

    private static void check(boolean condition, String message) {
        if (condition) {
            System.out.println("[OK] " + message);
        } else {
            System.out.println("[FAIL] " + message);
            throw new AssertionError("Проверка не пройдена: " + message);
        }
    }

    private static void checkThrows(Runnable action, String message) {
        try {
            action.run();
            System.out.println("[FAIL] " + message);
            throw new AssertionError("Ожидалось исключение: " + message);
        } catch (RuntimeException expected) {
            if (expected instanceof IllegalArgumentException) {
                System.out.println("[OK] " + message);
            } else {
                System.out.println("[FAIL] " + message + " — неожиданное исключение: " + expected);
                throw new AssertionError("Неожиданное исключение: " + expected, expected);
            }
        }
    }
}

class Brigade {
    final String lastName;
    final double hoursPerShift;
    final boolean admitted;

    Brigade(String lastName, double hoursPerShift, boolean admitted) {
        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Фамилия не может быть пустой");
        }
        if (!Double.isFinite(hoursPerShift) || hoursPerShift < 0) {
            throw new IllegalArgumentException("Часы смены должны быть конечным неотрицательным числом");
        }
        this.lastName = lastName;
        this.hoursPerShift = hoursPerShift;
        this.admitted = admitted;
    }
}