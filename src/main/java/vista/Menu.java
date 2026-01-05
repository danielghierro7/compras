package vista;

import java.sql.Connection;
import java.util.Scanner;

import configuracion.CargarDatosApplication;
import configuracion.ConexionBD;
import modelo.procesos.AnadirNumComprasCLiente;
import modelo.procesos.DetalleComprasCliente;
import modelo.procesos.InsertarDetalleCompras;
import modelo.procesos.TotalesCompraPorProducto;

public class Menu {

	/**
	  * Trabajo realizado por Daniel Gabarro Hierro 2ºDAM
	 */
	public static void main(String[] args) throws Exception {
		int numero=10; 
		Scanner tecladoScanner= new Scanner(System.in);
		CargarDatosApplication cargarDatosApplication= new CargarDatosApplication();
		ConexionBD conexionBD= new ConexionBD(cargarDatosApplication);
		Connection connection= conexionBD.getConnection();
		
		System.out.println("------------------------------------");
		System.out.println("OPERACIONES CON COMPRAS");
		System.out.println(".   1Totales de compras por producto");
		System.out.println(".   2Totales de compras por producto");
		System.out.println(".   3Totales de compras por producto");
		System.out.println(".   4Totales de compras por producto");
		System.out.println(".   0. Salir");
		
		System.out.println("------------------------------------");
		
		while (numero!=0) {
			
		numero=tecladoScanner.nextInt();
		switch (numero) {
		case 1: 
			TotalesCompraPorProducto totalesCompraPorProducto= new TotalesCompraPorProducto();
			totalesCompraPorProducto.execute(connection);
		break;
		case 2 :
			AnadirNumComprasCLiente anadirNumComprasCLiente= new AnadirNumComprasCLiente( );
			anadirNumComprasCLiente.ejecutarAnadirColumnaNumComprasATablaCliente(connection );
			anadirNumComprasCLiente.ejecutarInsertarDatosDeNumComprasACliente(connection );
		break;
		
		case 3 :
			InsertarDetalleCompras insertarDetalleCompras = new InsertarDetalleCompras();
			//insertarDetalleCompras.ejecutar(connection, 1000, 8000, -42);
			//insertarDetalleCompras.ejecutar(connection, 1000, 5, 42);
			//insertarDetalleCompras.ejecutar(connection, 1, 500, -42); 
			//insertarDetalleCompras.ejecutar(connection, 1, 8, 42);
			insertarDetalleCompras.ejecutar(connection, 3, 3, 42);
			break;
		
		case 4 :
			 DetalleComprasCliente detalleComprasCliente= new DetalleComprasCliente();
			 detalleComprasCliente.execute(connection, 4);
			break;
			
			
		case 0 :
			System.out.println("Has salido de la aplicación");
			break;
			
		default:
			throw new IllegalArgumentException("Valor no valido;debe ser un numero entre 0-5; valor insertado: " + numero);
		}
	}}

}
