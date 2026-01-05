package modelo.procesos;

	import java.sql.Connection;
	import java.sql.PreparedStatement;
	import java.sql.ResultSet;
	import java.sql.SQLException;
	import java.util.List;

public class InsertarDetalleComprasV2CodigoLimpio {

//Esto esta hecho con la version de un solo metodo para verificar
	    public void ejecutar(Connection connection, int numCompra, int codProducto, int unidades) throws Exception {
	        List<String> errores = new java.util.ArrayList<>();
	        insertarDetalleCompras(connection, numCompra, codProducto, unidades, errores);

	        if (!errores.isEmpty()) {
	            throw new Exception("Se encontraron errores: " + String.join("; ", errores));
	        }
	    }

	   
	    private void insertarDetalleCompras(Connection connection, int numCompra, int codProducto, int unidades, List<String> errores) throws Exception {
	        // Verificaciones en un solo metodo
	        verificar(connection, numCompra, codProducto, unidades, errores);

	        String queryInsertar = "INSERT INTO DETCOMPRAS (NUMCOMPRA, CODPRODUCTO, UNIDADES) VALUES (?, ?, ?)";
	        try (PreparedStatement ps = connection.prepareStatement(queryInsertar)) {
	            ps.setInt(1, numCompra);
	            ps.setInt(2, codProducto);
	            ps.setInt(3, unidades);
	            ps.executeUpdate();
	            System.out.println("Se ha ejecutado correctamente");
	        } catch (SQLException e) {
	            errores.add(e.getMessage());
	        }
	    }

	    private void verificar(Connection connection, int numCompra, int codProducto, int unidades, List<String> errores) {
	        try {
	        	
	        	
	        	
	         
	            if (!existe(connection, "PRODUCTOS", "CODPRODUCTO", codProducto)) {
	                errores.add("No existe un producto con ese código");
	            }

	         
	            if (!existe(connection, "COMPRAS", "NUMCOMPRA", numCompra)) {
	                errores.add("No existe la compra con ese número");
	            }

	          
	            if (existeDetalleCompra(connection, numCompra, codProducto)) {
	                errores.add("Ya existe un NumCompra con ese Código de producto");
	            }

	            if (unidades <= 0) {
	                errores.add("Las unidades compradas deben ser mayores que 0");
	            }

	            int stock = obtenerStock(connection, codProducto);
	            if (stock - unidades < 5) {
	                errores.add("No hay suficiente stock para el producto " + codProducto);
	            }

	        } catch (SQLException e) {
	            errores.add(e.getMessage());
	        }
	    }

	    private boolean existe(Connection connection, String tabla, String columna, int valor) throws SQLException {
	        String query = "SELECT 1 FROM " + tabla + " WHERE " + columna + " = ?";
	        try (PreparedStatement ps = connection.prepareStatement(query)) {
	            ps.setInt(1, valor);
	            try (ResultSet rs = ps.executeQuery()) {
	                return rs.next();
	            }
	        }
	    }

	    private boolean existeDetalleCompra(Connection connection, int numCompra, int codProducto) throws SQLException {
	       //Al ser dos verificaciones creo un metodo nuevo
	    	String query = "SELECT 1 FROM DETCOMPRAS WHERE NUMCOMPRA = ? AND CODPRODUCTO = ?";
	       
	        try (PreparedStatement ps = connection.prepareStatement(query)) {
	            ps.setInt(1, numCompra);
	            ps.setInt(2, codProducto);
	            try (ResultSet rs = ps.executeQuery()) {
	                return rs.next();
	            }
	        }
	    }

	    private int obtenerStock(Connection connection, int codProducto) throws SQLException {
	        String query = "SELECT STOCK FROM PRODUCTOS WHERE CODPRODUCTO = ?";
	        try (PreparedStatement ps = connection.prepareStatement(query)) {
	            ps.setInt(1, codProducto);
	            
	            
	            try (ResultSet rs = ps.executeQuery()) {
	                if (rs.next()) {
	                	
	                    return rs.getInt("STOCK");
	                    
	                } else {
	                	
	                    return 0;
	                    
	                }
	            }
	        }
	    }
	}


