# Fase 2 — Durante el examen

[Volver al README](../README.md)

## 1. Objetivo

Implementa la gestión de cupones de descuento (`DiscountCoupon`) asociados a campañas promocionales (`PromotionCampaign`), mediante una relación 1:N.

Las tablas y los datos iniciales se proporcionan en `schema.sql` y `data.sql`.

**Solo se requiere listar, insertar y eliminar cupones. No se requiere actualizar, mostrar el detalle ni implementar el CRUD de campañas.**

Respeta la arquitectura del proyecto: Entity, DTO, DAO/DAOImpl, Mapper, Service/ServiceImpl, Controller y Thymeleaf. Reutiliza la internacionalización, logging, excepciones y servicios existentes.

## 2. Requisitos funcionales

Utiliza esta lista para comprobar las funcionalidades desarrolladas:

### Listado

- [ ] Acceso desde el menú de navegación.
- [ ] Visualización de los datos del cupón y su campaña.
- [ ] Paginación.
- [ ] Ordenación ascendente y descendente por código, porcentaje, fecha de caducidad y estado.

### Inserción

- [ ] Formulario de creación con desplegable de campañas.
- [ ] Validaciones y mensajes de error.
- [ ] Conservación de los datos y del desplegable cuando existan errores.
- [ ] Persistencia en la base de datos y retorno al listado.

### Imágenes

- [ ] Subida opcional de imágenes JPEG o PNG (máximo 2 MB).
- [ ] Almacenamiento mediante el servicio existente.
- [ ] Persistencia de la ruta en la base de datos.
- [ ] Visualización de la imagen en el listado.
- [ ] Rechazo de archivos no permitidos.

### Eliminación

- [ ] Eliminación desde el listado previa confirmación.
- [ ] Eliminación en la base de datos y retorno al listado.

## 3. Validaciones

### Mediante anotaciones de Jakarta Bean Validation

| Campo | Requisitos |
| --- | --- |
| `code` | Obligatorio, entre 3 y 20 caracteres. Letras, números y guiones. |
| `description` | Opcional, máximo 255 caracteres. |
| `discountPercentage` | Obligatorio, mayor que 0 y menor o igual que 100. Máximo 3 dígitos enteros y 2 decimales. |
| `validUntil` | Obligatorio. |
| `active` | Obligatorio. Activo por defecto. |
| `campaignId` | Obligatorio y mayor que cero. |

### Mediante implementación propia

### Validaciones mediante implementación propia

- **Código duplicado:** durante la creación del cupón, comprueba que el código no existe en la base de datos, independientemente de las mayúsculas y minúsculas. En caso contrario, lanza `DuplicateResourceException`.

- **Campaña promocional inexistente:** durante la creación del cupón, comprueba que la campaña seleccionada existe en la base de datos. En caso contrario, lanza `ResourceNotFoundException`.

- **Cupón inexistente:** antes de eliminar un cupón, comprueba que existe en la base de datos. En caso contrario, lanza `ResourceNotFoundException`.

Reutiliza las excepciones genéricas proporcionadas en el proyecto, gestiónalas en la capa correspondiente y muestra los mensajes de error internacionalizados.
Reutiliza las excepciones genéricas existentes y muestra los mensajes de error internacionalizados.

## 4. Orden recomendado de desarrollo

| Orden | Tarea | Referencia |
| --- | --- | --- |
| 1 | Entities, DTOs, validaciones y mappers | `Region` y `Province` |
| 2 | Listado, paginación y ordenación | `Province` |
| 3 | Inserción y desplegable | `Province` |
| 4 | Subida y visualización de imágenes | `UserProfile` |
| 5 | Eliminación | `Province` |
| 6 | Comprobaciones finales | Proyecto completo |

Desarrolla cada funcionalidad de principio a fin:

**DAO/DAOImpl → Mapper → Service/ServiceImpl → Controller → Vista**

Compila y comprueba cada funcionalidad antes de continuar.

**Prioriza las funcionalidades operativas frente a las incompletas. No dediques tiempo al diseño ni a funcionalidades no solicitadas.**

## 5. Compilación y ejecución

Utiliza Maven en modo offline:

```bash
./mvnw -o clean install
./mvnw -o spring-boot:run
```

Comprueba que las funcionalidades originales del proyecto siguen funcionando.

## 6. Checkpoints

Cuando lo indique el profesor, guarda todos los archivos y realiza un commit, aunque el trabajo esté incompleto.

```bash
git status
git add .
git commit -m "CHECKPOINT 01 - Descripción del trabajo realizado"
```

Utiliza el número de checkpoint indicado. Si no hay cambios ejecuta:

```bash
git commit --allow-empty -m "CHECKPOINT 01 - Sin cambios"
```

## 7. Normas

- Trabajo individual y sin conexión a Internet.
- Solo se permite utilizar el código proporcionado y los recursos autorizados.
- Prohibido utilizar IA, código externo, intercambiar archivos o utilizar dispositivos y conexiones alternativas sin autorización.
- Obligatorio realizar los checkpoints y conservar el historial de Git.
- Prohibido realizar push o reconectar el cable de red hasta que lo autorice el profesor.

[Continuar: Entrega del examen](03-entrega-del-examen.md)