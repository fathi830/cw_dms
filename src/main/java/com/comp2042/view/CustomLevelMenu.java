package com.comp2042.view;

import com.comp2042.model.level.CustomLevel;
import com.comp2042.model.level.PoisonRule;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** The box where the player chooses the settings of the custom level. */
public class CustomLevelMenu extends VBox {

    /** The default speed before user changes it */
    private static final int DEFAULT_SPEED = 10;
    private static final String TEXT_STYLE = "-fx-font-size: 12px;";

    // The order is the same as the texts in the choice box below
    private static final PoisonRule[] POISON_CHOICES = {PoisonRule.NONE, PoisonRule.WITH_OBSTACLES, PoisonRule.ALWAYS};

    private final Spinner<Integer> speedSpinner = new Spinner<>(CustomLevel.MIN_SPEED, CustomLevel.MAX_SPEED, DEFAULT_SPEED);
    private final ChoiceBox<String> poisonChoice = new ChoiceBox<>();
    private final CheckBox blinkingBox = new CheckBox("Blinking obstacles");
    private final CheckBox powerUpBox = new CheckBox("Power-up coins");
    private final CheckBox wrapBox = new CheckBox("Go through walls");

    /**
     * Builds the box with the settings.
     *
     * @param actions what the buttons do
     */
    public CustomLevelMenu(CustomLevelActions actions) {
        setAlignment(Pos.CENTER);
        setSpacing(12);
        setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);   // only as big as its content
        setStyle("-fx-background-color: white; -fx-border-color: #3a3a3a;"
                + " -fx-border-width: 3; -fx-padding: 16;");
        setVisible(false);

        Label title = new Label("CUSTOM LEVEL");
        title.setStyle("-fx-font-size: 18px;");

        speedSpinner.setEditable(false);
        speedSpinner.setPrefWidth(90);

        poisonChoice.getItems().addAll("Never", "When obstacles exist", "Always");
        poisonChoice.getSelectionModel().select(0);

        blinkingBox.setStyle(TEXT_STYLE);
        wrapBox.setStyle(TEXT_STYLE);

        powerUpBox.setStyle(TEXT_STYLE);
        powerUpBox.setSelected(true);                                           // on by default
        poisonChoice.disableProperty().bind(powerUpBox.selectedProperty().not());   // no power-ups, no poison choice

        Button startButton = createButton("Start");
        startButton.setOnAction(event -> actions.onStartCustom(readChoices()));

        Button backButton = createButton("Back");
        backButton.setOnAction(event -> actions.onBack());

        HBox buttons = new HBox(10, startButton, backButton);
        buttons.setAlignment(Pos.CENTER);

        getChildren().addAll(title,
                createRow("Speed", speedSpinner),
                powerUpBox,
                createRow("Poison", poisonChoice),
                blinkingBox,
                wrapBox,
                buttons
        );
    }

    /**
     * Makes the level from what the player chose.
     *
     * @return the level with the chosen settings
     */
    private CustomLevel readChoices() {
        PoisonRule poison = POISON_CHOICES[poisonChoice.getSelectionModel().getSelectedIndex()];
        return new CustomLevel(
                speedSpinner.getValue(),
                poison,
                blinkingBox.isSelected(),
                powerUpBox.isSelected(),
                wrapBox.isSelected()
        );
    }

    /**
     * [private]
     * Makes a row with a text and a control.
     *
     * @param text the text on the left
     * @param control the control on the right
     * @return the row
     */
    private HBox createRow(String text, Region control) {
        Label label = new Label(text);
        label.setStyle(TEXT_STYLE);
        label.setPrefWidth(60);
        HBox row = new HBox(10, label, control);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * [private]
     * Makes a button of the menu size.
     *
     * @param text the text on the button
     * @return the button
     */
    private Button createButton(String text) {
        Button button = new Button(text);
        button.setPrefSize(115, 39);          // same size as the other menu buttons
        return button;
    }
}