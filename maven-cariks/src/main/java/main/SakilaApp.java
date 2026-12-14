package main;

import java.sql.Connection;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import atlantafx.base.theme.NordDark;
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
	private final TextField limitField = new TextField();


	
	private Button btnSelect = new Button("Atlasīt (SELECT)");
	private Button btnInsert = new Button("Pievienot (INSERT)");
	private Button btnUpdate = new Button("Atjaunināt (UPDATE)");
	private Button btnDelete = new Button("Dzēst (DELETE)");
	
	
	@Override
	public void start(Stage stage) {
		Application.setUserAgentStylesheet(
				new NordDark().getUserAgentStylesheet());
		
		/* PrimerDark(), Dracula()*/
		try {
			con = DatabaseConnection.getConnection();
			
		} catch (Exception e) {
			showAlert("Savienojuma kļūda: ", e.getMessage());
			return;
		}
		
		tableSelector.getItems().setAll("actor", "category", "film_text", "payment");


		
		btnSelect.setOnAction(e -> loadData());
		btnInsert.setOnAction(e -> showInsertUpdateDialog(false));
		btnUpdate.setOnAction(e -> showInsertUpdateDialog(true));
		btnDelete.setOnAction(e -> performDelete());
		
		tableSelector.valueProperty().addListener((obs, oldTable, newTable) -> {
			table.getSelectionModel().clearSelection();
			table.getItems().clear();
			table.getColumns().clear();
			currentColumns = List.of();
			
			filterColumn.setValue(null);
			filterColumn.getItems().clear();
			filterText.clear();
			
			sortColumn.setValue(null);
			sortColumn.getItems().clear();
			
			loadData();
		});
		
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
	
		topBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
		topBox.setPadding(new Insets(15));
		
		HBox bottomBox = 
				new HBox(10, btnInsert, btnUpdate, btnDelete);
		
		VBox root = new VBox(15, topBox, table, bottomBox); 
		stage.setScene(new Scene(root, 1200, 600));
		stage.setTitle("Sakila app!~");
		stage.getIcons().add(
		new Image(getClass().getResourceAsStream("/logo.png")));
		stage.show();
		
		tableSelector.getSelectionModel().selectFirst();
		
		
	}
	
	private void loadData() {
		String selectedTable = tableSelector.getValue();
		if(selectedTable == null)
			return;
		Integer limit = null;
		String text = limitField.getText().strip();
		
		if(!text.isEmpty()) {
			try {
				limit = Integer.parseInt(text);
				if(limit <= 0) {
					throw new NumberFormatException();
				}
			}catch (NumberFormatException e) {
				showAlert("Ievades kļūda", "Limitam jābūt pozitīvam skaitlim !~");
				return;
			}
		}
		String filter = filterText.getText().strip();
		if(!filter.isEmpty() && filterColumn.getValue() == null) {
			showAlert("Ievades kļūda", "Izvēleties filtra kolonnu.");
			return;
		}
		
		try {
			List<String> columns = SelectOperation.populateTable(
					con, selectedTable, table, filterColumn.getValue(), 
					filter, sortColumn.getValue(), "DESC".equals(sortDirection.getValue()), limit);
			if(!columns.equals(currentColumns)) {
				currentColumns = columns;
				filterColumn.getItems().setAll(columns);
				sortColumn.getItems().setAll(columns);
			}
		} catch (java.sql.SQLException e) {
			showAlert("Kļūda atlasot datus!", e.getMessage());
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
			return;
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
					String value = textFields.get(i).getText().strip();
					boolean optional = col.equals("description") || col.equals("rental_id");
					
					if(value.isEmpty() && !optional) {
						showAlert("Ievades kļūda", "Lauks " + col + " ir obligāts!");
						event.consume();
						return;
					}
					
					
					int maxSymb = switch(col) {
					case "first_name", "last_name" -> 45; //actor
					case "name" -> 25; //category
					case "title" -> 255; //film_text
					default -> 0;
					};
					
					if(maxSymb > 0 && value.codePointCount(0, value.length()) > maxSymb) {
						showAlert("Ievades kļūda", "Laukā "+col+" nedrīkst ievadīt vairāk par "+maxSymb+" simboliem!~");
						event.consume();
						return;
					}
					
					if(col.endsWith("_id") && !value.isEmpty()) {
						try {
							if(Integer.parseInt(value) <= 0 ) {
								throw new NumberFormatException();
							}
						} catch(NumberFormatException e) {
							showAlert("Ievades kļūda", "Laukā "+col+" jābūt pozitīvs vesels skaitlis!~");
							event.consume();
							return;
						}
					
					}
					
					
					
					if(col.equals("amount")) {
						value = value.replace(',', '.');
						
						if (!value.matches("[0-9]{1,3}(\\.[0-9]{1,2})?")) {
							showAlert("Ievades kļūda", "Summai jābūt no 0 līdz 999.99 !~");
							event.consume();
							return;
						}
					}
					if(col.equals("payment_date")) {
						try {
							LocalDateTime date = LocalDateTime.parse(value.replace(' ', 'T')); 
							value = Timestamp.valueOf(date).toString();
						}catch(DateTimeParseException e) {
							showAlert("Ievades kļūda", "Ievadiet derīgu datumu formātu (YYYY-MM-DD HH:MM:SS");
							event.consume();
							return;
						}
					}
					values.add(value.isEmpty() ? null : value);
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
		if(tableName == null)
			return;
		
		ObservableList<String> row = 
				table.getSelectionModel().getSelectedItem();
		if(row == null) {
			showAlert("Informācija", "Vispirms izvēleties ierakstu !~");
			return;
		}
		String key = switch(tableName) {
		case "actor" -> "actor_id";
		case "category" -> "category_id";
		case "film_text" -> "film_id";
		case "payment" -> "payment_id";
		default -> throw new IllegalArgumentException();
		};
		String id = row.get(currentColumns.indexOf(key));
		
		Alert conf = new Alert(Alert.AlertType.CONFIRMATION,
				"Dzēst ierakstu ar ID = " + id + " ?~",
				ButtonType.OK, ButtonType.CANCEL);
		if(conf.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
			return;
		}
		
		try {
			int deleted = DeleteOperation.deleteRecord(con, tableName, key, id);
			if(deleted == 0) {
				showAlert("Informācija", "Ieraksts vairs nav atrodams !~");
			}else {
				showAlert("Informācija", "Ieraksts tika dzēsts !~");
			}
			loadData();
		} catch (java.sql.SQLException e) {
			showAlert("Dzēšanas kļūda", e.getMessage());
		}
	}

	public static void main(String[] args) {
		launch(args);
	}
}
