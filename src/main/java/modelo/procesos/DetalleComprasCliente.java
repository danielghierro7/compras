 package modelo.procesos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DetalleComprasCliente {
    static StringBuilder queryString = new StringBuilder();

    public void execute(Connection connection, int codCliente) {
        mostrarDetallesCompraCliente(connection, codCliente);
    }

    private void mostrarDetallesCompraCliente(Connection connection, int codCliente) {
        String queryNumeroCompras = "SELECT c.NUMCOMPRA, COUNT(c.NUMCOMPRA) as numeroDeCompras, ce.NOMBRE, ce.POBLACION, c.FECHA, c.DESCUENTO "
                + "FROM COMPRAS c "
                + "LEFT JOIN CLIENTES ce ON c.CODCLIENTE = ce.CODCLIENTE "
                + "WHERE c.CODCLIENTE = ? "
                + "GROUP BY c.CODCLIENTE, c.NUMCOMPRA, ce.NOMBRE, ce.POBLACION, c.FECHA, c.DESCUENTO";

        queryString.append("SELECT p.CODPRODUCTO, p.DENOMINACION, p.TIPO, p.PVP, p.STOCK, COALESCE(SUM(dtc.UNIDADES), 0) AS total_unidades, "
                + "CASE WHEN p.TIPO = 'A' THEN 21 WHEN p.TIPO = 'B' THEN 10 WHEN p.TIPO = 'C' THEN 4 END AS IVA, "
                + "COALESCE(SUM(dtc.UNIDADES * p.PVP), 0) AS IMPORTE, "
                + "COALESCE(SUM(dtc.UNIDADES * p.PVP), 0) - COALESCE(SUM(dtc.UNIDADES * p.PVP * CASE WHEN p.TIPO = 'A' THEN 0.21 "
                + "WHEN p.TIPO = 'B' THEN 0.10 WHEN p.TIPO = 'C' THEN 0.04 END), 0) AS IMPORTE_SIN_IVA, "
                + "COALESCE(SUM(dtc.UNIDADES * p.PVP), 0) + COALESCE(SUM(dtc.UNIDADES * p.PVP * CASE WHEN p.TIPO = 'A' THEN 0.21 "
                + "WHEN p.TIPO = 'B' THEN 0.10 WHEN p.TIPO = 'C' THEN 0.04 END), 0) AS IMPORTE_CON_IVA, "
                + "p.STOCK - COALESCE(SUM(dtc.UNIDADES), 0) AS STOCK_ACTUAL "
                + "FROM PRODUCTOS p "
                + "LEFT JOIN DETCOMPRAS dtc ON p.CODPRODUCTO = dtc.CODPRODUCTO "
                + "WHERE dtc.NUMCOMPRA = ? "
                + "GROUP BY p.CODPRODUCTO, p.DENOMINACION, p.TIPO, p.PVP, p.STOCK");

        double sumaTotalCliente = 0;
        double sumaTotalIvaAAplicar = 0;
        double sumaTotalClienteYIVA = 0;

        try {
            boolean clienteImpreso = false;
            PreparedStatement preparedStatement = connection.prepareStatement(queryNumeroCompras);
            preparedStatement.setInt(1, codCliente);
            ResultSet resultSet = preparedStatement.executeQuery();

            PreparedStatement preparedStatement2 = connection.prepareStatement(queryString.toString());

            while (resultSet.next()) {

                if (!clienteImpreso) {
                    // Imprimir info del cliente solo una vez
                    System.out.println("CODCLIENTE = " + codCliente + " NOMBRE= " + resultSet.getString("NOMBRE")
                            + " POBLACION= " + resultSet.getString("POBLACION"));
                    System.out.println("Numero de compras " + resultSet.getString("numeroDeCompras"));
                    clienteImpreso = true;
                }

                System.out.println("--------------------");
                System.out.println("NUM COMPRA " + resultSet.getInt("NUMCOMPRA") + " FECHA: "
                        + resultSet.getString("FECHA") + " DESCUENTO: " + resultSet.getString("DESCUENTO"));
                System.out.println("--------------------");

                preparedStatement2.setInt(1, resultSet.getInt("NUMCOMPRA"));
                ResultSet resultSet2 = preparedStatement2.executeQuery();

                while (resultSet2.next()) {
                
                    System.out.println(
                            "CODPRODUCTO: " + resultSet2.getString("CODPRODUCTO") + " | " +
                            "DENOMINACION: " + resultSet2.getString("DENOMINACION") + " | " +
                            "TIPO: " + resultSet2.getString("TIPO") + " | " +
                            "IVA: " + resultSet2.getString("IVA") + "% | " +
                            "PVP: " + resultSet2.getString("PVP") + " | " +
                            "Unidades Vendidas: " + resultSet2.getString("total_unidades") + " | " +
                            "IMPORTE: " + resultSet2.getString("IMPORTE") + " | " +
                            "IMP-IVA: " + resultSet2.getString("IMPORTE_SIN_IVA") + " | " +
                            "IMP-TOTAL: " + resultSet2.getString("IMPORTE_CON_IVA") + " | " +
                            "STOCK: " + resultSet2.getString("STOCK") + " | " +
                            "STOCK_ACTUAL: " + resultSet2.getString("STOCK_ACTUAL")
                    );

                    
                    sumaTotalCliente += resultSet2.getDouble("IMPORTE");
                    sumaTotalIvaAAplicar += resultSet2.getDouble("IMPORTE_SIN_IVA");
                    sumaTotalClienteYIVA += resultSet2.getDouble("IMPORTE_CON_IVA");
                }
            }

            System.out.println("----------------");
            System.out.println("TOTAL CLIENTE: " + sumaTotalCliente);
            System.out.println("IVA A APLICAR: " + sumaTotalIvaAAplicar);
            System.out.println("TOTAL CLIENTE + IVA: " + sumaTotalClienteYIVA);
            System.out.println("----------------");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
