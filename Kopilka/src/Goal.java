import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Goal {
    private String name;
    private double targetAmount;
    private double currentBalance;
    private String category;
    private LocalDate deadline;
    private boolean isCompleted;

    public Goal(String name, double targetAmount, double currentBalance, String category, LocalDate deadline) {
        this.name = name;
        this.targetAmount = targetAmount;
        this.currentBalance = currentBalance;
        this.category = category;
        this.deadline = deadline;
        this.isCompleted = false;
    }

    // Геттеры и сеттеры
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getTargetAmount() { return targetAmount; }
    public void setTargetAmount(double targetAmount) { this.targetAmount = targetAmount; }

    public double getCurrentBalance() { return currentBalance; }
    public void setCurrentBalance(double currentBalance) {
        if (currentBalance < 0) {
            throw new IllegalArgumentException("Баланс не может быть отрицательным.");
        }
        this.currentBalance = currentBalance;
    }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }

    // Методы для работы с балансом
    public void addAmount(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Нельзя добавить отрицательную сумму.");
        }
        this.currentBalance += amount;
        checkCompletion();
    }

    public void subtractAmount(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Нельзя вычесть отрицательную сумму.");
        }
        if (this.currentBalance - amount < 0) {
            throw new IllegalArgumentException("Баланс не может стать отрицательным.");
        }
        this.currentBalance -= amount;
    }

    // Проверка выполнения цели
    private void checkCompletion() {
        if (this.currentBalance >= this.targetAmount) {
            this.isCompleted = true;
        }
    }

    // Процент выполнения
    public double getProgressPercentage() {
        return Math.min(100.0, (currentBalance / targetAmount) * 100);
    }

    // Возвращает строковое представление цели
    @Override
    public String toString() {
        String status = isCompleted ? "✅ Выполнена" : "⏳ Не выполнена";
        String progress = String.format("%.1f%%", getProgressPercentage());
        String deadlineStr = deadline != null ? deadline.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) : "без даты";
        return String.format("[%s] %s | Цель: %.2f | Баланс: %.2f | Категория: %s | Дедлайн: %s | Прогресс: %s",
                status, name, targetAmount, currentBalance, category, deadlineStr, progress);
    }
}