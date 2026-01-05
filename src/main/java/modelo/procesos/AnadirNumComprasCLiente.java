package modelo.procesos;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AnadirNumComprasCLiente {
	
	String anadirColumnaString="ALTER TABLE CLIENTES "
			+ "ADD COLUMN numcompras VARCHAR(100) ";
	
	String consultarNumComprasCliente= "SELECT c.CODCLIENTE,COUNT(co.CODCLIENTE) AS comprasCliente,c.NOMBRE " +
		       "FROM CLIENTES c " +
		       "LEFT JOIN COMPRAS co ON co.CODCLIENTE = c.CODCLIENTE " +
		       "GROUP BY c.CODCLIENTE";

	
	String insertarNumCompraCliente = "UPDATE CLIENTES SET numcompras = ? WHERE CODCLIENTE = ?";
	
	
	
	public void ejecutarAnadirColumnaNumComprasATablaCliente(Connection connection) throws SQLException {
		anadirColumnaNumCompras(connection);
		 
	}
	
	public void ejecutarInsertarDatosDeNumComprasACliente(Connection connection) throws SQLException {
		insertarDatosDeNumComprasACliente(connection);
		 
	}
	
	
	
	private void anadirColumnaNumCompras(Connection connection) throws SQLException {
		
		try {
			java.sql.Statement sentenciaStatement = connection.createStatement();
			
			sentenciaStatement.executeUpdate(anadirColumnaString);
			System.out.println("Columna creada");
		} catch (SQLException e) {
		 
			throw new SQLException("No se pudo añadir la columna : " + e.getMessage());
		}                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            
	}
	
	
	private void insertarDatosDeNumComprasACliente(Connection connection) throws SQLException {
	
		try {
			PreparedStatement insertarStatement = connection.prepareStatement(insertarNumCompraCliente);
			java.sql.Statement consultaStatement= connection.createStatement();
			
			ResultSet resulset=consultaStatement.executeQuery(consultarNumComprasCliente);
			
			while (resulset.next()) {
				insertarStatement.setInt(1, resulset.getInt("comprasCliente"));
				insertarStatement.setInt(2, resulset.getInt("CODCLIENTE"));
				insertarStatement.executeUpdate(); //Importante ponerlo(se me habia olvidado)
				System.out.println("Cliente " + resulset.getString("NOMBRE")+ " actualizado , compras: " + resulset.getInt("comprasCliente"));
			}
			System.out.println("Datos insertados con exito");
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			throw new SQLException("Ha ocurrido un problema añadiendo registros al usuario ",e); 
		}
		
		
		
		
	}

}
