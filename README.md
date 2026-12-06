# Tarea evaluable: Registro de pedidos de tienda 📦

Esta rama es el **esqueleto de la entrega**. Tiene la estructura de paquetes, clases vacías con pistas (`TODO`) y el `pom.xml` ya configurado con todo lo que vas a necesitar. El resto lo construyes tú **con TDD**.

## Enunciado

Queremos desarrollar una tienda que procese pedidos de usuarios (diapositiva 91).

- **Usuarios:** id, nombre y apellidos.
- **Pedidos:** id de pedido, id de usuario, estado y precio.
- **Estados:** `DRAFT` → `PROCESSED` → `DISPATCHED` → `DELIVERED`.

## Requisitos mínimos

### Usuarios
- Se puede dar de alta un usuario con id, nombre y apellidos.
- El nombre y los apellidos son obligatorios: ni nulos ni vacíos.
- No se pueden dar de alta dos usuarios con el mismo id.

### Crear pedidos
- Un pedido nuevo empieza en estado `DRAFT`.
- Solo se puede crear un pedido para un usuario que exista.
- El precio tiene que ser mayor que 0.

### Flujo de estados
- Un pedido avanza siempre al estado siguiente: `DRAFT` → `PROCESSED` → `DISPATCHED` → `DELIVERED`.
- No se puede saltar un estado ni retroceder.
- `DELIVERED` es el estado final: un pedido entregado no puede cambiar de estado.

Cuando no se cumpla una regla, se lanza una excepción con un mensaje claro.

## Qué entregar

1. Un registro de pedidos sencillo desarrollado con TDD:
   - Las pruebas se escriben antes que el código.
   - Se recorre el ciclo Red → Green → Refactor.
   - Pruebas unitarias.
   - Al menos una prueba de integración o end-to-end.
   - Todo en verde después de refactorizar.
2. Análisis con SonarQube en local con al menos un **80 % de cobertura**. Incluye una captura de pantalla en este README al entregar.
3. Tests con JUnit 5 y Mockito.
4. Respetar los principios para hacer buenos tests: FIRST, patrón AAA, un comportamiento por test y nombres descriptivos.
5. **[Opcional]** Un ejemplo de test con Cucumber y otro con Testcontainers.

**Obligatorio:** haz un commit en cada fase (rojo, verde, refactor) para que el ciclo se vea en el historial. Como mínimo, al principio, a mitad y al final del desarrollo. Te recomendamos empezar el mensaje del commit por la fase:

```
red: shouldStartInDraftStatus
green: shouldStartInDraftStatus
refactor: extract status transition to OrderStatus
```

## Estructura del esqueleto

| Fichero | Qué tienes que hacer |
|---|---|
| `domain/OrderStatus.java` | Ya tiene los 4 estados. Tú decides dónde vive la regla de transición. |
| `domain/User.java`, `domain/Order.java` | Datos y validaciones del dominio. |
| `repository/UserRepository.java`, `repository/OrderRepository.java` | Interfaces: son las dependencias que vas a mockear. |
| `service/UserService.java`, `service/OrderService.java` | Lógica de negocio. Reciben los repositorios por constructor. |
| `test/.../domain/OrderTest.java`, `UserTest.java` | Tests unitarios del dominio, sin mocks. **Empieza por aquí.** |
| `test/.../service/UserServiceTest.java`, `OrderServiceTest.java` | Tests unitarios de los servicios, con Mockito. |
| `test/.../OrderRegistryIT.java` | Prueba de integración: piezas reales y sin mocks. |
| `test/.../cucumber/RunCucumberTest.java` y `resources/features/orders.feature` | Extra opcional: Cucumber. |

Cada clase tiene comentarios con los requisitos que le tocan e ideas de tests. **Puedes cambiar la estructura** si tu diseño lo pide: las pistas son una guía, no una obligación.

## Cómo ejecutarlo

| Comando | Qué ejecuta | ¿Necesita Docker? |
|---|---|---|
| `mvn test` | Tests unitarios y escenarios de Cucumber | No |
| `mvn verify` | Lo anterior y las pruebas de integración (`*IT`, con `maven-failsafe-plugin`) | Solo si usas Testcontainers |
| `mvn clean verify sonar:sonar -Dsonar.token=TU_TOKEN` | Análisis en SonarQube con la cobertura de JaCoCo | Sí (SonarQube con `docker-compose up`) |

SonarQube estará en http://localhost:9000 y el proyecto aparecerá como **kata-store**. Si `docker-compose up` falla con `vm.max_map_count`, ejecuta `sudo sysctl -w vm.max_map_count=262144` (diapositivas 55–64)

## Criterios de evaluación

| Criterio | Qué se mira | Puntos |
|---|---|---|
| Ciclo TDD visible en el historial | Commits rojo → verde → refactor. Los tests aparecen antes que el código que los hace pasar. | 2,5 |
| Calidad de los tests | AAA, FIRST, un comportamiento por test, nombres descriptivos y casos límite (precio 0, usuario inexistente, transiciones inválidas…). | 2 |
| Uso correcto de Mockito | Mocks y stubs solo para las dependencias (repositorios), nunca para la clase que se prueba. `verify` cuando se comprueba un comportamiento, no por costumbre. | 1,5 |
| Funcionalidad y requisitos | Se cumplen los requisitos mínimos de usuarios, pedidos y flujo de estados. | 1,5 |
| Prueba de integración o end-to-end | Al menos una, que conecte piezas reales sin mocks. | 1 |
| SonarQube | Cobertura ≥ 80 % y captura de pantalla en el README. | 1 |
| Código limpio | Refactor real, nombres claros, sin duplicados ni números mágicos, principios SOLID. | 0,5 |
| **Total** | | **10** |
| Extra: Cucumber | Al menos un escenario ejecutándose con sus steps. | +0,5 |
| Extra: Testcontainers | Una prueba de integración con PostgreSQL en Testcontainers. | +1,0 |

La nota máxima es 10 y para aprobar hace falta un 5.

**Suspenso directo:** el proyecto no compila, hay tests en rojo o el historial no muestra el ciclo TDD.

## Antes de entregar

- [x] `mvn clean verify` termina en `BUILD SUCCESS`.
- [x] El historial de commits muestra las fases rojo, verde y refactor.
- [x] La cobertura en SonarQube es ≥ 80 % y la captura está en este README.
- [x] No hay ningún token ni contraseña en el repositorio.
- [x] Los tests siguen el patrón AAA y tienen nombres que explican el comportamiento.

## Material de referencia del taller

Tenéis las diapositivas subidas en la raíz de este proyecto ;)

| Tema | Diapositivas |
|---|---|
| Tipos de pruebas (unitarias, integración…) | 18 |
| Principios FIRST y patrón AAA | 20–22 |
| Ciclo TDD, dificultades y refactor | 23–29 |
| JUnit 5 (`@ParameterizedTest`, `assertThrows`…) | 40–53 |
| SonarQube y JaCoCo | 55–64 |
| Mockito y test doubles | 67–79 |
| Cucumber y Testcontainers | 80–89 |
| Enunciado y tarea evaluable | 90–92 |

Tienes ejemplos resueltos de Mockito, Cucumber y Testcontainers en la rama `feat/tennis` de este repositorio.

---

# Mi solución

## Resumen

| | |
|---|---|
| Tests | **75 en verde**: 60 unitarios (JUnit 5 + Mockito), 9 escenarios de Cucumber y 6 de integración (3 en memoria y 3 contra PostgreSQL) |
| Cobertura | **100 %** en JaCoCo (143/143 líneas, 20/20 ramas) y en SonarQube, con 0 bugs y 0 *code smells* |
| Historial | 23 commits `red`, 23 `green`, 11 `refactor` y 8 `test` (casos límite) |
| Extra: Cucumber | 9 escenarios ejecutándose con sus steps |
| Extra: Testcontainers | `PostgresOrderRegistryIT`: los servicios reales guardan en un PostgreSQL 16 de verdad levantado en Docker |

## Diseño

```
org.kata.store
├── domain        User, Order (records inmutables) y OrderStatus (enum con la regla de transición)
├── exception     StoreException y sus hijas: una excepción por regla de negocio, con mensaje claro
├── repository    UserRepository, OrderRepository (interfaces = dependencias que se mockean) y RepositoryException
│   ├── inmemory  InMemoryUserRepository, InMemoryOrderRepository (implementaciones reales en memoria)
│   └── jdbc      JdbcUserRepository, JdbcOrderRepository (PostgreSQL) y JdbcClient (conexiones y errores SQL)
└── service       UserService, OrderService (lógica de negocio, reciben los repositorios por constructor)

src/main/resources/db/schema.sql   tablas users y orders, y la secuencia de ids de pedido
```

Decisiones principales:

- **La regla de transición vive en el dominio.** `OrderStatus` sabe cuál es su siguiente estado (`next()`) y si es final
  (`isFinal()`); `Order` la aplica en `advance()` (avanzar) y `moveTo(target)` (cambiar a un estado concreto, que
  solo se permite si es el siguiente). Así saltar, retroceder o tocar un pedido `DELIVERED` es imposible desde
  cualquier punto de entrada. Salió en el refactor `extract status transition to OrderStatus`.
- **Entidades inmutables.** `Order` es un `record`: cambiar de estado devuelve un pedido nuevo, que el servicio guarda.
  Las validaciones están en el constructor compacto, así que no puede existir un `User` o un `Order` inválido.
- **Precio con `BigDecimal`**, no `double`, para no perder céntimos; se valida con `signum()` (sin números mágicos).
- **Ids de pedido generados por el repositorio** (`nextId()`), de modo que en los tests se pueden fijar con un stub.
- **SOLID:** cada servicio tiene una responsabilidad, depende de interfaces (inversión de dependencias) y las
  interfaces solo tienen los métodos que hacen falta (segregación). Las excepciones construyen su propio mensaje.
- **Persistencia intercambiable.** Para añadir PostgreSQL no hubo que tocar ni el dominio ni los servicios: basta con
  pasarles los repositorios JDBC en lugar de los de memoria. Las reglas de negocio siguen en Java; la base de datos
  solo añade una segunda barrera (`NOT NULL`, clave foránea a `users` y `CHECK (price > 0)`).
- **Errores técnicos separados de los de negocio.** Un fallo de la base de datos se envuelve en `RepositoryException`,
  que no hereda de `StoreException`: no es una regla incumplida y no debe confundirse con una.

## Reglas implementadas y dónde se prueban

| Requisito | Test unitario | Otros niveles |
|---|---|---|
| Alta de usuario con id, nombre y apellidos | `UserTest`, `UserServiceTest.shouldSaveNewUser` | IT |
| Nombre y apellidos obligatorios (nulo, vacío o en blanco) | `UserTest` (parametrizados) | — |
| No dos usuarios con el mismo id | `UserServiceTest` | IT, PostgreSQL |
| Un pedido nuevo empieza en `DRAFT` | `OrderTest`, `OrderServiceTest` | Cucumber |
| Solo se crean pedidos de usuarios existentes | `OrderServiceTest` | IT, Cucumber |
| Precio > 0 (0, 0.00, -0.01, negativos, nulo; 0.01 se acepta) | `OrderTest`, `OrderServiceTest` | Cucumber |
| Avanzar al siguiente estado | `OrderTest`, `OrderServiceTest` | IT, Cucumber, PostgreSQL |
| No saltar, no retroceder, no quedarse igual | `OrderTest`, `OrderServiceTest` | Cucumber |
| `DELIVERED` es final | `OrderTest`, `OrderServiceTest` | Cucumber |
| Pedido inexistente | `OrderServiceTest` | PostgreSQL (`findById` vacío) |

En la tabla, *IT* es `OrderRegistryIT` (en memoria) y *PostgreSQL* es `PostgresOrderRegistryIT` (Testcontainers).

## Cómo están hechos los tests

- **AAA** marcado con comentarios `// Arrange`, `// Act`, `// Assert` en todos los tests.
- **Un comportamiento por test** y nombres que lo describen (`shouldNotSkipStatus`, `shouldNotSaveOrderWithInvalidPrice`…).
  Los casos límite se agrupan con `@ParameterizedTest` (`@ValueSource`, `@NullAndEmptySource`, `@CsvSource`, `@EnumSource`).
- **FIRST:** sin estado compartido (cada test crea sus objetos en `@BeforeEach` o en el propio test), sin red,
  ficheros ni reloj, y los tests unitarios tardan unos 2 segundos (casi todo es el arranque de Mockito).
- **Mockito solo para los repositorios**, nunca para la clase bajo prueba, con `MockitoExtension` (strict stubs):
  - *Stub* (`when(...).thenReturn(...)`) para fijar lo que devuelve la dependencia: usuario existente o no, id generado, pedido encontrado.
  - *Mock* (`verify(...)`) solo cuando el comportamiento que se prueba es la interacción: que se guarda el pedido
    correcto o que **no** se guarda nada (`never()`) cuando una regla falla.
- **Integración sin mocks** (`OrderRegistryIT`, con `maven-failsafe-plugin`): servicios reales y repositorios en memoria
  reales. Flujo completo: alta de usuario → pedido → `PROCESSED` → `DISPATCHED` → `DELIVERED`, leyendo el estado final
  del repositorio.
- **Cucumber** (`orders.feature` y `OrderSteps`): los requisitos escritos en Gherkin se ejecutan contra la aplicación real.
  Incluye un `Scenario Outline` con los tres avances de estado y escenarios para cada regla que se rechaza.
- **Testcontainers** (`PostgresOrderRegistryIT`): arranca un `postgres:16-alpine` una sola vez para la clase, crea el
  esquema con `db/schema.sql` y conecta los servicios reales a los repositorios JDBC. Cada test empieza con las tablas
  vacías y la secuencia reiniciada (`TRUNCATE` + `ALTER SEQUENCE ... RESTART` en `@BeforeEach`), así que son
  independientes y repetibles. Comprueba el flujo completo hasta `DELIVERED`, el usuario duplicado y el pedido que no existe.
  Lleva `@Testcontainers(disabledWithoutDocker = true)`: sin Docker se salta en lugar de fallar.
- **Errores de la base de datos** (`JdbcUserRepositoryTest`, `JdbcOrderRepositoryTest`): un *stub* de `DataSource`
  que lanza `SQLException` simula una base de datos caída, y los tests comprueban que cada operación la convierte en
  `RepositoryException` con un mensaje claro y la causa original. Así no hace falta romper un contenedor para probarlo.

## El ciclo TDD en el historial

```bash
git log --oneline --reverse
```

Cada comportamiento sigue `red: <test>` → `green: <test>` → `refactor: <qué mejora>`. Cosas que se ven en el historial:

- Los commits `red` solo tocan tests; el código de producción aparece en el `green` siguiente.
- **Fake it y triangulación:** `green: shouldAdvanceToNextStatus (DRAFT -> PROCESSED)` devuelve `PROCESSED` a fuego;
  el siguiente `red` añade los otros dos avances y obliga a generalizar.
- **Un test que encontró un fallo real:** `red: shouldNotMoveDeliveredOrderToAnyStatus` falló con
  `ArrayIndexOutOfBoundsException`, y el refactor posterior hizo `next()` seguro con `Optional`.
- **Refactors con todo en verde:** extraer validaciones, mover la transición a `OrderStatus`, quitar duplicados en los
  servicios y crear la jerarquía `StoreException`.
- Los commits `test:` añaden casos límite que **ya** pasaban por diseño (precio 0.01, retroceder, no guardar cuando se
  rechaza…). Se marcan aparte para no fingir un rojo que no existió.
- **PostgreSQL también con TDD:** `red: PostgresOrderRegistryIT ...` no compilaba porque los repositorios JDBC no
  existían; `green` añade el esquema y los repositorios; después vienen los casos de usuario duplicado y pedido
  inexistente, y el refactor `extract JDBC boilerplate into JdbcClient` quita el `try/catch` repetido en cada método.

## Cómo ejecutarlo

No hace falta tener Maven instalado: el proyecto incluye el *Maven Wrapper* (usa `mvnw.cmd` en Windows).

| Comando | Qué ejecuta |
|---|---|
| `./mvnw test` | Tests unitarios y escenarios de Cucumber |
| `./mvnw verify` | Lo anterior, las pruebas de integración y el informe de JaCoCo (`target/site/jacoco/index.html`) |

`PostgresOrderRegistryIT` necesita Docker en marcha (la primera vez descarga la imagen `postgres:16-alpine`). Sin
Docker ese test se salta y el resto del build sigue igual.

### Análisis con SonarQube

1. `docker compose up -d` y entrar en http://localhost:9000 (admin / admin la primera vez).
2. *My Account → Security*: generar un token de tipo *User token*.
3. Lanzar el análisis pasando el token por línea de comandos (nunca se guarda en el repositorio):

   ```bash
   ./mvnw clean verify sonar:sonar "-Dsonar.login=TU_TOKEN"
   ```

   El `pom.xml` ya apunta a `target/site/jacoco/jacoco.xml`, así que la cobertura aparece en el proyecto **kata-store**.

## Cobertura local con JaCoCo

![Cobertura con JaCoCo](docs/jacoco.png)

## Mi captura de SonarQube

Análisis de SonarQube 9.9 Community sobre el código completo (*Overall Code*): Quality Gate superado, **100 % de
cobertura** sobre 143 líneas, 0 bugs, 0 vulnerabilidades, 0 *code smells* y 0 % de duplicación.

![Cobertura en SonarQube](docs/sonar.png)
