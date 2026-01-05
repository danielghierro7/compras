package modelo.procesos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InsertarDetalleCompras {
		//Se podria meter todas estas comprobaciones dentro de una funcion que tenga el sql y los tipos
		//Connection connection, String sql, int... valores Y el codigo solo llama y comprueba 
		//Convendria (se que si por codigo pero para ver de donde proviene el error es mas legible) 
		//-----PREGUNTAR A EDUARDO------
	
	
	
	public void ejecutar(Connection connection,int numCompra,int CodProducto,int unidades) throws Exception {
		
		List<String> errores = new ArrayList<>();
		insertarDetalleCompras(connection,numCompra,CodProducto,unidades,errores);
		if (!errores.isEmpty()) {
		    throw new Exception("Se encontraron errores: " + String.join("; ", errores));
		}
	}
	
	private void insertarDetalleCompras(Connection connection,int numCompra,int CodProducto,int unidades,List<String> errores) throws Exception {
		//Se encarga basicamente de hacer una compra y para eso hay que hacer varias cosa
		comprobacionCODProdExiste(CodProducto, connection,errores);
		comprobacionNumCompraExiste(numCompra, connection,errores);
		comprobacionNumComprasYCodProductoNoExisten(connection, numCompra, CodProducto,errores);
		comprobacionUnidadesCompradasMayor0(unidades,errores);
		comprobacionStock(unidades, CodProducto, connection,errores);
		
		String queryInsertarString = "Insert into DETCOMPRAS (NUMCOMPRA,CODPRODUCTO,UNIDADES) VALUES (?,?,?)";
		
		try(PreparedStatement preparedStatement= connection.prepareStatement(queryInsertarString)){
		preparedStatement.setInt(1, numCompra);
		preparedStatement.setInt(2, CodProducto);
		preparedStatement.setInt(3, unidades);
		
		preparedStatement.executeUpdate();
		System.out.println("Se ha ejecutado correctamente");}catch (Exception e) {
			errores.add(e.getMessage());
		}
	}
	
	
	
	
	
	private void comprobacionStock(int unidadesPedidas,int codProducto,Connection connection,List<String> errores) throws SQLException {

	
		int stock;
		String queryString= "Select STOCK from PRODUCTOS WHERE CODPRODUCTO = ?";
		try(PreparedStatement preparedStatement= connection.prepareStatement(queryString);) {
		preparedStatement.setInt(1, codProducto);
		ResultSet resultSet= preparedStatement.executeQuery();
		if (resultSet.next()) {
		    stock = resultSet.getInt("STOCK");
		} else {
		    throw new SQLException("No se encontró el producto");
		}
		if (stock-unidadesPedidas<5) {
			throw new SQLException("Sin Stock");
		}
		}
		catch (SQLException e) {
			// TODO: handle exception
			errores.add("No hay suficiente stock para el producto " + codProducto);

		}
		 
		
		
		
	}
	
	private void comprobacionUnidadesCompradasMayor0(int unidadesCompradadas,List<String> errores) {
		if(unidadesCompradadas<=0) {
			errores.add("Las unidades compradas deben ser mayor que 0");
		}
	}
	
	private void comprobacionNumCompraExiste(int numCompra,Connection connection,List<String> errores) throws SQLException {
	//Al principio le pasaba un ResulSet y se podria hacer recorriendo y con un booleano , ahora uso la convencion de Existence query
	//De la otra forma compruebo en java pero es bueno hacer las comprobaciones en la query o no Eduardo????
	//Tambien se puede con el Select Count()
 
    String queryString = "SELECT 1 FROM COMPRAS WHERE NUMCOMPRA = ?";

    try (PreparedStatement ps = connection.prepareStatement(queryString)) {
        ps.setInt(1, numCompra);
        try (ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) { //si no hay la primera fila del resulSet no existe
                throw new SQLException("No existe la compra con ese numero");
            }
        }
    } catch (SQLException e) {
    	errores.add(e.getMessage());
    }
	}


	private void comprobacionCODProdExiste(int CodProducto,Connection connection,List<String> errores) throws SQLException {
	
    String queryString = "SELECT 1 FROM PRODUCTOS WHERE CODPRODUCTO = ?";

    try (PreparedStatement ps = connection.prepareStatement(queryString)) {
        ps.setInt(1, CodProducto);
        try (ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) { //si no hay la primera fila del resulSet no existe
                throw new SQLException("No existe un producto con ese código");
            }
        }
    } catch (SQLException e) {
    	errores.add(e.getMessage());
    }
}


	private void comprobacionNumComprasYCodProductoNoExisten(Connection connection,int numCompra,int CodProducto,List<String> errores) throws SQLException {
	
	String queryString = "SELECT 1 FROM DETCOMPRAS WHERE NUMCOMPRA = ? and CODPRODUCTO = ?";

    try (PreparedStatement ps = connection.prepareStatement(queryString)) {
        ps.setInt(1, numCompra);
        ps.setInt(2, CodProducto);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) { //si existe uno lanzamos el error
                throw new SQLException("Ya existe un NumCompra con ese Codigo de producto");
            }
        }
    } catch (SQLException e) {
    	errores.add(e.getMessage());
    }
	
    
    
}
	
	
	
}
