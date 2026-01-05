package configuracion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

	String urlString;
	String userString;
	String passwordString;
	String driverString;
	
	public ConexionBD(CargarDatosApplication cargarDatosApplication) {
		this.urlString=cargarDatosApplication.get("db.url");
		this.userString=cargarDatosApplication.get("db.user");
		this.passwordString=cargarDatosApplication.get("db.password");
		this.driverString=cargarDatosApplication.get("db.driver");
	}
	 public Connection getConnection() throws SQLException {
		 try {
			 Class.forName(driverString);
			  return DriverManager.getConnection(urlString, userString,passwordString);
		} catch (Exception e) {
			throw new SQLException("No se ha podido establecer la conexion con la bd ",e);
		}
		  
	      
	    }
	
}
