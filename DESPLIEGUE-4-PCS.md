# Despliegue distribuido en 4 PCs

Cada carpeta en la raíz está lista para copiarse a su PC correspondiente (incluye código fuente, `mvnw`, JAR compilado y script de arranque):

| Carpeta | PC | Componentes | Puertos a abrir en Firewall |
|---|---|---|---|
| `PC1-BD-Config` | PC 1 (Principal) | MySQL (`ejemplo`) + `config-server` | `3306`, `8888` |
| `PC2-Microservicios` | PC 2 | `ServicioLigasyEquipos` (`8081`) + `ServicioPartidos` (`8084`) | `8081`, `8084` |
| `PC3-Microservicios` | PC 3 | `ServicioLigasyEquipos` (`8083`) + `ServicioPartidos` (`8085`) | `8083`, `8085` |
| `PC4-Eureka-Gateway` | PC 4 | `eureka` (`8761`) + `GatewayFutbol` (`8080`) | `8761` (`8080` opcional) |

## Requisitos previos en red
1. Todas las PCs en la misma red local (perfil **Red privada** en Windows) y Java 21+ instalado.
2. En **PC 1**, MySQL debe aceptar conexiones remotas (`bind-address=0.0.0.0` en `my.ini` y un usuario como `'futbol'@'%'` con permisos sobre `ejemplo`).

## Orden de ejecución
1. **PC 1**: ejecutar `.\iniciar-pc1.ps1` (toma nota de la IP mostrada).
2. **PC 4**: ejecutar `.\iniciar-pc4.ps1 -IpPC1 <IP_PC1>` (toma nota de la IP de PC 4; ahí mismo puedes abrir `http://localhost:8761` y `http://localhost:8080`).
3. **PC 2**: ejecutar `.\iniciar-pc2.ps1 -IpPC1 <IP_PC1> -IpPC4 <IP_PC4> -DbUser <usuario> -DbPassword <clave>`.
4. **PC 3**: ejecutar `.\iniciar-pc3.ps1 -IpPC1 <IP_PC1> -IpPC4 <IP_PC4> -DbUser <usuario> -DbPassword <clave>`.

Si ejecutas los scripts sin parámetros, te pedirán las IPs interactivamente y detectarán la IP local automáticamente.
