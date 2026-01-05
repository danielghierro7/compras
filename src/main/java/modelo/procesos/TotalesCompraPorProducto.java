package modelo.procesos;

 
import java.sql.Connection;
 
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import utilidades.Utilidades;

public class TotalesCompraPorProducto {
//toda la logica que puedo hacer con mysql la dejo en mysql y no en java
	static StringBuilder queryString=new StringBuilder();

	
	
	public void execute(Connection connection) {
		calcularTotalesDeCompraPorProducto(connection);
	}
	
	private void calcularTotalesDeCompraPorProducto(Connection connection) {
		
		try {
			 	queryString.append("Select p.CODPRODUCTO,p.DENOMINACION,p.TIPO,p.PVP,p.STOCK,COALESCE(SUM(dtc.UNIDADES),0) as total_unidades, "
			 			+ "CASE WHEN p.TIPO = 'A' THEN 21 "
			 			+ "WHEN p.TIPO = 'B' THEN 10 "
			 			+ "WHEN p.TIPO = 'C' THEN 4 "
			 			+ "END AS IVA ,"
			 			+ "COALESCE(SUM(dtc.UNIDADES * p.PVP),0) as IMPORTE ,"
			 			
			 			+ "COALESCE(SUM(dtc.UNIDADES * p.PVP),0)- "
			 			+ "COALESCE(SUM(dtc.UNIDADES * p.PVP * CASE WHEN p.TIPO = 'A' THEN 0.21 "
			 			+ "  WHEN p.TIPO = 'B' THEN 0.10 "
			 			+ "	 WHEN p.TIPO = 'C' THEN 0.04 "
			 			+ "	 END ),0) as IMPORTE_SIN_IVA ,"
			 			
			 			+"COALESCE(SUM(dtc.UNIDADES * p.PVP),0) +"
			 			+ "COALESCE(SUM(dtc.UNIDADES * p.PVP * CASE WHEN p.TIPO = 'A' THEN 0.21 "
			 			+ "  WHEN p.TIPO = 'B' THEN 0.10 "
			 			+ "	 WHEN p.TIPO = 'C' THEN 0.04 "
			 			+ "	 END ),0) as IMPORTE_CON_IVA ,"
			 			
			 			+ "p.STOCK - COALESCE(SUM(dtc.UNIDADES),0) AS STOCK_ACTUAL "
			 			
			 			+ "from PRODUCTOS p "
			 			+ "LEFT JOIN DETCOMPRAS dtc ON p.CODPRODUCTO=dtc.CODPRODUCTO "
			 			+ "GROUP BY p.CODPRODUCTO, p.DENOMINACION, p.TIPO, p.PVP, p.STOCK");
			 	
			 	
			 	
			 	//GROUP BY p.CODPRODUCTO WITH ROLLUP; se puede añadir esto ; una forma diferente de hacer
			 	//esto serviria para que hiciese otra columna con los campos nnull y la suma de todas las filas anteriores
			 	//Solo se suman o agregan las columnas que tengan funciones como SUM(), COUNT(), AVG(), MAX(), MIN()
			 	
			java.sql.Statement sentencia = connection.createStatement();
			ArrayList<String> productosParaReponerArrayList= new ArrayList<>();
			double sumaDeUnidades=0;
			double sumaDeImporte=0;
			double sumaDeImporte_SIN_IVA = 0;
			double sumaDeImporte_CON_IVA=0;
			double sumaDeStock=0;
			double sumaDeStock_Actual=0;
			ResultSet resultSet=sentencia.executeQuery(queryString.toString());
			while (resultSet.next()) {
				
				
			 
				System.out.println("CODPRODUCTO : "+resultSet.getString("CODPRODUCTO"));
				System.out.println("DENOMINACION : "+resultSet.getString("DENOMINACION"));
				System.out.println("TIPO : "+resultSet.getString("TIPO"));
				System.out.println("IVA : "+resultSet.getString("IVA")+"%");
				System.out.println("PVP : "+resultSet.getString("PVP"));
				System.out.println("Unidades Vendidas : "+resultSet.getString("total_unidades"));
				System.out.println("IMPORTE : "+resultSet.getString("IMPORTE")); 
				System.out.println("IMP-IVA : "+resultSet.getString("IMPORTE_SIN_IVA"));
				System.out.println("IMP-TOTAL : "+resultSet.getString("IMPORTE_CON_IVA"));
				System.out.println("STOCK : "+resultSet.getString("STOCK"));
				System.out.println("STOCK_ACTUAL : "+resultSet.getString("STOCK_ACTUAL"));

				System.out.println("");
				if (resultSet.getDouble("STOCK_ACTUAL") <10) {
					productosParaReponerArrayList.add(resultSet.getString("DENOMINACION"));
				}
				sumaDeUnidades+= resultSet.getDouble("total_unidades");
				sumaDeImporte+= resultSet.getDouble("IMPORTE");
				sumaDeImporte_SIN_IVA+= resultSet.getDouble("IMPORTE_SIN_IVA");
				sumaDeImporte_CON_IVA+= resultSet.getDouble("IMPORTE_CON_IVA");
				sumaDeStock+= resultSet.getDouble("STOCK");
				sumaDeStock_Actual += resultSet.getDouble("STOCK_ACTUAL");
				
				
			}
			
			
			System.out.println("---------SUMA TOTALES--------- ");
			System.out.println("SUMA DE UNIDADES = " + sumaDeUnidades);
			System.out.println("SUMA DE IMPORTE = " +sumaDeImporte);
			System.out.println("SUMA DE IMPORTE SIN IVA = " + sumaDeImporte_SIN_IVA);
			System.out.println("SUMA DE IMPORTE SIN IVA = " +sumaDeImporte_CON_IVA);
			System.out.println("SUMA STOCK = " + sumaDeStock);
			System.out.println("SUMA STOCK ACTUAL = " + sumaDeStock_Actual);
			 
			
			System.out.println("Productos a reponer");
			System.out.println();
			Utilidades.mostrarDatosArray(productosParaReponerArrayList);
			
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}
	
}
