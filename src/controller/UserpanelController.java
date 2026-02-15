package controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ResourceBundle;

import javafx.application.HostServices;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Connexion;
import model.Document;

public class UserpanelController implements Initializable {
    @FXML
    private ComboBox<String> depCom;

    @FXML
    private ComboBox<String> filCom;
    @FXML
    private CheckBox filtre;
    
    @FXML
    private CheckBox  ignore;
    
    @FXML
    private Button refreshbtn;
    
    @FXML
    private TableColumn<Document, String> nomEtCol;

    @FXML
    private TableColumn<Document, String> nomEnCol;
    
    @FXML
    private TableColumn<Document, Button> docCol;
    
    @FXML
    private TableColumn<Document, String> typeCol;
    
    @FXML
    private TableColumn<Document, String> sujCol;   
    
    @FXML
    private TableColumn<Document, Button> domCol;
    
    @FXML
    private TableColumn<Document, String> depCol;
    
    @FXML
    private TableColumn<Document, String> filCol;   
    
    @FXML
    private TableColumn<Document, String> date_aCol;

    @FXML
    private TableColumn<Document, Button> editCol;
    
    @FXML
    private TextField searchbar;
    
    @FXML
    private TableView<Document> gestTable;
    
    @FXML
    private ComboBox<String> typeCom;
    
    private HostServices hostServices;

    // Méthode pour définir HostServices (à appeler depuis votre contrôleur principal)
    public void setHostServices(HostServices hostServices) {
        this.hostServices = hostServices;
    }
    
    public void ouvrirPDF(File file) {
        if (hostServices != null) {
            hostServices.showDocument(file.getAbsolutePath());
        }else {
        	showError("erreur", "Une erreur inattendu est survenue");
        } 
    }
    ObservableList<Document> docList = FXCollections.observableArrayList();
	ObservableList<String> depList = FXCollections.observableArrayList();
	ObservableList<String> filList = FXCollections.observableArrayList();
	ObservableList<String> typeList = FXCollections.observableArrayList();
	
    Connection con = null;
    Statement st = null;
    PreparedStatement preparedStatement = null;
    ResultSet r = null;
    ResultSet rt = null;
    
    @FXML
    void refreshTable(String ql) throws SQLException {
    	docList.clear();

    	preparedStatement = con.prepareStatement(ql);
    	rt = preparedStatement.executeQuery();
    	
    	while(rt.next()) {
    		docList.add(new Document(rt.getInt("id"), rt.getString("nomEtu"), rt.getString("nomEn"), rt.getString("file"), rt.getString("dept"), rt.getString("filiere"), rt.getString("sujet"), rt.getString("domaine"), rt.getString("type"), 5, rt.getString("date_s"),""));
    		gestTable.setItems(docList);
    	}
    }
    
    @FXML
    void launchSearch(ActionEvent event) throws SQLException {
    	String searchVal = searchbar.getText().trim().toLowerCase();
    	
    	if(!searchVal.isEmpty()) {
        	String qs = "SELECT * FROM document WHERE nomEtu LIKE '%"+searchVal+"%' OR nomEn LIKE '%"+searchVal+"%' OR sujet LIKE '%"+searchVal+"%' OR domaine LIKE '%"+searchVal+"%'";
        	refreshTable(qs);
    	}
    }
    public void downloadFile(String fileName, int fileid) throws SQLException {
        try {
            // Créer le répertoire de téléchargement s'il n'existe pas
            File downloadDir = new File("/home/brel/Téléchargements");
            if (!downloadDir.exists()) {
                downloadDir.mkdir();
            }

            // Obtenir le fichier source depuis le package upload
            InputStream inputStream = getClass().getResourceAsStream("/upload/" + fileName);
            if (inputStream == null) {
            	 showError("Erreur", "Fichier non trouvé: " + fileName);
                return;
            }

            // Créer le fichier de destination
            File destFile = new File("/home/brel/Téléchargements/" + fileName);

            // Copier le fichier
            try (FileOutputStream outputStream = new FileOutputStream(destFile)) {
                byte[] buffer = new byte[1024];
                int length;
                while ((length = inputStream.read(buffer)) > 0) {
                    outputStream.write(buffer, 0, length);
                }
            }

            inputStream.close();

            con = (new Connexion()).connect();
            preparedStatement = con.prepareStatement("INSERT INTO telechargement(id_file, date_a) Values(?,CURRENT_DATE)");
            preparedStatement.setInt(1, fileid);
            preparedStatement.executeUpdate();
            showSuccess("téléchargement reussi", "Fichier téléchargé dans le repertoire /téléchargement/"+fileName);
        } catch (IOException e) {
            showError("Téléchargement reussi", "Une erreur inconnu est survenue lors du téléchargement");
        }
    }

	@Override
	public void initialize(URL arg0, ResourceBundle arg1) {
		try {
			loadData();
			depList.add("3IAC");
			depCom.setValue("3IAC");
			depCom.setItems(depList);
			
			filList.add("GL");
			filList.add("PREPA 3IL");
			filList.add("RSI");
			filList.add("CSI");
			filCom.setItems(filList);
			filCom.setValue("GL");
			
			typeCom.setValue("PROJET TUTOREE");
			typeList.add("PROJET TUTOREE");
			typeList.add("RAPPORT DE STAGE");
			typeList.add("MEMOIRE");
			typeCom.setItems(typeList);
				
		    depCom.setOnAction(e -> {
				try {
					refreshTable("SELECT * FROM document WHERE dep = '"+depCom.getValue()+"'");
			    	for(Document item: gestTable.getItems()) {
			    		editCol.getCellObservableValue(item).getValue().setOnAction(ev -> {
			    			try {
								st = con.createStatement();
				    			r = st.executeQuery("SELECT file FROM document WHERE id="+Integer.parseInt(((Button)e.getSource()).getId()));
				    			
				    			while(r.next()) {
				    				String fileName = r.getString("file").split("/")[r.getString("file").split("/").length-1];
					   				downloadFile(fileName.trim(), Integer.parseInt(((Button)ev.getSource()).getId()));
				    			}
							} catch (SQLException e1) {
								e1.printStackTrace();
							}
			    		});
			    		docCol.getCellObservableValue(item).getValue().setOnAction(ev -> {
			    			ouvrirPDF(new File(((Button)e.getSource()).getText()));
			    		});
			    	}
				} catch (SQLException e1) {
					e1.printStackTrace();
				}
			});
		    filCom.setOnAction(e -> {
				try {
					refreshTable("SELECT * FROM document WHERE filiere = '"+filCom.getValue()+"'");
				} catch (SQLException e1) {
					e1.printStackTrace();
				}	    	
		    });
		    typeCom.setOnAction(e -> {
				try {
					refreshTable("SELECT * FROM document WHERE type = '"+typeCom.getValue()+"'");
				} catch (SQLException e1) {
					e1.printStackTrace();
				}	 	    	
		    });
			refreshbtn.setOnAction(e-> {
				try {
					refreshTable("SELECT * FROM document");
			    	for(Document item: gestTable.getItems()) {
			    		editCol.getCellObservableValue(item).getValue().setOnAction(ev -> {
//			    			try {
//								st = con.createStatement();
//				    			r = st.executeQuery("SELECT file FROM document WHERE id="+Integer.parseInt(((Button)e.getSource()).getId()));
				    			
//				    			while(r.next()) {
//				    				String fileName = r.getString("file").split("/")[r.getString("file").split("/").length-1];
//					   				downloadFile(fileName.trim(), Integer.parseInt(((Button)ev.getSource()).getId()));
//					   				
//				    			}
			    			System.out.println(((Button)ev.getSource()).getId());
//							} catch (SQLException e1) {
//								e1.printStackTrace();
//							}
			    		});
			    		docCol.getCellObservableValue(item).getValue().setOnAction(ef -> {
			    			ouvrirPDF(new File(((Button)ef.getSource()).getText()));
			    		});
			    	}
				} catch (SQLException e1) {
					e1.printStackTrace();
				}
			});				 
		} catch (SQLException e) {
			e.printStackTrace();
		}	
	}
	
	@FXML
	public void loadData() throws SQLException {
		ignore.setSelected(true);
		con = (new Connexion()).connect();
		refreshTable("SELECT * FROM document");
		nomEtCol.setCellValueFactory(new PropertyValueFactory<>("nomEt"));
		nomEnCol.setCellValueFactory(new PropertyValueFactory<>("nomEn"));
		docCol.setCellValueFactory(new PropertyValueFactory<>("doc"));
		filCol.setCellValueFactory(new PropertyValueFactory<>("fil"));		
		depCol.setCellValueFactory(new PropertyValueFactory<>("dep"));
		sujCol.setCellValueFactory(new PropertyValueFactory<>("suj"));
		domCol.setCellValueFactory(new PropertyValueFactory<>("dom"));
		typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
		date_aCol.setCellValueFactory(new PropertyValueFactory<>("date"));
		editCol.setCellValueFactory(new PropertyValueFactory<>("viewbtn"));
		nomEtCol.setStyle("-fx-alignment: CENTER");
		nomEnCol.setStyle("-fx-alignment: CENTER");
		filCol.setStyle("-fx-alignment: CENTER");   
		docCol.setStyle("-fx-alignment: CENTER");   
    	depCol.setStyle("-fx-alignment: CENTER");
    	sujCol.setStyle("-fx-alignment: CENTER");
    	domCol.setStyle("-fx-alignment: CENTER");
    	typeCol.setStyle("-fx-alignment: CENTER");    
    	editCol.setStyle("-fx-alignment: CENTER");  
    	
    	for(Document item: gestTable.getItems()) {
    		editCol.getCellObservableValue(item).getValue().setOnAction(e -> {
    			try {
					st = con.createStatement();
	    			r = st.executeQuery("SELECT file FROM document WHERE id="+Integer.parseInt(((Button)e.getSource()).getId()));
	    			
	    			while(r.next()) {
	    				String fileName = r.getString("file").split("/")[r.getString("file").split("/").length-1];
		   				downloadFile(fileName.trim(), Integer.parseInt(((Button)e.getSource()).getId()));
	    			}
				} catch (SQLException e1) {
					e1.printStackTrace();
				}
    		});
    		docCol.getCellObservableValue(item).getValue().setOnAction(e -> {
    			ouvrirPDF(new File(((Button)e.getSource()).getText()));
    		});
    	}
    	filtre.setOnAction(e -> {
	    	if(filtre.isSelected()) {
	    		if(ignore.isSelected()) {
	        		if(depCom.getValue() == null && filCom.getValue() != null && typeCom.getValue() != null) {
	        			try {
							refreshTable("SELECT * FROM document WHERE type = '"+typeCom.getValue()+"' and filiere = '"+filCom.getValue()+"'");
						} catch (SQLException e1) {
							e1.printStackTrace();
						}
	        		}else if(depCom.getValue() != null && filCom.getValue() != null && typeCom.getValue() == null) 		{
	        			try {
							refreshTable("SELECT * FROM document WHERE type = '"+typeCom.getValue()+"' and dept = '"+depCom.getValue()+"'");
						} catch (SQLException e1) {
							e1.printStackTrace();
						}       			
	        		}else if(depCom.getValue() != null && filCom.getValue() != null && typeCom.getValue() == null) 		{
	        			try {
							refreshTable("SELECT * FROM document WHERE filiere = '"+filCom.getValue()+"' and dept = '"+depCom.getValue()+"'");
						} catch (SQLException e1) {
							e1.printStackTrace();
						}       			
	        		}else if(depCom.getValue() == null && filCom.getValue() == null && typeCom.getValue() == null) 		{
	        			try {
							refreshTable("SELECT * FROM document WHERE  type = '"+typeCom.getValue()+"' and dept = '"+depCom.getValue()+"' and filiere = '"+filCom.getValue()+"'");
						} catch (SQLException e1) {
							e1.printStackTrace();
						}       			
	        		}
	    		}else {
	    			try {
						refreshTable("SELECT * FROM document WHERE type = '"+typeCom.getValue()+"' and filiere = '"+filCom.getValue()+"'");
					} catch (SQLException e1) {
						e1.printStackTrace();
					}   			
	    		} 		
	    	}
    	});
	}
	@FXML
	public void showError(String q, String r) {
		Alert alert = new Alert(Alert.AlertType.ERROR);
		alert.setTitle(q);
		alert.setHeaderText(r);
		alert.showAndWait();
	}
	@FXML
	public void showSuccess(String q, String r) {
		Alert alert = new Alert(Alert.AlertType.INFORMATION);
		alert.setTitle(q);
		alert.setHeaderText(r);
		alert.showAndWait();
	}

}
