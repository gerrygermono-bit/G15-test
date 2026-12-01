package cli;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import model.MovementModel;
import model.Report3Model;

public final class CliInput {
    private final Scanner scanner;

    public CliInput(Scanner scanner) {
        this.scanner = scanner;
    }

    public String line(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return "";
        }
        return scanner.nextLine().trim();
    }

    public int menuChoice(String prompt, int min, int max) {
        while (true) {
            String raw = line(prompt);
            try {
                int value = Integer.parseInt(raw);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Enter a number from " + min + " to " + max + ".");
        }
    }

    public String required(String prompt) {
        while (true) {
            String value = line(prompt);
            if (!value.isBlank()) {
                return value;
            }
            System.out.println("Value is required.");
        }
    }

    public String optional(String prompt) {
        String value = line(prompt);
        return value.isBlank() ? null : value;
    }

    public LocalDate requiredDate(String prompt) {
        while (true) {
            String raw = required(prompt);
            try {
                return LocalDate.parse(raw);
            } catch (DateTimeParseException ignored) {
                System.out.println("Invalid date. Use YYYY-MM-DD.");
            }
        }
    }

    public LocalDate optionalDate(String prompt) {
        while (true) {
            String raw = line(prompt);
            if (raw.isBlank()) {
                return null;
            }
            try {
                return LocalDate.parse(raw);
            } catch (DateTimeParseException ignored) {
                System.out.println("Invalid date. Use YYYY-MM-DD.");
            }
        }
    }

    public int requiredPositiveInt(String prompt) {
        while (true) {
            String raw = required(prompt);
            try {
                int value = Integer.parseInt(raw);
                if (value > 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Enter a positive whole number.");
        }
    }

    public int requiredNonNegativeInt(String prompt) {
        while (true) {
            String raw = required(prompt);
            try {
                int value = Integer.parseInt(raw);
                if (value >= 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Enter a nonnegative whole number.");
        }
    }

    public BigDecimal requiredPositiveMoney(String prompt) {
        while (true) {
            String raw = required(prompt);
            try {
                BigDecimal value = new BigDecimal(raw);
                if (value.compareTo(BigDecimal.ZERO) > 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Enter a positive amount.");
        }
    }

    public BigDecimal requiredNonNegativeMoney(String prompt) {
        while (true) {
            String raw = required(prompt);
            try {
                BigDecimal value = new BigDecimal(raw);
                if (value.compareTo(BigDecimal.ZERO) >= 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Enter a nonnegative amount.");
        }
    }

    public String requiredFrom(String prompt, String[] options) {
        while (true) {
            System.out.println(prompt);
            for (int i = 0; i < options.length; i++) {
                System.out.println((i + 1) + ". " + options[i]);
            }
            int choice = menuChoice("Choose: ", 1, options.length);
            return options[choice - 1];
        }
    }

    public String optionalCategory() {
        System.out.println("Category filter:");
        System.out.println("0. All");
        for (int i = 0; i < Report3Model.CATEGORIES.length; i++) {
            System.out.println((i + 1) + ". " + Report3Model.CATEGORIES[i]);
        }
        int choice = menuChoice("Choose: ", 0, Report3Model.CATEGORIES.length);
        return choice == 0 ? null : Report3Model.CATEGORIES[choice - 1];
    }

    public boolean confirm(String prompt) {
        while (true) {
            String value = required(prompt + " (Y/N): ");
            if ("Y".equalsIgnoreCase(value) || "YES".equalsIgnoreCase(value)) {
                return true;
            }
            if ("N".equalsIgnoreCase(value) || "NO".equalsIgnoreCase(value)) {
                return false;
            }
            System.out.println("Enter Y or N.");
        }
    }

    public <T> T choose(List<T> items, String prompt, Formatter<T> formatter) {
        if (items == null || items.isEmpty()) {
            return null;
        }
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + formatter.format(items.get(i)));
        }
        int choice = menuChoice(prompt, 1, items.size());
        return items.get(choice - 1);
    }

    public static String show(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    @FunctionalInterface
    public interface Formatter<T> {
        String format(T item);
    }
}
