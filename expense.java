import javafx.beans.property.*;

public class Expense {
    private final StringProperty category;
    private final StringProperty description;
    private final DoubleProperty amount;
    private final StringProperty date;

    public Expense(String category, String description, double amount, String date) {
        this.category = new SimpleStringProperty(category);
        this.description = new SimpleStringProperty(description);
        this.amount = new SimpleDoubleProperty(amount);
        this.date = new SimpleStringProperty(date);
    }

    public StringProperty categoryProperty() { return category; }
    public StringProperty descriptionProperty() { return description; }
    public DoubleProperty amountProperty() { return amount; }
    public StringProperty dateProperty() { return date; }
}
