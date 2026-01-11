import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class SavingsApp {
    private List<Goal> goals = new ArrayList<>();
    private CategoryManager categoryManager = new CategoryManager();
    private Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        SavingsApp app = new SavingsApp();
        app.run();
    }

    private void run() {
        System.out.println("=== 🐷 КОПИЛКА ===");
        while (true) {
            showMenu();
            int choice = getIntInput("Выберите действие: ");
            switch (choice) {
                case 1 -> addGoal();
                case 2 -> updateGoalBalance();
                case 3 -> viewProgress();
                case 4 -> markGoalAsCompleted();
                case 5 -> manageCategories();
                case 6 -> deleteGoal();
                case 7 -> showOverallProgress();
                case 8 -> setReminderForGoal(); // повышенный уровень
                case 9 -> suggestDeadline(); // повышенный уровень
                case 0 -> {
                    System.out.println("До свидания!");
                    return;
                }
                default -> System.out.println("❌ Неверный выбор. Попробуйте снова.");
            }
        }
    }

    private void showMenu() {
        System.out.println("\n--- МЕНЮ ---");
        System.out.println("1. Добавить цель");
        System.out.println("2. Изменить баланс цели");
        System.out.println("3. Просмотреть прогресс по цели");
        System.out.println("4. Отметить цель как выполненную");
        System.out.println("5. Управление категориями");
        System.out.println("6. Удалить цель");
        System.out.println("7. Общий прогресс по всем целям");
        System.out.println("8. Установить напоминание (повышенный уровень)");
        System.out.println("9. Предложить дату завершения (повышенный уровень)");
        System.out.println("0. Выход");
    }

    // 1.1 Добавление цели
    private void addGoal() {
        System.out.print("Введите название цели: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("❌ Название не может быть пустым.");
            return;
        }

        double targetAmount = getDoubleInput("Введите итоговую сумму: ");
        if (targetAmount <= 0) {
            System.out.println("❌ Сумма должна быть положительной.");
            return;
        }

        double currentBalance = getDoubleInput("Введите начальный баланс (по умолчанию 0): ");
        if (currentBalance < 0) {
            System.out.println("❌ Баланс не может быть отрицательным.");
            return;
        }

        System.out.print("Введите категорию: ");
        String category = scanner.nextLine().trim();
        if (category.isEmpty()) {
            category = "Без категории";
        }
        categoryManager.addCategory(category); // автоматически добавляем новую категорию

        LocalDate deadline = null;
        System.out.print("Введите дату завершения (дд.мм.гггг) или оставьте пустой: ");
        String dateStr = scanner.nextLine().trim();
        if (!dateStr.isEmpty()) {
            try {
                deadline = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            } catch (DateTimeParseException e) {
                System.out.println("⚠️ Неверный формат даты. Дата не установлена.");
            }
        }

        Goal goal = new Goal(name, targetAmount, currentBalance, category, deadline);
        goals.add(goal);
        System.out.println("✅ Цель добавлена: " + goal);
    }

    // 1.2 Изменение баланса
    private void updateGoalBalance() {
        if (goals.isEmpty()) {
            System.out.println("❌ Нет целей для изменения.");
            return;
        }
        listGoals();
        int index = getIntInput("Выберите номер цели: ") - 1;
        if (index < 0 || index >= goals.size()) {
            System.out.println("❌ Неверный номер.");
            return;
        }

        Goal goal = goals.get(index);
        System.out.print("Введите сумму для изменения (положительная — добавить, отрицательная — вычесть): ");
        double amount = getDoubleInput("");
        try {
            if (amount > 0) {
                goal.addAmount(amount);
            } else {
                goal.subtractAmount(-amount); // передаём положительное значение
            }
            System.out.println("✅ Баланс обновлён: " + goal);
            if (goal.getCurrentBalance() > goal.getTargetAmount()) {
                System.out.println("⚠️ Баланс превышает итоговую сумму!");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("❌ Ошибка: " + e.getMessage());
        }
    }

    // 1.3 Просмотр прогресса
    private void viewProgress() {
        if (goals.isEmpty()) {
            System.out.println("❌ Нет целей для просмотра.");
            return;
        }
        listGoals();
        int index = getIntInput("Выберите номер цели: ") - 1;
        if (index < 0 || index >= goals.size()) {
            System.out.println("❌ Неверный номер.");
            return;
        }
        Goal goal = goals.get(index);
        System.out.println("📊 Прогресс: " + goal.getProgressPercentage() + "%");
        System.out.println(goal);
    }

    // 1.4 Изменение статуса (отметить как выполненную)
    private void markGoalAsCompleted() {
        if (goals.isEmpty()) {
            System.out.println("❌ Нет целей для отметки.");
            return;
        }
        listGoals();
        int index = getIntInput("Выберите номер цели: ") - 1;
        if (index < 0 || index >= goals.size()) {
            System.out.println("❌ Неверный номер.");
            return;
        }
        Goal goal = goals.get(index);
        if (goal.getCurrentBalance() >= goal.getTargetAmount()) {
            goal.setCompleted(true);
            System.out.println("✅ Цель отмечена как выполненная: " + goal);
        } else {
            System.out.println("❌ Цель не достигла итоговой суммы. Нельзя отметить как выполненную.");
        }
    }

    // 1.5 Категоризация целей
    private void manageCategories() {
        System.out.println("\n--- УПРАВЛЕНИЕ КАТЕГОРИЯМИ ---");
        System.out.println("1. Показать все категории");
        System.out.println("2. Добавить категорию (будет автоматически добавлена при создании цели)");
        System.out.println("3. Удалить категорию (не удаляет цели!)");
        int choice = getIntInput("Выберите действие: ");
        switch (choice) {
            case 1 -> {
                System.out.println("📌 Все категории:");
                for (String cat : categoryManager.getAllCategories()) {
                    System.out.println("- " + cat);
                }
            }
            case 2 -> {
                System.out.print("Введите название категории: ");
                String cat = scanner.nextLine().trim();
                if (!cat.isEmpty()) {
                    categoryManager.addCategory(cat);
                    System.out.println("✅ Категория добавлена: " + cat);
                }
            }
            case 3 -> {
                System.out.print("Введите название категории для удаления: ");
                String cat = scanner.nextLine().trim();
                if (categoryManager.isValidCategory(cat)) {
                    categoryManager.removeCategory(cat);
                    System.out.println("✅ Категория удалена: " + cat);
                } else {
                    System.out.println("❌ Категория не найдена.");
                }
            }
            default -> System.out.println("❌ Неверный выбор.");
        }
    }

    // 1.6 Удаление цели
    private void deleteGoal() {
        if (goals.isEmpty()) {
            System.out.println("❌ Нет целей для удаления.");
            return;
        }
        listGoals();
        int index = getIntInput("Выберите номер цели для удаления: ") - 1;
        if (index < 0 || index >= goals.size()) {
            System.out.println("❌ Неверный номер.");
            return;
        }
        Goal removed = goals.remove(index);
        System.out.println("🗑️ Цель удалена: " + removed);
    }

    // Дополнительно: Общий прогресс по всем целям
    private void showOverallProgress() {
        if (goals.isEmpty()) {
            System.out.println("❌ Нет целей для подсчёта общего прогресса.");
            return;
        }

        double totalTarget = 0;
        double totalCurrent = 0;

        for (Goal goal : goals) {
            totalTarget += goal.getTargetAmount();
            totalCurrent += goal.getCurrentBalance();
        }

        double overallProgress = totalTarget > 0 ? (totalCurrent / totalTarget) * 100 : 0;
        System.out.printf("📈 Общий прогресс: %.1f%%\n", overallProgress);
        System.out.printf("💰 Всего накоплено: %.2f из %.2f\n", totalCurrent, totalTarget);

        if (overallProgress >= 80) {
            System.out.println("🎉 Поздравляем! Вы достигли 80% общего прогресса!");
        }
    }

    // Повышенный уровень: Установка напоминаний
    private void setReminderForGoal() {
        if (goals.isEmpty()) {
            System.out.println("❌ Нет целей для установки напоминания.");
            return;
        }
        listGoals();
        int index = getIntInput("Выберите номер цели: ") - 1;
        if (index < 0 || index >= goals.size()) {
            System.out.println("❌ Неверный номер.");
            return;
        }
        Goal goal = goals.get(index);
        System.out.print("Введите дату напоминания (дд.мм.гггг): ");
        String dateStr = scanner.nextLine().trim();
        try {
            LocalDate reminderDate = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            System.out.println("🔔 Напоминание установлено на " + reminderDate + " для цели: " + goal.getName());
            // Здесь можно сохранить напоминание в файл или в памяти (для простоты — просто вывод)
        } catch (DateTimeParseException e) {
            System.out.println("❌ Неверный формат даты.");
        }
    }

    // Повышенный уровень: Предложение даты завершения
    private void suggestDeadline() {
        if (goals.isEmpty()) {
            System.out.println("❌ Нет целей для анализа.");
            return;
        }
        listGoals();
        int index = getIntInput("Выберите номер цели: ") - 1;
        if (index < 0 || index >= goals.size()) {
            System.out.println("❌ Неверный номер.");
            return;
        }
        Goal goal = goals.get(index);

        if (goal.getCurrentBalance() >= goal.getTargetAmount()) {
            System.out.println("✅ Цель уже выполнена!");
            return;
        }

        System.out.print("Введите среднюю сумму, которую вы планируете добавлять ежемесячно: ");
        double monthlyAmount = getDoubleInput("");

        if (monthlyAmount <= 0) {
            System.out.println("❌ Сумма должна быть положительной.");
            return;
        }

        double remaining = goal.getTargetAmount() - goal.getCurrentBalance();
        int monthsNeeded = (int) Math.ceil(remaining / monthlyAmount);

        LocalDate suggestedDate = LocalDate.now().plusMonths(monthsNeeded);
        System.out.printf("📅 Рекомендуемая дата завершения: %s (%d месяцев)\n",
                suggestedDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")), monthsNeeded);
    }

    // Вспомогательные методы

    private void listGoals() {
        System.out.println("\n📋 Список целей:");
        for (int i = 0; i < goals.size(); i++) {
            System.out.println((i + 1) + ". " + goals.get(i));
        }
    }

    private int getIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("❌ Введите целое число.");
            }
        }
    }

    private double getDoubleInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("❌ Введите число.");
            }
        }
    }
}