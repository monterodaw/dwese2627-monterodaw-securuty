# Fase 1 — Antes del examen

[Volver al README](../README.md)

## 1. Preparar el proyecto

El proyecto utiliza Java 21, Spring Boot, Spring MVC, Thymeleaf, JPA/Hibernate, MariaDB, Docker Compose, Maven y Git.

Clona el repositorio proporcionado por el profesor y abre el proyecto en IntelliJ IDEA mediante **File → Open**.

```bash
git clone URL_DEL_REPOSITORIO
cd NOMBRE_DEL_REPOSITORIO
```

Ejecuta los siguientes comandos desde la raíz del proyecto, donde se encuentra `pom.xml`.

## 2. Configurar las variables de entorno

```bash
cp .env.example .env
```

Revisa la configuración de la conexión a MariaDB, las credenciales y el directorio de almacenamiento de imágenes. **El archivo `.env` no debe subirse a Git.**

## 3. Arrancar Docker

```bash
docker compose up -d
docker compose ps
```

Comprueba que MariaDB está disponible y que se han cargado las tablas y los datos iniciales de `schema.sql` y `data.sql`.

Si existen problemas, consulta `docker compose logs`.

## 4. Compilar y ejecutar la aplicación

```bash
./mvnw clean install
./mvnw spring-boot:run
```

Comprueba que aparece `BUILD SUCCESS` al compilar y que la aplicación funciona en <http://localhost:8080>.

Detén la aplicación con `Ctrl+C` antes de volver a ejecutarla. Comprueba también que Maven puede compilar y arrancar en modo offline:

```bash
./mvnw -o clean install
./mvnw -o spring-boot:run
```

Comunica al profesor cualquier incidencia antes de continuar.

## 5. Desconectar Internet

Cuando el profesor lo indique, **desconecta físicamente el cable de red Ethernet y desactiva cualquier conexión inalámbrica**.

A partir de este momento, el desarrollo se realizará sin conexión a Internet. No vuelvas a conectar el cable hasta completar el commit final y recibir autorización del profesor.

[Continuar: Durante el examen](02-durante-el-examen.md)
