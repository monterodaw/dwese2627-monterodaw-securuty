# Fase 3 — Entrega del examen

[Volver al README](../README.md)

## 1. Comprobación final sin conexión

Con el cable de red todavía desconectado, comprueba la compilación y la ejecución de la aplicación. Utiliza la [lista de comprobación funcional](02-durante-el-examen.md#4-lista-de-comprobación-funcional).

```bash
./mvnw -o clean install
./mvnw -o spring-boot:run
```

## 2. Realizar el commit final

Guarda todos los archivos y revisa los cambios. No incluyas el `.env`, credenciales, archivos generados, configuraciones personales del IDE ni imágenes de prueba subidas por los usuarios.

```bash
git status
git diff
git add .
git commit -m "ENTREGA FINAL - Examen UD04"
```

Si no existen cambios pendientes, crea el commit final vacío:

```bash
git commit --allow-empty -m "ENTREGA FINAL - Examen UD04"
```

Comprueba el estado y el identificador del último commit:

```bash
git status
git log --oneline
git rev-parse HEAD
```

Muestra al profesor el identificador del commit final antes de recuperar la conexión. **Desde este momento no se permite modificar el código ni crear nuevos commits.**

## 3. Reconectar Internet y realizar el push

Solo cuando el profesor lo autorice, vuelve a conectar físicamente el cable de red para subir el trabajo.

```bash
git push origin main
```

Si utilizas otra rama, sustituye `main` por su nombre.

Comprueba en el repositorio remoto que se han subido todos los checkpoints y que el identificador del commit final coincide con el registrado antes de reconectar. Comunica al profesor cualquier error de entrega; no reescribas el historial.

[Consultar: Calificación](04-calificacion.md)
