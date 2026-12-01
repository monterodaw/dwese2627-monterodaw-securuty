# UD04 — Chuleta de anotaciones JPA (Hibernate)

[Volver al README](../README.md)

Referencia rápida para mapear entidades Java a tablas de MariaDB. Las anotaciones JPA se importan de `jakarta.persistence`.

## 1. Entidades, tablas y claves primarias

| Anotación | Función | Ejemplo |
| --- | --- | --- |
| `@Entity` | Declara una clase como entidad persistente. | `@Entity` |
| `@Table` | Indica la tabla asociada a la entidad. | `@Table(name = "books")` |
| `@Id` | Identifica la clave primaria. | `@Id` sobre `Long id` |
| `@GeneratedValue` | Define la estrategia de generación de identificadores. | `@GeneratedValue(strategy = GenerationType.IDENTITY)` |
| `@Column` | Configura el mapeo de un atributo a una columna. | `@Column(name = "book_title", length = 120)` |
| `@Transient` | Excluye un atributo del mapeo a la base de datos. | `@Transient` |
| `@Enumerated` | Define cómo se almacena un enum. | `@Enumerated(EnumType.STRING)` |
| `@Lob` | Mapea datos de gran tamaño, como CLOB o BLOB. | `@Lob` sobre `String` |
| `@Version` | Permite control de concurrencia mediante bloqueo optimista. | `@Version` sobre `Long version` |

### Estrategias de generación de ID

| Estrategia | Significado |
| --- | --- |
| `IDENTITY` | La base de datos genera el ID al insertar; habitual con `AUTO_INCREMENT` en MariaDB. |
| `SEQUENCE` | Usa una secuencia de base de datos. |
| `TABLE` | Usa una tabla auxiliar para generar identificadores. |
| `AUTO` | El proveedor JPA elige la estrategia. |
| `UUID` | Genera identificadores UUID; para atributos `UUID` o `String`. |

## 2. Configuración de columnas

| Atributo de `@Column` | Función |
| --- | --- |
| `name` | Nombre de la columna SQL. |
| `nullable` | Indica si la columna admite nulos. |
| `unique` | Declara una restricción de unicidad en la generación del esquema. |
| `length` | Longitud de la columna de texto. |
| `precision` | Número total de dígitos de una columna decimal. |
| `scale` | Número de dígitos decimales. |
| `insertable` | Indica si se incluye la columna en los INSERT generados. |
| `updatable` | Indica si se incluye la columna en los UPDATE generados. |

Ejemplos independientes:

```java
@Column(name = "book_title", nullable = false, length = 120)
private String title;

@Column(precision = 8, scale = 2)
private BigDecimal price;

@Column(name = "published_on")
private LocalDate publishedOn;
```

`DECIMAL(8,2)` admite ocho dígitos en total: seis enteros y dos decimales. `LocalDate` se mapea normalmente a `DATE` sin `@Temporal`. `@Temporal` se reserva para tipos antiguos como `java.util.Date` y `Calendar`.

**Importante:** las anotaciones de mapeo no sustituyen las validaciones de formulario ni modifican por sí solas un esquema SQL existente si no se ha habilitado la generación o actualización del esquema.

## 3. Relaciones entre entidades

| Anotación | Cardinalidad | Ejemplo |
| --- | --- | --- |
| `@ManyToOne` | N:1 | Muchos libros pertenecen a una editorial. |
| `@OneToMany` | 1:N | Una editorial tiene muchos libros. |
| `@OneToOne` | 1:1 | Un usuario tiene un perfil. |
| `@ManyToMany` | N:M | Muchos libros pueden tener muchos autores. |
| `@JoinColumn` | Columna de unión (normalmente FK). | `@JoinColumn(name = "publisher_id")` |
| `@JoinTable` | Tabla intermedia de una relación. | `@JoinTable(name = "book_author", ...)` |
| `@MapsId` | Deriva todo o parte del identificador de una relación. | Clave primaria compartida en un perfil. |

### Ejemplo genérico de relación 1:N

En el lado N (entidad `Book`, propietaria de la FK):

```java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "publisher_id", nullable = false)
private Publisher publisher;
```

En el lado 1 (entidad `Publisher`), si se necesita una relación bidireccional:

```java
@OneToMany(mappedBy = "publisher")
private List<Book> books = new ArrayList<>();
```

- `mappedBy` contiene el nombre del atributo Java del lado propietario, no el nombre de la columna SQL.
- `@JoinColumn` contiene el nombre de la columna de unión en la base de datos.
- No es obligatorio declarar la colección del lado 1 si basta con navegar desde el lado N.
- Si la relación es bidireccional, mantén ambos lados sincronizados en memoria cuando corresponda. El lado propietario determina los cambios de la FK.

## 4. Carga de relaciones y propagación de operaciones

| Configuración | Significado |
| --- | --- |
| `fetch = FetchType.LAZY` | Solicita la carga diferida de la relación. |
| `fetch = FetchType.EAGER` | Exige que la relación esté cargada al recuperar la entidad. |
| `optional = false` | La relación debe tener una entidad asociada (en `@ManyToOne` o `@OneToOne`). |
| `cascade = CascadeType.PERSIST` | Propaga `persist()` a las entidades relacionadas. |
| `cascade = CascadeType.MERGE` | Propaga `merge()`. |
| `cascade = CascadeType.REMOVE` | Propaga la eliminación. |
| `cascade = CascadeType.ALL` | Propaga todas las operaciones de cascada (incluye `REMOVE`). |
| `orphanRemoval = true` | En 1:1 o 1:N, permite eliminar entidades dependientes desvinculadas de la relación. |

Por defecto, las relaciones `@ManyToOne` y `@OneToOne` son `EAGER`, mientras que `@OneToMany` y `@ManyToMany` son `LAZY`. JPA considera `LAZY` una indicación al proveedor, no una garantía absoluta.

**Precaución:** no utilices `CascadeType.ALL` o `REMOVE` indiscriminadamente en el lado N de una relación: eliminar un registro hijo no debe borrar una entidad padre compartida por otros hijos. La cascada JPA y las reglas `ON DELETE` de la base de datos son mecanismos diferentes.