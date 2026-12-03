package pe.hnal.farmacia.config;

import org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy;
import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;

/**
 * Estrategia de nombres alineada con el Modelo Físico de la Base de Datos (5.4.1):
 * las tablas conservan el nombre del documento (tblUsuario, tblRegistroProducto, ...)
 * y las columnas se escriben en snake_case (id_usuario, fecha_emision, ...).
 */
public class NombresModeloFisico extends CamelCaseToUnderscoresNamingStrategy {

    @Override
    public Identifier toPhysicalTableName(Identifier name, JdbcEnvironment context) {
        return name;
    }
}
