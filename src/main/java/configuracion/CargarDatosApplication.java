package configuracion;

import java.io.InputStream;
import java.util.Properties;

public class CargarDatosApplication {
	private Properties properties = new Properties();

    public CargarDatosApplication() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (input == null) {
                throw new RuntimeException("No se ha encontrado un application.properties");
            }
            properties.load(input);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String get(String key) {
        return properties.getProperty(key);
    }
}
