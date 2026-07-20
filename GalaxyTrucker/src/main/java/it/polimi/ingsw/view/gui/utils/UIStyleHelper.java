package it.polimi.ingsw.view.gui.utils;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.animation.FadeTransition;
import javafx.util.Duration;
import java.util.concurrent.atomic.AtomicInteger;

public class UIStyleHelper {
    
    // CSS style constants
    private static final String PANEL_STYLE = 
        "-fx-background-color: linear-gradient(to bottom, #e8f5e8, #f5f5f5); " +
        "-fx-border-color: #4caf50; -fx-border-width: 2; " +
        "-fx-border-radius: 10; -fx-background-radius: 10; " +
        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 8, 0, 0, 2);";
    
    private static final String TITLE_STYLE = 
        "-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #2e7d32;";
    
    private static final String VALUE_LABEL_STYLE = 
        "-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #1976d2; " +
        "-fx-background-color: #e3f2fd; -fx-padding: 8; -fx-background-radius: 6;";
    
    private static final String CONFIRM_BUTTON_STYLE = 
        "-fx-background-color: linear-gradient(to bottom, #4caf50, #45a049); " +
        "-fx-text-fill: white; -fx-font-weight: bold; " +
        "-fx-border-radius: 6; -fx-background-radius: 6; -fx-cursor: hand;";
    
    private static final String CANCEL_BUTTON_STYLE = 
        "-fx-background-color: linear-gradient(to bottom, #f44336, #e53935); " +
        "-fx-text-fill: white; -fx-font-weight: bold; " +
        "-fx-border-radius: 6; -fx-background-radius: 6; -fx-cursor: hand;";

    /**
     * Create graphical selector container
     */
    public static VBox createSelectorContainer(String title) {
        VBox container = new VBox(20);
        container.setPadding(new Insets(15));
        container.setStyle(PANEL_STYLE);
        
        Label titleLabel = new Label("🎯 " + title);
        titleLabel.setStyle(TITLE_STYLE);
        
        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: #4caf50;");
        
        container.getChildren().addAll(titleLabel, separator);
        return container;
    }
    
    /**
     * Create message display area
     */
    public static VBox createMessageBox(String message) {
        VBox messageBox = new VBox(5);
        String[] lines = message.split("\n");
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                Label lineLabel = new Label(line);
                lineLabel.setWrapText(true);
                lineLabel.setMaxWidth(180);
                lineLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #333333;");
                messageBox.getChildren().add(lineLabel);
            }
        }
        return messageBox;
    }
    
    /**
     * Create current value display label
     */
    public static Label createValueLabel() {
        Label valueLabel = new Label("Current: 0");
        valueLabel.setStyle(VALUE_LABEL_STYLE);
        valueLabel.setAlignment(Pos.CENTER);
        valueLabel.setPrefWidth(160);
        return valueLabel;
    }
    
    /**
     * Create Yes/No value display label
     */
    public static Label createYesNoValueLabel() {
        Label valueLabel = new Label("Current: No");
        valueLabel.setStyle(VALUE_LABEL_STYLE);
        valueLabel.setAlignment(Pos.CENTER);
        valueLabel.setPrefWidth(160);
        return valueLabel;
    }
    
    /**
     * Create control buttons area
     */
    public static HBox createControlButtons(Runnable onConfirm, Runnable onCancel) {
        HBox buttonBox = new HBox(8);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button confirmButton = new Button("✓ Confirm");
        confirmButton.setPrefSize(70, 30);
        confirmButton.setStyle(CONFIRM_BUTTON_STYLE);
        confirmButton.setOnAction(e -> onConfirm.run());
        
        Button cancelButton = new Button("✗ Cancel");
        cancelButton.setPrefSize(70, 30);
        cancelButton.setStyle(CANCEL_BUTTON_STYLE);
        cancelButton.setOnAction(e -> onCancel.run());
        
        buttonBox.getChildren().addAll(confirmButton, cancelButton);
        return buttonBox;
    }
    
    /**
     * Create confirm-only button
     */
    public static HBox createConfirmOnlyButton(Runnable onConfirm) {
        HBox buttonBox = new HBox(8);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button confirmButton = new Button("✓ Confirm");
        confirmButton.setPrefSize(100, 30);
        confirmButton.setStyle(CONFIRM_BUTTON_STYLE);
        confirmButton.setOnAction(e -> onConfirm.run());
        
        buttonBox.getChildren().add(confirmButton);
        return buttonBox;
    }
    
    /**
     * Create Yes/No selector buttons
     */
    public static HBox createYesNoSelector(AtomicInteger currentValue, Label valueLabel) {
        HBox selectorBox = new HBox(10);
        selectorBox.setAlignment(Pos.CENTER);
        
        Button noButton = new Button("No");
        noButton.setPrefSize(60, 35);
        
        Button yesButton = new Button("Yes");
        yesButton.setPrefSize(60, 35);
        
        // Initially select "No" (0)
        updateButtonStyle(noButton, true);
        updateButtonStyle(yesButton, false);
        
        noButton.setOnAction(e -> {
            currentValue.set(0);
            valueLabel.setText("Current: No");
            updateButtonStyle(noButton, true);
            updateButtonStyle(yesButton, false);
        });
        
        yesButton.setOnAction(e -> {
            currentValue.set(1);
            valueLabel.setText("Current: Yes");
            updateButtonStyle(noButton, false);
            updateButtonStyle(yesButton, true);
        });
        
        selectorBox.getChildren().addAll(noButton, yesButton);
        return selectorBox;
    }
    
    /**
     * Create button selector
     */
    public static GridPane createButtonSelector(int maxValue, AtomicInteger currentValue, Label valueLabel) {
        return createButtonSelector(maxValue, currentValue, valueLabel, true);
    }
    
    /**
     * Create button selector with option for numeric display
     */
    public static GridPane createButtonSelector(int maxValue, AtomicInteger currentValue, Label valueLabel, boolean isNumeric) {
        GridPane buttonGrid = new GridPane();
        buttonGrid.setHgap(5);
        buttonGrid.setVgap(5);
        buttonGrid.setAlignment(Pos.CENTER);
        
        int cols = Math.min(maxValue + 1, 4);
        
        for (int i = 0; i <= maxValue; i++) {
            Button valueButton = new Button(String.valueOf(i));
            valueButton.setPrefSize(35, 35);
            
            final int value = i;
            updateButtonStyle(valueButton, value == 0);
            
            valueButton.setOnAction(e -> {
                currentValue.set(value);
                valueLabel.setText("Current: " + value);
                
                for (javafx.scene.Node node : buttonGrid.getChildren()) {
                    if (node instanceof Button btn) {
                        updateButtonStyle(btn, btn.getText().equals(String.valueOf(value)));
                    }
                }
            });
            
            buttonGrid.add(valueButton, i % cols, i / cols);
        }
        
        return buttonGrid;
    }
    
    /**
     * Create slider selector
     */
    public static VBox createSliderSelector(int maxValue, AtomicInteger currentValue, Label valueLabel) {
        VBox container = new VBox(8);
        container.setAlignment(Pos.CENTER);
        
        Slider slider = new Slider(0, maxValue, 0);
        slider.setShowTickLabels(true);
        slider.setShowTickMarks(true);
        slider.setMajorTickUnit(Math.max(1, maxValue / 10));
        slider.setSnapToTicks(false);
        slider.setPrefWidth(160);
        
        HBox adjustBox = new HBox(8);
        adjustBox.setAlignment(Pos.CENTER);
        
        Button minusButton = createAdjustButton("－");
        Button plusButton = createAdjustButton("＋");
        
        slider.valueProperty().addListener((obs, oldVal, newVal) -> {
            int value = newVal.intValue();
            currentValue.set(value);
            valueLabel.setText("Current: " + value);
        });
        
        minusButton.setOnAction(e -> {
            double currentVal = slider.getValue();
            if (currentVal > 0) {
                double newVal = currentVal - 1;
                slider.setValue(newVal);
                currentValue.set((int)newVal);
                valueLabel.setText("Current: " + (int)newVal);
            }
        });
        
        plusButton.setOnAction(e -> {
            double currentVal = slider.getValue();
            if (currentVal < maxValue) {
                double newVal = currentVal + 1;
                slider.setValue(newVal);
                currentValue.set((int)newVal);
                valueLabel.setText("Current: " + (int)newVal);
            }
        });
        
        adjustBox.getChildren().addAll(minusButton, plusButton);
        container.getChildren().addAll(slider, adjustBox);
        return container;
    }

    /**
     * Create slider selector with possibility to refuse
     */
    public static VBox createSliderSelector(int minValue, int maxValue, AtomicInteger currentValue, Label valueLabel) {
        VBox container = new VBox(8);
        container.setAlignment(Pos.CENTER);

        Slider slider = new Slider(minValue, maxValue, 0);
        slider.setShowTickLabels(true);
        slider.setShowTickMarks(true);
        slider.setMajorTickUnit(Math.max(1, maxValue / 10));
        slider.setSnapToTicks(false);
        slider.setPrefWidth(160);

        HBox adjustBox = new HBox(8);
        adjustBox.setAlignment(Pos.CENTER);

        Button minusButton = createAdjustButton("－");
        Button plusButton = createAdjustButton("＋");

        slider.valueProperty().addListener((obs, oldVal, newVal) -> {
            int value = newVal.intValue();
            currentValue.set(value);
            valueLabel.setText("Current: " + value);
        });

        minusButton.setOnAction(e -> {
            double currentVal = slider.getValue();
            if (currentVal > minValue) {
                double newVal = currentVal - 1;
                slider.setValue(newVal);
                currentValue.set((int)newVal);
                valueLabel.setText("Current: " + (int)newVal);
            }
        });

        plusButton.setOnAction(e -> {
            double currentVal = slider.getValue();
            if (currentVal < maxValue) {
                double newVal = currentVal + 1;
                slider.setValue(newVal);
                currentValue.set((int)newVal);
                valueLabel.setText("Current: " + (int)newVal);
            }
        });

        adjustBox.getChildren().addAll(minusButton, plusButton);
        container.getChildren().addAll(slider, adjustBox);
        return container;
    }
    /**
     * Create adjustment button
     */
    private static Button createAdjustButton(String text) {
        Button button = new Button(text);
        button.setPrefSize(30, 25);
        button.setStyle(
            "-fx-background-color: #ff9800; -fx-text-fill: white; " +
            "-fx-font-weight: bold; -fx-border-radius: 4; -fx-background-radius: 4;"
        );
        return button;
    }
    
    /**
     * Update button style
     */
    public static void updateButtonStyle(Button button, boolean selected) {
        if (selected) {
            button.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #2196f3, #1976d2); " +
                "-fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-border-radius: 6; -fx-background-radius: 6; " +
                "-fx-effect: dropshadow(gaussian, rgba(33,150,243,0.4), 4, 0, 0, 1);"
            );
        } else {
            button.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #f5f5f5, #e0e0e0); " +
                "-fx-text-fill: #333333; -fx-border-color: #bdbdbd; " +
                "-fx-border-width: 1; -fx-border-radius: 6; -fx-background-radius: 6; " +
                "-fx-cursor: hand;"
            );
        }
    }
    
    /**
     * Apply fade-in animation
     */
    public static void applyFadeInAnimation(javafx.scene.Node node) {
        node.setOpacity(0);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), node);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }
} 