# UD04 — Chuleta de anotaciones de validación

[Volver al README](../README.md)

Referencia rápida de **Jakarta Bean Validation** para Java 21 y Spring Boot. Las anotaciones se importan de `jakarta.validation.constraints` y normalmente se aplican a los campos de los DTO de formulario.

## 1. Campos obligatorios y cadenas

| Anotación | ¿Qué comprueba? | Ejemplo |
| --- | --- | --- |
| `@NotNull` | El valor no es `null`. | `@NotNull` sobre `Long` |
| `@Null` | El valor debe ser `null`. | `@Null` sobre un ID nuevo |
| `@NotEmpty` | No es `null` ni está vacío. Admite espacios en cadenas. | `@NotEmpty` sobre `List<Long>` |
| `@NotBlank` | Cadena no nula, no vacía y no formada solo por espacios. | `@NotBlank` sobre `String` |
| `@Size(min, max)` | Longitud de cadena o número de elementos de una colección, array o mapa. | `@Size(min = 2, max = 80)` |
| `@Email` | Formato de correo electrónico. | `@Email` |
| `@Pattern(regexp)` | La cadena completa cumple una expresión regular. | `@Pattern(regexp = "[A-Z]{2}[0-9]{3}")` |

## 2. Valores numéricos

| Anotación | ¿Qué comprueba? | Ejemplo |
| --- | --- | --- |
| `@Min` | Valor mayor o igual al mínimo entero. | `@Min(18)` |
| `@Max` | Valor menor o igual al máximo entero. | `@Max(65)` |
| `@DecimalMin` | Límite inferior, también decimal. | `@DecimalMin(value = "0.00", inclusive = false)` |
| `@DecimalMax` | Límite superior, también decimal. | `@DecimalMax("999.99")` |
| `@Positive` | Estrictamente mayor que cero. | `@Positive` |
| `@PositiveOrZero` | Mayor o igual que cero. | `@PositiveOrZero` |
| `@Negative` | Estrictamente menor que cero. | `@Negative` |
| `@NegativeOrZero` | Menor o igual que cero. | `@NegativeOrZero` |
| `@Digits(integer, fraction)` | Número máximo de dígitos enteros y decimales. | `@Digits(integer = 4, fraction = 2)` |

Para importes y otros valores decimales exactos, utiliza `BigDecimal` en lugar de `float` o `double`.

## 3. Fechas y booleanos

| Anotación | ¿Qué comprueba? |
| --- | --- |
| `@Past` | Fecha o instante anterior al actual. |
| `@PastOrPresent` | Anterior o igual al actual. |
| `@Future` | Posterior al actual. |
| `@FutureOrPresent` | Posterior o igual al actual. |
| `@AssertTrue` | El valor booleano debe ser verdadero. |
| `@AssertFalse` | El valor booleano debe ser falso. |

Estas anotaciones de fecha admiten, entre otros tipos, `LocalDate` y `LocalDateTime`.

## 4. Mensajes e internacionalización

Todas las restricciones permiten personalizar el mensaje con el atributo `message`:

```java
@NotBlank(message = "{msg.form.name.required}")
@Size(max = 80, message = "{msg.form.name.size}")
private String name;
```

Utiliza el sistema de mensajes configurado en el proyecto. Ejemplo de claves de mensajes:

```properties
msg.form.name.required=El nombre es obligatorio.
msg.form.name.size=El nombre no puede superar {max} caracteres.
```

Se pueden combinar varias anotaciones sobre un mismo campo. La mayoría de las restricciones (por ejemplo, `@Size`, `@Pattern`, `@Email` y las numéricas) aceptan `null`; combina con `@NotNull` o `@NotBlank` si el dato es obligatorio.
