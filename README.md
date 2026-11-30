# Fútbol Web con Eureka y microservicios

| Aplicación | Puerto | Responsabilidad | Base MySQL predeterminada |
|---|---|---|---|
| config-server | 8888 | Configuración centralizada desde Git (`config-repo/`) | Ninguna |
| eureka | 8761 | Registro y descubrimiento | Ninguna |
| GatewayFutbol | 8080 | HTML, CSS, JavaScript y rutas HTTP con `lb://` | Ninguna |
| ServicioLigasyEquipos | 8081 / 8083 | Ligas, equipos y pertenencia a ligas (2 réplicas) | ejemplo |
| ServicioPartidos | 8084 | Registrar resultados, consultar partidos y calcular clasificación | ejemplo |

Java 21 o superior. Se mantienen Spring Boot 4.1.1 y Spring Cloud 2025.1.3, como en Eureka.
`ServicioLigasyEquipos` admite múltiples réplicas usando el puerto dinámico (`PORT` o `--server.port=8083`). Cada aplicación tiene su propio `pom.xml` y puede abrirse y ejecutarse en el IDE.

## Datos existentes

Ambos microservicios utilizan la base original `ejemplo`, con responsabilidades separadas:
- ServicioLigasyEquipos accede a las tablas `liga` y `equipo`.
- ServicioPartidos es el único que lee y escribe `partido`; calcula también la clasificación.
- GatewayFutbol solo sirve la web y reenvía HTTP; no tiene datasource ni repositorios JPA.

Partidos tiene `ddl-auto=validate`: comprueba el esquema existente sin modificarlo.
La entidad Partido se mapea explícitamente a `partido` y respeta las columnas anulables del SQL original.
Las clases Liga y Equipo de Partidos son contratos JSON; sus datos se consultan por HTTP.
Las claves foráneas existentes en MySQL se conservan.

El script `database/migrar-partidos.sql` quedó desactivado. La base secundaria de la migración anterior
no se usa con la configuración predeterminada y no se combina con la original.
Si hay una variable DB_URL o un argumento --spring.datasource.url, debe apuntar también a `ejemplo`.
No ejecutar de nuevo el SQL original sobre los datos actuales: contiene DROP TABLE.

Los servicios permiten configurar `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` y `EUREKA_URL` mediante variables de entorno.
`DB_URL` es una URL JDBC completa y puede ser diferente para cada proceso. Las bases pueden estar en la misma instancia MySQL.
Se conserva la credencial local previa como valor predeterminado. En otros entornos configurar credenciales propias y permisos limitados a la base correspondiente.

## Arranque

1. Iniciar MySQL con la base original ejemplo y sus tablas existentes.
2. Iniciar `config-server` (`8888`), que lee `config-repo/` desde el repositorio Git configurado (`CONFIG_GIT_URI`, predeterminado `https://github.com/lava-reefnotw2/futbolweb.git`, rama `main`).
3. Iniciar `eureka` y abrir http://localhost:8761.
4. Iniciar `ServicioLigasyEquipos` en `8081` y una segunda réplica en `8083` (`--server.port=8083`), junto con `ServicioPartidos` (`8084`).
5. Iniciar `GatewayFutbol` (`8080`).
6. Esperar a que Eureka muestre `SERVICIO-LIGAS-EQUIPOS` (2 instancias), `SERVICIO-PARTIDOS` y `GATEWAY-FUTBOL` en estado UP.
7. Abrir http://localhost:8080. La página debe abrirse a través del gateway, no como archivo local.

En cada carpeta se puede ejecutar `./mvnw.cmd spring-boot:run` desde Windows con JAVA_HOME apuntando a Java 21 o superior.
Para compilar y probar los cuatro proyectos juntos, desde GatewayFutbol ejecutar `./mvnw.cmd -f ../pom.xml verify`.
También se pueden iniciar los cuatro JAR compilados desde la raíz con `./iniciar.ps1`; los logs quedan en `logs/`.
Eureka y los clientes tardan unos segundos en registrar y actualizar su catálogo; al arrancar puede ser necesario esperar a la siguiente actualización.

## Qué ocurre en la página

```mermaid
flowchart LR
    Navegador -->|HTML, CSS, JS y /api/...| Gateway[Gateway :8080]
    Gateway -->|ligas y equipos| Ligas[ServicioLigasyEquipos :8081 / :8083]
    Gateway -->|partidos y clasificación| Partidos[ServicioPartidos :8084]
    Partidos -->|API: participantes y validación| Ligas
    Ligas --> Catalogo[(MySQL ejemplo)]
    Partidos --> Resultados[(MySQL ejemplo: tabla partido)]
    Gateway -. se registra .-> Eureka[Eureka :8761]
    Partidos -. descubre direcciones .-> Eureka
    Ligas -. se registra .-> Eureka
```

Eureka funciona como directorio: las respuestas de las APIs no pasan a través de Eureka.
Tanto `GatewayFutbol` (`lb://servicio-ligas-equipos` y `lb://servicio-partidos`) como `ServicioPartidos` (`http://servicio-ligas-equipos`) usan Spring Cloud LoadBalancer con Eureka para balancear peticiones entre instancias activas.
`ServicioLigasyEquipos` incluye la cabecera `X-Instancia-Puerto` en sus respuestas para identificar qué réplica (`8081` u `8083`) atendió la consulta.
Para esta ejecución local, Eureka, el gateway y ambos microservicios configuran
`eureka.instance.hostname=localhost` y `eureka.instance.prefer-ip-address=false`.
Así las instancias se anuncian con `localhost` y su puerto.
Después de cambiar estas propiedades hay que reiniciar las aplicaciones; si se ejecutan JAR, recompilarlos primero.

| Acción visible | Petición al gateway | Destino |
|---|---|---|
| Mostrar las ligas o llenar el selector | GET /api/ligas | Ligas y Equipos |
| Llenar los selectores local y visitante | GET /api/ligas/{id}/equipos | Ligas y Equipos |
| Mostrar resultados de la liga | GET /api/partidos/liga/{id} | Partidos |
| Mostrar tabla de posiciones | GET /api/clasificacion/liga/{id} | Partidos |
| Guardar el formulario de resultado | POST /api/partidos | Partidos |

El JavaScript usa rutas relativas. En la pestaña Red/Network del navegador todas las peticiones aparecen en el puerto 8080.
El salto hacia las réplicas de `servicio-ligas-equipos` (`8081` / `8083`) o `servicio-partidos` (`8084`) ocurre en el gateway usando `lb://servicio-ligas-equipos` y `lb://servicio-partidos` (configurado en `config-repo/gateway-futbol.properties` y como respaldo en `GatewayFutbol/src/main/resources/application.properties`), resolviendo las instancias activas mediante Eureka.
Se conserva la ruta y el método HTTP: el gateway también reenvía el cuerpo JSON del POST y la respuesta 201 del servicio.

Al guardar, Partidos comprueba que los equipos existen, que son distintos, que pertenecen a la liga y que los goles no son negativos.
Para validar los equipos y la liga, usa un RestClient con balanceo hacia `http://servicio-ligas-equipos`.
Después persiste los identificadores y el marcador. La respuesta mantiene `local.nombre` y `visitante.nombre`, que la web ya esperaba.
El navegador vuelve a consultar partidos y clasificación, por eso cambian ambas tablas después del guardado.

Para la clasificación, Partidos pide todos los equipos de la liga, incluyendo los que aún no jugaron,
lee los resultados de ejemplo.partido y calcula puntos (3 victoria, 1 empate), goles y posiciones.
No se guarda una tabla de clasificación ni se recalcula en JavaScript.
Si Ligas y Equipos no está disponible, estas operaciones dependientes muestran error; no se genera una clasificación con datos incompletos.

## Comprobaciones

Las pruebas del gateway utilizan servidores HTTP de prueba y rutas HTTP directas para verificar las rutas GET,
los parámetros, el cuerpo POST y el estado 201 sin depender de Eureka ni de MySQL.
Ligas y Equipos se prueba con H2 y peticiones HTTP reales. Las reglas de registro y clasificación se prueban con repositorios simulados.
Las pruebas no escriben partidos de ejemplo en la base de datos real.

Verificación local realizada el 20/10/2026: 12 pruebas aprobadas entre los cuatro proyectos;
6 ligas y 48 equipos conservados; 4 partidos copiados a la base de Partidos.
Se comprobaron desde el gateway las consultas de partidos y clasificación de las seis ligas y el rechazo HTTP 400 de un partido con equipos iguales.
El POST válido con respuesta 201 se verificó con H2, sin agregar resultados a los datos reales.
