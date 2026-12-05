# Sistema de Farmacia HNAL

Sistema web para la gestión de compras, dispensación de medicamentos y caja de la farmacia del Hospital Nacional Arzobispo Loayza (HNAL). Se desarrolló como caso de estudio del curso de Diseño y Arquitectura de Software (UTP).

Implementa los **23 casos de uso del sistema (CUS)** del documento de arquitectura. Cada CUS se conecta con su especificación, sus diagramas de actividades, secuencia y componentes, y el código que lo implementa. La matriz completa está en **[docs/TRAZABILIDAD.md](docs/TRAZABILIDAD.md)**.

## Módulos

| Módulo | Casos de uso | Actores |
|---|---|---|
| Compras | CUS-01 a CUS-08: informes de compra y documentos de costo y presupuesto (consultar, guardar, editar, eliminar y enviar) | Jefe de Compras, Jefe de Farmacia |
| Dispensación y Caja | CUS-09 a CUS-17: recetas, comprobantes de dispensación, pagos, reporte de caja y medicamentos faltantes | Farmacéutico, Caja, Paciente |
| Seguridad | CUS-18 a CUS-23: iniciar sesión, registrar y actualizar usuarios, recuperar y cambiar la contraseña, cerrar sesión | Administrador y todos los usuarios |

## Tecnologías (capítulo 5 del documento)

- Java 17 y Spring Boot 3.5 (Spring MVC, Spring Security, Spring Data JPA, Bean Validation, Spring Mail)
- Thymeleaf para las vistas
- PostgreSQL 16 en producción; H2 en modo PostgreSQL para ejecutar sin instalar nada
- Maven (incluye el wrapper `mvnw`)

## Arquitectura: MVC según los diagramas de componentes

```
View (Thymeleaf)  →  Controller  →  Model (Servicio* + entidades)  →  postgresqlBD (tblX)
```

- **View**: `src/main/resources/templates/`. Hay una pantalla por CUS, con los campos y botones del prototipo de su especificación.
- **Controller**: `AdministradorController` (CUS-01 a CUS-17) y `UsuarioController` (CUS-18 a CUS-23). Los métodos llevan el nombre del mensaje 1.1 del diagrama de secuencia.
- **Model**: `model/servicio/Servicio*.java`, una clase por CUS con el método del mensaje 1.1.1. Las entidades JPA están en `model/`.
- **Base de datos**: las tablas conservan el nombre del modelo físico (`tblUsuario`, `tblRecetaMedica`, `tblComprobantePago`…).

## Interfaz

Cada pantalla corresponde a un CUS y conserva los campos y botones de su prototipo del Word. Bajo el título muestra la descripción de su especificación. Los números de CUS no aparecen en pantalla: la relación de cada pantalla con su especificación y sus diagramas está en [docs/TRAZABILIDAD.md](docs/TRAZABILIDAD.md). El sistema de diseño (colores, tipografía, estados) está documentado en [DESIGN.md](DESIGN.md). Las fuentes se sirven desde el propio proyecto, así que la aplicación funciona sin internet.

La pantalla «Simular receta del consultorio» (solo Administrador) no es un CUS. En el Word, la receta llega desde el consultorio y la farmacia solo la consulta y valida (CUS-14). Esa pantalla sirve para cargar recetas de prueba.

## Cómo ejecutarlo

Requiere **JDK 17 o superior**. No hace falta instalar Maven.

```bash
# Windows
mvnw.cmd spring-boot:run
# Linux / macOS
./mvnw spring-boot:run
```

Luego abrir <http://localhost:8080>. Por defecto usa una base H2 en `./data/` y carga datos de demostración: productos, recetas, documentos, informes y usuarios.

### Con PostgreSQL

```bash
docker compose up -d          # PostgreSQL 16 en el puerto 5432 (o use su propia instalación)
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=postgres
```

| Variable | Valor por defecto |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/farmacia_hnal` |
| `DB_USER` / `DB_PASSWORD` | `postgres` / `postgres` |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USER`, `MAIL_PASSWORD` | Vacío. Sin SMTP, el código de recuperación (CUS-21) se muestra en pantalla (modo demostración). |
| `DEMO_DATA` | `true`. Carga los datos de demostración si la base está vacía. |

### Con XAMPP (MySQL / MariaDB)

Para probarlo en local con el MySQL de XAMPP. La base oficial del proyecto sigue siendo PostgreSQL.

1. En el panel de XAMPP, pulse **Start** en *MySQL*.
2. Ejecute:

```bash
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=mysql
```

La base `farmacia_hnal` se crea sola, con sus 15 tablas y los datos de demostración. Se puede ver en phpMyAdmin: <http://localhost/phpmyadmin> (requiere que *Apache* también esté en Start). Usa `root` sin contraseña, como viene XAMPP; si le puso contraseña, defina `DB_PASSWORD`.

### Pruebas

```bash
mvnw.cmd test
```

Son 14 pruebas. Recorren los flujos de cada módulo y las reglas de negocio RN-01 a RN-07, comprueban el acceso por rol y verifican que todas las vistas se muestran.

### Ver la base de datos (H2)

Con la aplicación corriendo o detenida, `ver-bd.cmd` abre la consola web de H2 en <http://localhost:8082>, ya conectada a `./data/farmacia_hnal` (usuario `sa`, sin contraseña). La base admite las dos conexiones a la vez (`AUTO_SERVER=TRUE`).

### Despliegue en Tomcat (diagrama 5.3)

```bash
mvnw.cmd package              # genera target/SistemaFarmaciaHNAL.war
```

Copie `SistemaFarmaciaHNAL.war` a la carpeta `webapps/` de Apache Tomcat 10 con JDK 17, y defina `SPRING_PROFILES_ACTIVE=postgres` y las variables de la tabla anterior. El mismo archivo también arranca solo con `java -jar target/SistemaFarmaciaHNAL.war`.

## Usuarios de demostración

Todos usan la contraseña **`Farmacia2026`**:

| Correo | Rol |
|---|---|
| admin@hnal.gob.pe | Administrador de Sistema |
| compras@hnal.gob.pe | Jefe de Departamento de Compras |
| jefe.farmacia@hnal.gob.pe | Jefe de Departamento de Farmacia |
| farmaceutico@hnal.gob.pe | Farmacéutico |
| caja@hnal.gob.pe | Caja |
| paciente@hnal.gob.pe | Paciente |

La pantalla de inicio de sesión muestra estos usuarios para ingresar con un clic.

## Recorrido sugerido

1. **Farmacéutico**: en *Consultar Receta*, abra `R2026-00002` (paciente particular). Valídela y genere el comprobante (CUS-09).
2. **Caja**: en *Atenciones pendientes*, registre el pago (CUS-16) y luego revise el *Reporte* (CUS-12).
3. **Farmacéutico**: registre la entrega del comprobante (CUS-10). El stock se descuenta.
4. **Jefe de Compras**: guarde un documento de costo y presupuesto y envíelo (CUS-05 y CUS-08).
5. **Jefe de Farmacia**: apruébelo, cree el informe de compra (CUS-03) y apruébelo. El stock aumenta.
