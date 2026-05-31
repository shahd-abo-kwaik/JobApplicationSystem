package application;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.Random;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.stage.FileChooser;

public class JobApplicationController {

    @FXML private BorderPane rootPane;

    @FXML private TextField fullNameField;
    @FXML private TextField addressField;
    @FXML private TextField phoneField;

    @FXML private RadioButton singleRadio;
    @FXML private RadioButton marriedRadio;
    @FXML private RadioButton divorcedRadio;

    @FXML private DatePicker birthdatePicker;

    @FXML private ImageView applicantImageView;

    @FXML private ListView<String> availableSkillsList;
    @FXML private ListView<String> selectedSkillsList;

    @FXML private TextArea coverLetterArea;

    @FXML private Slider fontSlider;
    @FXML private ColorPicker backgroundColorPicker;

    private ToggleGroup maritalStatusGroup;
    private File selectedImageFile;

    @FXML
    public void initialize() {

        maritalStatusGroup = new ToggleGroup();
        singleRadio.setToggleGroup(maritalStatusGroup);
        marriedRadio.setToggleGroup(maritalStatusGroup);
        divorcedRadio.setToggleGroup(maritalStatusGroup);

        availableSkillsList.getItems().addAll(
                "Java",
                "JavaFX",
                "SQL",
                "Python",
                "C++",
                "HTML",
                "CSS",
                "JavaScript",
                "Problem Solving",
                "Team Work"
        );

        birthdatePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);

                if (date.isAfter(LocalDate.of(2010, 1, 1))) {
                    setDisable(true);
                    setStyle("-fx-background-color: #ffc0cb;");
                }
            }
        });

        fontSlider.valueProperty().addListener((obs, oldValue, newValue) -> {
            coverLetterArea.setStyle("-fx-font-size: " + newValue.intValue() + "px;");
        });

        backgroundColorPicker.setOnAction(e -> {
            String color = backgroundColorPicker.getValue().toString().replace("0x", "#");
            rootPane.setStyle("-fx-background-color: " + color + ";");
        });
    }

    @FXML
    private void handleUploadImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose Applicant Image");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );

        File file = fileChooser.showOpenDialog(null);

        if (file != null) {
            selectedImageFile = file;
            Image image = new Image(file.toURI().toString());
            applicantImageView.setImage(image);
        }
    }

    @FXML
    private void handleMoveRight() {
        String selectedSkill = availableSkillsList.getSelectionModel().getSelectedItem();

        if (selectedSkill != null) {
            availableSkillsList.getItems().remove(selectedSkill);
            selectedSkillsList.getItems().add(selectedSkill);
        }
    }

    @FXML
    private void handleMoveLeft() {
        String selectedSkill = selectedSkillsList.getSelectionModel().getSelectedItem();

        if (selectedSkill != null) {
            selectedSkillsList.getItems().remove(selectedSkill);
            availableSkillsList.getItems().add(selectedSkill);
        }
    }

    @FXML
    private void handleUploadCoverLetter() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose Cover Letter File");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Text Files", "*.txt")
        );

        File file = fileChooser.showOpenDialog(null);

        if (file != null) {
            try {
                String content = Files.readString(file.toPath());
                coverLetterArea.setText(content);
            } catch (IOException e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Could not read the selected file.");
            }
        }
    }

    @FXML
    private void handleSave() {

        if (!validateData()) {
            return;
        }

        String fullName = fullNameField.getText().trim();
        String safeName = fullName.replaceAll("\\s+", "_");
        int randomNumber = new Random().nextInt(9000) + 1000;

        File file = new File(safeName + "_" + randomNumber + ".txt");

        try (FileWriter writer = new FileWriter(file)) {

            writer.write("Job Application Information\n");
            writer.write("===========================\n\n");

            writer.write("Full Name: " + fullNameField.getText().trim() + "\n");
            writer.write("Address: " + addressField.getText().trim() + "\n");
            writer.write("Phone Number: " + phoneField.getText().trim() + "\n");
            writer.write("Marital Status: " + getSelectedMaritalStatus() + "\n");
            writer.write("Birthdate: " + birthdatePicker.getValue() + "\n");

            writer.write("\nSelected Skills:\n");
            for (String skill : selectedSkillsList.getItems()) {
                writer.write("- " + skill + "\n");
            }

            writer.write("\nImage File: " + selectedImageFile.getAbsolutePath() + "\n");

            writer.write("\nCover Letter:\n");
            writer.write(coverLetterArea.getText());

            showAlert(Alert.AlertType.INFORMATION, "Success", "Applicant data saved successfully.");

        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Could not save applicant data.");
        }
    }

    private boolean validateData() {

        if (fullNameField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Full name is required.");
            return false;
        }

        if (addressField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Address is required.");
            return false;
        }

        if (phoneField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Phone number is required.");
            return false;
        }

        if (!phoneField.getText().trim().matches("[0-9+\\- ]+")) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Phone number contains invalid characters.");
            return false;
        }

        if (maritalStatusGroup.getSelectedToggle() == null) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please select marital status.");
            return false;
        }

        if (birthdatePicker.getValue() == null) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please select birthdate.");
            return false;
        }

        if (birthdatePicker.getValue().isAfter(LocalDate.of(2010, 1, 1))) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Birthdate must not be after January 1, 2010.");
            return false;
        }

        if (selectedSkillsList.getItems().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please select at least one skill.");
            return false;
        }

        if (coverLetterArea.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Cover letter is required.");
            return false;
        }

        if (selectedImageFile == null) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please upload an applicant image.");
            return false;
        }

        return true;
    }

    private String getSelectedMaritalStatus() {
        RadioButton selected = (RadioButton) maritalStatusGroup.getSelectedToggle();
        return selected.getText();
    }

    @FXML
    private void handleExit() {
        System.exit(0);
    }

    @FXML
    private void handleAbout() {
        showAlert(Alert.AlertType.INFORMATION, "About",
                "Application Name: Job Application System\n"
                        + "Purpose: Allows applicants to apply for jobs using a desktop form.\n"
                        + "Developer: Shahd Abo Kwaik");
    }

    @FXML
    private void handleFontArial() {
        rootPane.setStyle(rootPane.getStyle() + "-fx-font-family: Arial;");
    }

    @FXML
    private void handleFontTimes() {
        rootPane.setStyle(rootPane.getStyle() + "-fx-font-family: 'Times New Roman';");
    }

    @FXML
    private void handleFontVerdana() {
        rootPane.setStyle(rootPane.getStyle() + "-fx-font-family: Verdana;");
    }

    @FXML
    private void handleFontSmall() {
        rootPane.setStyle(rootPane.getStyle() + "-fx-font-size: 12px;");
    }

    @FXML
    private void handleFontMedium() {
        rootPane.setStyle(rootPane.getStyle() + "-fx-font-size: 16px;");
    }

    @FXML
    private void handleFontLarge() {
        rootPane.setStyle(rootPane.getStyle() + "-fx-font-size: 20px;");
    }

    @FXML
    private void handleFontNormal() {
        rootPane.setStyle(rootPane.getStyle() + "-fx-font-weight: normal; -fx-font-style: normal;");
    }

    @FXML
    private void handleFontBold() {
        rootPane.setStyle(rootPane.getStyle() + "-fx-font-weight: bold;");
    }

    @FXML
    private void handleFontItalic() {
        rootPane.setStyle(rootPane.getStyle() + "-fx-font-style: italic;");
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}