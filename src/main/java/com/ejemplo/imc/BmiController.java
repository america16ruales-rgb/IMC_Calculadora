package com.ejemplo.imc;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Controlador de la vista {@code bmi_calculator.fxml}.
 *
 * <p>Contiene toda la lógica de validación, conversión de unidades y cálculo del IMC.
 * La interfaz no tiene estilos en línea: la apariencia se define en {@code /css/styles.css}.</p>
 */
public class BmiController {

    private static final String INPUT_ERROR_STYLE = "input-error";

    private static final String[] CARD_STATUS_STYLES = {
            "status-underweight", "status-normal", "status-overweight", "status-obese"
    };

    private static final String[] BADGE_STATUS_STYLES = {
            "badge-underweight", "badge-normal", "badge-overweight", "badge-obese"
    };

    private static final BigDecimal UNDERWEIGHT_LIMIT = new BigDecimal("18.5");
    private static final BigDecimal NORMAL_LIMIT = new BigDecimal("25.0");
    private static final BigDecimal OVERWEIGHT_LIMIT = new BigDecimal("30.0");

    @FXML
    private ScrollPane scrollRoot;

    @FXML
    private StackPane pageContainer;

    @FXML
    private TextField weightField;

    @FXML
    private TextField heightField;

    @FXML
    private ComboBox<HeightUnit> heightUnitCombo;

    @FXML
    private Label errorLabel;

    @FXML
    private VBox resultCard;

    @FXML
    private Label resultValueLabel;

    @FXML
    private Label categoryLabel;

    @FXML
    private Label recommendationLabel;

    @FXML
    private void initialize() {
        heightUnitCombo.getItems().setAll(HeightUnit.values());
        heightUnitCombo.setValue(HeightUnit.METERS);
        updateHeightPrompt(HeightUnit.METERS);

        // Mantiene la tarjeta centrada verticalmente y permite desplazarse si la ventana es baja.
        scrollRoot.viewportBoundsProperty().addListener((observable, oldBounds, newBounds) -> {
            if (newBounds != null) {
                pageContainer.setMinHeight(newBounds.getHeight());
            }
        });

        weightField.textProperty().addListener((observable, oldValue, newValue) -> resetFeedback());
        heightField.textProperty().addListener((observable, oldValue, newValue) -> resetFeedback());
        heightUnitCombo.valueProperty().addListener((observable, oldValue, newValue) -> {
            updateHeightPrompt(newValue);
            resetFeedback();
        });

        hideError();
        hideResult();
    }

    @FXML
    private void handleCalculate(ActionEvent event) {
        calculate();
    }

    @FXML
    private void handleClear(ActionEvent event) {
        weightField.clear();
        heightField.clear();
        heightUnitCombo.setValue(HeightUnit.METERS);

        clearFieldError(weightField);
        clearFieldError(heightField);
        hideError();
        hideResult();

        weightField.requestFocus();
    }

    private void calculate() {
        hideError();
        hideResult();
        clearFieldError(weightField);
        clearFieldError(heightField);

        String weightText = weightField.getText();
        String heightText = heightField.getText();

        boolean weightMissing = isBlank(weightText);
        boolean heightMissing = isBlank(heightText);

        if (weightMissing || heightMissing) {
            if (weightMissing) {
                addFieldError(weightField);
            }
            if (heightMissing) {
                addFieldError(heightField);
            }
            showError(errorMessageForMissingFields(weightMissing, heightMissing));
            focusFirstInvalidField();
            return;
        }

        BigDecimal weight = parseDecimal(weightText);
        if (weight == null) {
            showFieldError(weightField, "El peso debe ser un número válido. Ejemplo: 72.5.");
            return;
        }
        if (weight.signum() <= 0) {
            showFieldError(weightField, "El peso debe ser mayor que cero.");
            return;
        }

        BigDecimal height = parseDecimal(heightText);
        if (height == null) {
            showFieldError(heightField, "La estatura debe ser un número válido. Ejemplo: 1.75 m o 175 cm.");
            return;
        }
        if (height.signum() <= 0) {
            showFieldError(heightField, "La estatura debe ser mayor que cero.");
            return;
        }

        BigDecimal heightMeters = toMeters(height, heightUnitCombo.getValue());
        BigDecimal heightSquared = heightMeters.multiply(heightMeters);
        BigDecimal bmi = weight.divide(heightSquared, 2, RoundingMode.HALF_UP);

        displayResult(bmi, BmiCategory.forBmi(bmi));
    }

    private void displayResult(BigDecimal bmi, BmiCategory category) {
        resultValueLabel.setText(bmi.toPlainString().replace('.', ','));
        categoryLabel.setText(category.label);

        resultCard.getStyleClass().removeAll(CARD_STATUS_STYLES);
        resultCard.getStyleClass().add(category.cardStyleClass);

        categoryLabel.getStyleClass().removeAll(BADGE_STATUS_STYLES);
        categoryLabel.getStyleClass().add(category.badgeStyleClass);

        recommendationLabel.setText(category.recommendation);

        resultCard.setManaged(true);
        resultCard.setVisible(true);
    }

    private void hideResult() {
        resultCard.setVisible(false);
        resultCard.setManaged(false);
    }

    private void showFieldError(TextField field, String message) {
        addFieldError(field);
        showError(message);
        field.requestFocus();
        field.selectAll();
    }

    private void addFieldError(TextField field) {
        if (!field.getStyleClass().contains(INPUT_ERROR_STYLE)) {
            field.getStyleClass().add(INPUT_ERROR_STYLE);
        }
    }

    private void clearFieldError(TextField field) {
        field.getStyleClass().remove(INPUT_ERROR_STYLE);
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setManaged(true);
        errorLabel.setVisible(true);
    }

    private void hideError() {
        errorLabel.setText("");
        errorLabel.setManaged(false);
        errorLabel.setVisible(false);
    }

    private void focusFirstInvalidField() {
        if (weightField.getStyleClass().contains(INPUT_ERROR_STYLE)) {
            weightField.requestFocus();
            weightField.selectAll();
        } else if (heightField.getStyleClass().contains(INPUT_ERROR_STYLE)) {
            heightField.requestFocus();
            heightField.selectAll();
        }
    }

    private void resetFeedback() {
        clearFieldError(weightField);
        clearFieldError(heightField);
        hideError();
        hideResult();
    }

    private void updateHeightPrompt(HeightUnit unit) {
        heightField.setPromptText(unit == HeightUnit.CENTIMETERS ? "Ej. 175" : "Ej. 1.75");
    }

    private BigDecimal toMeters(BigDecimal height, HeightUnit unit) {
        return unit == HeightUnit.CENTIMETERS ? height.movePointLeft(2) : height;
    }

    private BigDecimal parseDecimal(String raw) {
        if (raw == null) {
            return null;
        }

        String normalized = raw.trim().replace(',', '.');
        if (normalized.isEmpty()) {
            return null;
        }

        try {
            return new BigDecimal(normalized);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String errorMessageForMissingFields(boolean weightMissing, boolean heightMissing) {
        if (weightMissing && heightMissing) {
            return "Completa el peso y la estatura para calcular tu IMC.";
        }
        if (weightMissing) {
            return "Ingresa tu peso en kilogramos.";
        }
        return "Ingresa tu estatura.";
    }

    /**
     * Unidad de estatura admitida por la interfaz.
     * La etiqueta es la que muestra el {@link ComboBox}.
     */
    public enum HeightUnit {
        METERS("Metros (m)"),
        CENTIMETERS("Centímetros (cm)");

        private final String label;

        HeightUnit(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    /**
     * Categorías estándar de la OMS para el IMC de adultos.
     */
    private enum BmiCategory {
        UNDERWEIGHT("Bajo peso", "status-underweight", "badge-underweight",
                "Tu IMC está por debajo de 18,5. Procura una alimentación equilibrada y consulta a un profesional de la salud."),
        NORMAL("Peso normal", "status-normal", "badge-normal",
                "Tu IMC está entre 18,5 y 24,9. Mantén una alimentación equilibrada y actividad física regular."),
        OVERWEIGHT("Sobrepeso", "status-overweight", "badge-overweight",
                "Tu IMC está entre 25,0 y 29,9. Pequeños cambios de hábitos pueden ayudarte a mejorar tu salud."),
        OBESE("Obesidad", "status-obese", "badge-obese",
                "Tu IMC es 30,0 o superior. Se recomienda una valoración médica y un plan de salud personalizado.");

        private final String label;
        private final String cardStyleClass;
        private final String badgeStyleClass;
        private final String recommendation;

        BmiCategory(String label, String cardStyleClass, String badgeStyleClass, String recommendation) {
            this.label = label;
            this.cardStyleClass = cardStyleClass;
            this.badgeStyleClass = badgeStyleClass;
            this.recommendation = recommendation;
        }

        private static BmiCategory forBmi(BigDecimal bmi) {
            if (bmi.compareTo(UNDERWEIGHT_LIMIT) < 0) {
                return UNDERWEIGHT;
            }
            if (bmi.compareTo(NORMAL_LIMIT) < 0) {
                return NORMAL;
            }
            if (bmi.compareTo(OVERWEIGHT_LIMIT) < 0) {
                return OVERWEIGHT;
            }
            return OBESE;
        }
    }
}
