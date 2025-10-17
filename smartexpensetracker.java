import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.sql.*;
import java.time.LocalDate;

public class SmartExpenseTracker extends Application {

    private Connection conn;
    private TableView<Expense> table;
    private ObservableList<Expense> data;
    private PieChart pieChart;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        connectDB();
        createTable();

        primaryStage.setTitle("Smart Expense Tracker");

        // Form to add expense
        TextField tfCategory = new TextField(); tfCategory.setPromptText("Category");
        TextField tfDesc = new TextField(); tfDesc.setPromptText("Description");
        TextField tfAmount = new TextField(); tfAmount.setPromptText("Amount");
        DatePicker dpDate = new DatePicker(LocalDate.now());

        Button addBtn = new Button("Add Expense");
        addBtn.setOnAction(e -> {
            String category = tfCategory.getText();
            String desc = tfDesc.getText();
            double amount = Double.parseDouble(tfAmount.getText());
            LocalDate date = dpDate.getValue();
            addExpense(category, desc, amount, date.toString());
            loadExpenses();
            updatePieChart();
            tfCategory.clear(); tfDesc.clear(); tfAmount.clear();
        });

        HBox form = new HBox(10, tfCategory, tfDesc, tfAmount, dpDate, addBtn);
        form.setPadding(new Insets(10));

        // Table to show expenses
        table = new TableView<>();
        TableColumn<Expense, String> colCategory = new TableColumn<>("Category");
        colCategory.setCellValueFactory(c -> c.getValue().categoryProperty());
        TableColumn<Expense, String> colDesc = new TableColumn<>("Description");
        colDesc.setCellValueFactory(c -> c.getValue().descriptionProperty());
        TableColumn<Expense, Double> colAmount = new TableColumn<>("Amount");
        colAmount.setCellValueFactory(c -> c.getValue().amountProperty().asObject());
        TableColumn<Expense, String> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(c -> c.getValue().dateProperty());

        table.getColumns().addAll(colCategory, colDesc, colAmount, colDate);

        data = FXCollections.observableArrayList();
        table.setItems(data);
        loadExpenses();

        // Pie chart
        pieChart = new PieChart(); pieChart.setTitle("Expenses by Category");
        updatePieChart();

        HBox mainLayout = new HBox(20, table, pieChart);
        VBox root = new VBox(10, form, mainLayout);
        root.setPadding(new Insets(10));

        primaryStage.setScene(new Scene(root, 900, 500));
        primaryStage.show();
    }

    private void connectDB() {
        try { conn = DriverManager.getConnection("jdbc:sqlite:expenses.db"); }
        catch (SQLException e) { e.printStackTrace(); }
    }

    private void createTable() {
        try (Statement stmt = conn.createStatement()) {
            String sql = "CREATE TABLE IF NOT EXISTS expenses (" +
                         "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                         "category TEXT NOT NULL," +
                         "description TEXT," +
                         "amount REAL NOT NULL," +
                         "date TEXT NOT NULL)";
            stmt.execute(sql);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void addExpense(String category, String desc, double amount, String date) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO expenses (category, description, amount, date) VALUES (?, ?, ?, ?)")) {
            ps.setString(1, category); ps.setString(2, desc);
            ps.setDouble(3, amount); ps.setString(4, date);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void loadExpenses() {
        data.clear();
        try (Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT * FROM expenses");
            while (rs.next()) {
                data.add(new Expense(
                        rs.getString("category"),
                        rs.getString("description"),
                        rs.getDouble("amount"),
                        rs.getString("date")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void updatePieChart() {
        try (Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(
                "SELECT category, SUM(amount) as total FROM expenses GROUP BY category");
            ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();
            while (rs.next()) {
                chartData.add(new PieChart.Data(rs.getString("category"), rs.getDouble("total")));
            }
            pieChart.setData(chartData);
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
