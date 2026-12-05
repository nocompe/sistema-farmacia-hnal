package pe.hnal.farmacia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Sistema web de gestión y dispensación de productos farmacéuticos - Hospital Nacional Arzobispo Loayza.
 * Se despliega como SistemaFarmaciaHNAL.war en Apache Tomcat 10 (diagrama de despliegue 5.3); en desarrollo
 * arranca con su propio Tomcat embebido desde {@link #main}.
 */
@SpringBootApplication
public class FarmaciaApplication extends SpringBootServletInitializer {

    public static void main(String[] args) {
        SpringApplication.run(FarmaciaApplication.class, args);
    }

    /** Punto de entrada cuando Tomcat despliega el .war. */
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder app) {
        return app.sources(FarmaciaApplication.class);
    }
}
