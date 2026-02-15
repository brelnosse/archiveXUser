module archiveXuser {
	requires javafx.controls;
	requires java.sql;
	opens controller to javafx.fxml;
	requires javafx.fxml;	
	exports controller to javafx.fxml;
	opens model to javafx.graphics, javafx.fxml, javafx.base;
}
