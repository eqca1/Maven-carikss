package main;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

import atlantafx.base.theme.Dracula;
import db.DatabaseConnection;
import javafx.application.Application;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import operations.DeleteOperation;
import operations.InsertOperation;
import operations.SelectOperation;
import operations.UpdateOperation;

public class SakilaApp extends Application {
	private Connection con;
	private TableView<ObservableList<String>> table = 
			new TableView<>();
	
	private ComboBox<String> tableSelector 
	= new ComboBox<>();
	
	private List<String> currentColumns = new ArrayList<>();
	private final ComboBox<String> filterColumn = new ComboBox<>();
	private final TextField filterText = new TextField();
	private final ComboBox<String> sortColumn = new ComboBox<>();
	private final ComboBox<String> sortDirection = new ComboBox<>();
	private final TextField limitField = new TextField("100");


	
	private Button btnSelect = new Button("Atlasīt (SELECT)");
	private Button btnInsert = new Button("Pievienot (INSERT)");
	private Button btnUpdate = new Button("Atjaunināt (UPDATE)");
	private Button btnDelete = new Button("Dzēst (DELETE)");
	
	
	@Override
	public void start(Stage stage) {
		Application.setUserAgentStylesheet(
				new Dracula().getUserAgentStylesheet());
		
		/* PrimerDark(), NordDark()*/
		try {
			con = DatabaseConnection.getConnection();
			
		} catch (Exception e) {
			showAlert("Savienojuma kļūda: ", e.getMessage());
			return;
		}
		
		tableSelector.getItems().add("--- Tabulas ---");
		
		tableSelector.getItems().addAll("actor");
		tableSelector.getItems().addAll("category");
		tableSelector.getItems().addAll("film_text");
		tableSelector.getItems().addAll("payment");


		
		btnSelect.setOnAction(e -> loadData());
		btnInsert.setOnAction(e -> showInsertUpdateDialog(false));
		btnUpdate.setOnAction(e -> showInsertUpdateDialog(true));
		btnDelete.setOnAction(e -> performDelete());
		
		tableSelector.getSelectionModel().selectedItemProperty()
		.addListener((obs, oldVal, newVal) -> {
			boolean isSeperator = 
					(newVal == null || newVal.startsWith("---"));
			btnSelect.setDisable(isSeperator);
			btnInsert.setDisable(isSeperator);
			btnUpdate.setDisable(isSeperator);
			btnDelete.setDisable(isSeperator);
		});
		
		tableSelector.getSelectionModel().selectFirst();
		
		filterColumn.setPromptText("Kolonna");
		filterText.setPromptText("Satur");
		sortColumn.setPromptText("Kolonna");
		sortDirection.getItems().setAll("ASC", "DESC");
		sortDirection.setValue("ASC");
		limitField.setPrefColumnCount(5);
		limitField.setPromptText("Bez limita");
		
		HBox topBox = new HBox(8, 
				new Label("Tabula"), tableSelector, 
				new Label("Filtrs"), filterColumn, filterText,
				new Label("Kārtot"), sortColumn, sortDirection,
				new Label("Limits"), limitField, btnSelect);

		topBox.setPadding(new Insets(10));
		
		HBox bottomBox = 
				new HBox(10, btnInsert, btnUpdate, btnDelete);
		
		VBox root = new VBox(10, topBox, table, bottomBox); 
		stage.setScene(new Scene(root, 900, 600));
		stage.setTitle("Sakila app!~");
		stage.getIcons().add(
		new Image(getClass().getResourceAsStream("/icon.png")));
		stage.show();
		loadData();
		
		
	}
	
	private void loadData() {
		String selectedTable = tableSelector.getValue();
		if(selectedTable == null || 
				selectedTable.startsWith("---"))
			return;
		Integer limit = null;
		String text = limitField.getText().strip();
		
		if(!text.isEmpty()) {
			try {
				limit = Integer.parseInt(text);
				if(limit <= 0) {
					throw new NumberFormatException();
				}
			}catch (NumberFormatException ex) {
				showAlert("Ievades kļūda", "Izvēleties filtra kolonnu.");
			}
		}
		String filter = filterText.getText().strip();
		if(!filter.isEmpty() && filterColumn.getValue() == null) {
			showAlert("Ievades kļūda", "Izvēleties filtra kolonnu.");
			return;
		}
		
		try {
			List<String> columns = SelectOperation.populateTable(
					con, tableName, table, filterColumn.getValue(), 
					filter, sortColumn.getValue(), "DESC".equals(sortDirection.getValue()), limit);
			if(!columns.equals(currentColumns)) {
				currentColumns = columns;
				filterColumn.getItems().setAll(columns);
				sortColumn.getItems().setAll(columns);
			}
		} catch (java.sql.SQLException ex) {
			showAlert("Kļūda atlasot datus!", ex.getMessage());
		}
	}
	
	private void showAlert(String title, String msg) {
		Alert alert = new Alert(Alert.AlertType.INFORMATION);
		alert.setTitle(title);
		alert.setHeaderText(null);
		alert.setContentText(msg);
		alert.showAndWait();
	}
	
	private void showInsertUpdateDialog(boolean isUpdate) {
		String tableName = tableSelector.getValue();
		if(tableName == null)
			return;
		

		ObservableList<String> activeRow = isUpdate ? table.getSelectionModel().getSelectedItem() :  null;
		Alert dialog = new Alert(Alert.AlertType.INFORMATION);
		dialog.setTitle(
		isUpdate ? "UPDATE " + tableName : "INSERT " +tableName);
		
		if(isUpdate && activeRow == null) {
			showAlert("Informācija", "Vispirms izvēleties ierakstu.");
		}
		List<String> formColumns = 
				switch(tableName) {
				case "actor" -> isUpdate ? List.of("actor_id", "first_name", "last_name") : List.of("first_name", "last_name");
				case "category" -> isUpdate ? List.of("category_id", "name") : List.of("name");
				case "film_text" -> List.of("film_id", "title", "description");
				case "payment" -> isUpdate ? List.of("payment_id", "amount", "payment_date") : List.of("customer_id", "staff_id", "rental_id", "amount", "payment_date");
				default -> List.of();
				};
		
		dialog.getButtonTypes().setAll(
				ButtonType.OK, ButtonType.CANCEL);
		
		if(isUpdate) {
			dialog.setHeaderText("~Aizpildi laukus, lai atjauninātu:");
			
		} else {
			dialog.setHeaderText("~Aizpildi laukus, lai pievienotu:");
		}
		
		GridPane grid = new GridPane();
		grid.setHgap(10);
		grid.setVgap(10);
		grid.setPadding(new Insets(20));
		
		List<String> activeColumns = new ArrayList<>();
		List<TextField> textFields = new ArrayList<>();
		
		for(int i=0; i<formColumns.size(); i++) {
			String col = formColumns.get(i);
			
			TextField field = new TextField();
			if(isUpdate) {
				field.setText(activeRow.get(currentColumns.indexOf(col)));
				field.setEditable(i != 0);
			}
			
			activeColumns.add(col);
			textFields.add(field);
			grid.addRow(i, new Label(col), field);
		}
		
		dialog.getDialogPane().setContent(grid);
		Button okButton = 
		(Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
		okButton.addEventFilter(ActionEvent.ACTION, event -> {
			try {
				List<String> values = new ArrayList<>();
				
				for(int i=0; i<textFields.size(); i++) {
					String col = activeColumns.get(i);
					String rawValue = textFields.get(i).getText();
					String value = rawValue.strip();
					boolean optional = col.equals("description");
					
					if(value.isEmpty() && !optional) {
						showAlert("Ievades kļūda", "Lauks " + col + " ir obligāts!");
						event.consume();
						return;
					}
				}
				
				if(isUpdate) {
					int rowAffected = UpdateOperation.updateRecord(
							con, tableName, activeColumns, values);
					
					if(rowAffected > 0 ) {
						showAlert("Veiksmīgi", 
								"~Ieraksts tika atjaunināts!");
						loadData();
					
					} else {
						String pkColumn =currentColumns.get(0);
						String pkValue = values.get(0);
						showAlert("Informācija", "~Ieraksts ar " 
						+pkColumn + " = "+pkValue + " netika atrasts!");
						event.consume();
					}
				
				} else { 
					InsertOperation.insertRecord(
							con, tableName, activeColumns, values);
					showAlert("Veiksmīgi!", "~Jauns ieraksts ievietots!");
					loadData();
				}
			} catch(Exception e) {
				showAlert("SQL kļūda", e.getMessage());
				event.consume();	
			}
		});
		dialog.showAndWait();
	}
	
	private void performDelete() {
		String tableName = tableSelector.getValue();
		if(tableName == null || tableName.startsWith("---"))
			return;
		

		
		ObservableList<String> activeRow = 
				table.getSelectionModel().getSelectedItem();
		Alert dialog = new Alert(Alert.AlertType.ERROR);
		dialog.setTitle("DELETE FROM " + tableName);
		
		dialog.getButtonTypes().setAll(ButtonType.OK, ButtonType.CANCEL);
		
		String pkColumn = 
		currentColumns.isEmpty() ? "ID" : currentColumns.get(0);
		dialog.setHeaderText("Ievadi atslēgas vērtību(-as), lai dzēstu:");
		
		GridPane grid = new GridPane();
		grid.setHgap(10);
		grid.setVgap(10);
		grid.setPadding(new Insets(20));
		List<String> pkColumns = new ArrayList<>();
		List<TextField> textFields = new ArrayList<>();
		
		boolean isCompositeKey = 
				tableName.equalsIgnoreCase("countrylanguage") 
				&& currentColumns.size() >= 2;
		pkColumns.add(
				currentColumns.isEmpty() ? "ID" : currentColumns.get(0));
		if(isCompositeKey)
			pkColumns.add(currentColumns.get(1));
		
		for(int i=0; i<pkColumns.size(); i++) {
			String colName = pkColumns.get(i);
			grid.add(new Label(colName+": "), 0, i);
			TextField tf = new TextField();
			if(activeRow != null)
				tf.setText(activeRow.get(i));
			textFields.add(tf);
			grid.add(tf, 1, i);
		}
		
		dialog.getDialogPane().setContent(grid);
		Button okButton = 
		(Button)dialog.getDialogPane().lookupButton(ButtonType.OK);
		okButton.addEventFilter(ActionEvent.ACTION, event -> {
			try {
				List<String> validPkValues = new ArrayList<>();
				for(int i=0; i<pkColumns.size(); i++) {
					String columnName = pkColumns.get(i);
					String rawValue = textFields.get(i).getText();
					if(rawValue.trim().isEmpty())
						throw new IllegalArgumentException(
						"~Atslēgas lauks nedrīkst būt tukšs!");
					validPkValues.add(rawValue.trim());		
				}
				
				int rowsAffected;
				
				if(isCompositeKey) {
					rowsAffected = DeleteOperation.deleteCountryLanguage(
					con, validPkValues.get(0), validPkValues.get(1));
				} else {
					rowsAffected = DeleteOperation.deleteRecord(
					con, tableName, pkColumns.get(0), validPkValues.get(0));
				}
				
				if(rowsAffected > 0) {
					showAlert("Veiksmīgi dzēsts!", 
							"~Ieraksti dzēsti " + rowsAffected);
					loadData();
					
				} else {
					showAlert("Dzēšana nenotika!", 
							"~Norādītais ieraksts netika atrasts!");
					event.consume();
				}
				
			} catch (IllegalArgumentException e) {
				showAlert("Ievades datu kļūda!", e.getMessage());
				event.consume();
			
			}	catch (Exception e) {
				showAlert("SQL kļūda! ", e.getMessage());
				event.consume();
			}
		});
		dialog.showAndWait();
	}

	public static void main(String[] args) {
		launch(args);
	}
}
