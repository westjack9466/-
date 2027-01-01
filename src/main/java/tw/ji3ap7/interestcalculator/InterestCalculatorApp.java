package tw.ji3ap7.interestcalculator;

import java.text.NumberFormat;
import java.util.Locale;
import javafx.application.Application;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class InterestCalculatorApp extends Application {
    private static final NumberFormat MONEY = NumberFormat.getNumberInstance(Locale.US);

    static {
        MONEY.setMinimumFractionDigits(2);
        MONEY.setMaximumFractionDigits(2);
    }

    private final TextField principalField = new TextField("100000");
    private final TextField rateField = new TextField("5");
    private final Slider yearsSlider = new Slider(1, 30, 5);
    private final Label yearsValue = new Label("5 年");
    private final Label totalValue = new Label("—");
    private final Label interestValue = new Label("—");
    private final TableView<YearResult> resultsTable = new TableView<>();
    private final RadioButton simpleMode = new RadioButton("單利");
    private final RadioButton compoundMode = new RadioButton("複利");

    @Override
    public void start(Stage stage) {
        stage.setTitle("年度利息計算器");
        stage.setMinWidth(760);
        stage.setMinHeight(680);

        Label title = new Label("年度利息計算器");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("輸入金額與利率，看看每一年的預期變化");
        subtitle.getStyleClass().add("muted");

        VBox header = new VBox(7, title, subtitle);
        header.setPadding(new Insets(28, 32, 20, 32));

        VBox inputCard = buildInputCard();
        VBox summary = buildSummary();
        VBox tableCard = buildTableCard();

        VBox content = new VBox(16, inputCard, summary, tableCard);
        content.setPadding(new Insets(0, 32, 28, 32));
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(content);
        root.getStyleClass().add("app-background");

        Scene scene = new Scene(root, 900, 850);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setScene(scene);
        calculate();
        stage.show();
    }

    private VBox buildInputCard() {
        Label sectionTitle = new Label("試算條件");
        sectionTitle.getStyleClass().add("section-title");

        principalField.setPromptText("例如：100000");
        rateField.setPromptText("例如：5");
        principalField.setMaxWidth(Double.MAX_VALUE);
        rateField.setMaxWidth(Double.MAX_VALUE);

        GridPane fields = new GridPane();
        fields.setHgap(18);
        fields.setVgap(8);
        fields.add(fieldBlock("存入金額（元）", principalField), 0, 0);
        fields.add(fieldBlock("年利率（%）", rateField), 1, 0);
        GridPane.setHgrow(principalField, Priority.ALWAYS);
        GridPane.setHgrow(rateField, Priority.ALWAYS);

        Label modeLabel = new Label("計算方式");
        modeLabel.getStyleClass().add("field-label");
        ToggleGroup modeGroup = new ToggleGroup();
        simpleMode.setToggleGroup(modeGroup);
        compoundMode.setToggleGroup(modeGroup);
        compoundMode.setSelected(true);
        HBox modeChoices = new HBox(18, simpleMode, compoundMode);
        modeChoices.setAlignment(Pos.CENTER_LEFT);

        Label yearsLabel = new Label("計算年數");
        yearsLabel.getStyleClass().add("field-label");
        yearsSlider.setShowTickLabels(true);
        yearsSlider.setShowTickMarks(true);
        yearsSlider.setMajorTickUnit(5);
        yearsSlider.setMinorTickCount(4);
        yearsSlider.setSnapToTicks(true);
        yearsSlider.valueProperty().addListener((obs, oldValue, newValue) ->
                yearsValue.setText(Math.round(newValue.doubleValue()) + " 年"));
        HBox sliderLine = new HBox(14, yearsSlider, yearsValue);
        sliderLine.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(yearsSlider, Priority.ALWAYS);
        yearsValue.getStyleClass().add("year-value");

        Button calculateButton = new Button("開始計算");
        calculateButton.getStyleClass().add("primary-button");
        calculateButton.setOnAction(event -> calculate());

        VBox card = new VBox(16,
                sectionTitle,
                fields,
                new VBox(7, modeLabel, modeChoices),
                new VBox(7, yearsLabel, sliderLine),
                calculateButton);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(22));
        return card;
    }

    private VBox fieldBlock(String labelText, TextField field) {
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        return new VBox(7, label, field);
    }

    private VBox buildSummary() {
        VBox totalCard = summaryCard("期末總金額", totalValue, "元");
        VBox interestCard = summaryCard("累計利息", interestValue, "元");
        HBox row = new HBox(16, totalCard, interestCard);
        HBox.setHgrow(totalCard, Priority.ALWAYS);
        HBox.setHgrow(interestCard, Priority.ALWAYS);
        return new VBox(row);
    }

    private VBox summaryCard(String title, Label value, String unit) {
        Label heading = new Label(title);
        heading.getStyleClass().add("muted");
        HBox amountLine = new HBox(7, value, new Label(unit));
        amountLine.setAlignment(Pos.BASELINE_LEFT);
        amountLine.getStyleClass().add("amount-line");
        VBox card = new VBox(8, heading, amountLine);
        card.getStyleClass().add("summary-card");
        card.setPadding(new Insets(18, 22, 18, 22));
        return card;
    }

    private VBox buildTableCard() {
        Label title = new Label("年度預期收益");
        title.getStyleClass().add("section-title");

        TableColumn<YearResult, Number> yearColumn = new TableColumn<>("年度");
        yearColumn.setCellValueFactory(data -> new ReadOnlyIntegerWrapper(data.getValue().year()));
        yearColumn.setCellFactory(column -> new javafx.scene.control.TableCell<>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : "第 " + item.intValue() + " 年");
            }
        });
        yearColumn.setPrefWidth(150);

        TableColumn<YearResult, String> interestColumn = new TableColumn<>("當年利息（元）");
        interestColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(format(data.getValue().interest())));

        TableColumn<YearResult, String> totalColumn = new TableColumn<>("期末總金額（元）");
        totalColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(format(data.getValue().total())));

        resultsTable.getColumns().addAll(yearColumn, interestColumn, totalColumn);
        resultsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        resultsTable.setPlaceholder(new Label("輸入條件後按「開始計算」"));
        VBox.setVgrow(resultsTable, Priority.ALWAYS);

        VBox card = new VBox(14, title, resultsTable);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(22));
        return card;
    }

    private void calculate() {
        try {
            double principal = Double.parseDouble(principalField.getText().trim());
            double ratePercent = Double.parseDouble(rateField.getText().trim());
            int years = (int) Math.round(yearsSlider.getValue());
            if (!Double.isFinite(principal) || principal <= 0 || principal > 1_000_000_000_000d) {
                throw new IllegalArgumentException("存入金額請輸入大於 0 的數字（上限 1 兆）。");
            }
            if (!Double.isFinite(ratePercent) || ratePercent < 0 || ratePercent > 100) {
                throw new IllegalArgumentException("年利率請輸入 0 到 100 之間的數字。");
            }

            double rate = ratePercent / 100.0;
            boolean compound = compoundMode.isSelected();
            java.util.List<YearResult> rows = new java.util.ArrayList<>();
            double previousTotal = principal;
            for (int year = 1; year <= years; year++) {
                double interest = compound ? previousTotal * rate : principal * rate;
                double total = compound ? previousTotal + interest : principal + interest * year;
                rows.add(new YearResult(year, interest, total));
                previousTotal = total;
            }
            YearResult last = rows.get(rows.size() - 1);
            resultsTable.getItems().setAll(rows);
            totalValue.setText(format(last.total()));
            interestValue.setText(format(last.total() - principal));
        } catch (NumberFormatException exception) {
            showError("請在金額與年利率欄位輸入有效數字。");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private static String format(double value) {
        return MONEY.format(Math.round(value * 100.0) / 100.0);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("輸入資料有誤");
        alert.setHeaderText("請檢查輸入內容");
        alert.setContentText(message);
        alert.showAndWait();
    }

    public record YearResult(int year, double interest, double total) {
    }

    public static void main(String[] args) {
        launch(args);
    }
}
