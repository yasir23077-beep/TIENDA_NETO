# Diagramas del sistema

Los diagramas se expresan con Mermaid para que GitHub y visores compatibles los presenten como gráficos. Se basan en `compose.yaml`, los controladores y entidades actuales.

## 1. Arquitectura de ejecución

```mermaid
flowchart LR
    U[Usuario en navegador] -->|HTTP localhost:5174| N[Nginx / frontend]
    N -->|Archivos React compilados| U
    N -->|Proxy /api/*| B[Backend Spring Boot :8080]
    B -->|JDBC por red Compose| D[(MariaDB :3306)]
    D --- V[(Volumen mariadb_data)]
    U -. confirmación biométrica opcional .-> Z[Conector ZK local Windows :8765]
    Z -. verificación local .-> S[Sensor ZK]
    B -. valida contraseña y permisos .-> B
```

El navegador accede a los puertos publicados del host. Los nombres `backend` y `database` se usan entre contenedores. El conector biométrico corre fuera de Docker y solo en el equipo Windows que tiene el sensor.

## 2. Casos de uso y perfiles

```mermaid
flowchart LR
    Cajero[Actor: Cajero]
    Lider[Actor: Líder]
    Encargado[Actor: Encargado]
    Sistema((Sistema de ventas NETO))

    Cajero --> V[Registrar venta]
    Cajero --> H[Consultar historial y resumen]
    Cajero --> C[Consultar productos y sucursales]
    Cajero --> U[Consultar/administrar cuentas permitidas]
    Lider --> V
    Lider --> H
    Lider --> C
    Lider --> P[Administrar productos y sucursales]
    Lider --> I[Registrar movimientos de inventario]
    Lider --> A[Editar, devolver o cancelar ventas]
    Encargado --> P
    Encargado --> I
    Encargado --> A
    Encargado --> U2[Administrar usuarios]
    Encargado --> B[Consultar bitácora]

    V --> Sistema
    H --> Sistema
    C --> Sistema
    U --> Sistema
    P --> Sistema
    I --> Sistema
    A --> Sistema
    U2 --> Sistema
    B --> Sistema
```

Las acciones concretas dependen de las reglas implementadas en frontend y backend. Las operaciones sensibles pueden pedir contraseña; el conector ZK agrega una verificación local cuando está disponible.

## 3. Modelo de datos

```mermaid
erDiagram
    PRODUCTO {
        bigint id PK
        string codigo UK
        string nombre UK
        string categoria
        decimal precio
        boolean activo
    }
    SUCURSAL {
        bigint id PK
        string codigo UK
        string nombre
        boolean activa
    }
    EXISTENCIA {
        bigint id PK
        bigint producto_id FK
        bigint sucursal_id FK
        int cantidad
        bigint version
    }
    MOVIMIENTO_INVENTARIO {
        bigint id PK
        bigint producto_id FK
        bigint sucursal_id FK
        string tipo
        int cantidad
        int existencia_resultante
        string usuario
        string motivo
        datetime fecha
    }
    VENTA {
        bigint id PK
        string folio
        bigint producto_id
        string producto
        int cantidad
        decimal precio_unitario
        decimal total
        datetime fecha
        string sucursal
        string forma_pago
        string estado
        int cantidad_devuelta
    }
    USUARIO_SISTEMA {
        bigint id PK
        string username UK
        string password_hash
        string nombre
        string rol
        boolean activo
    }
    AUDITORIA {
        bigint id PK
        datetime fecha
        string usuario
        string rol
        string accion
        string entidad
        bigint entidad_id
        string sucursal
    }

    PRODUCTO ||--o{ EXISTENCIA : tiene
    SUCURSAL ||--o{ EXISTENCIA : mantiene
    PRODUCTO ||--o{ MOVIMIENTO_INVENTARIO : afecta
    SUCURSAL ||--o{ MOVIMIENTO_INVENTARIO : registra
```

**Nota sobre ventas:** el diagrama refleja las columnas actuales, no un diseño idealizado. Cada fila de `VENTA` representa un producto vendido; productos de un mismo cobro pueden compartir `folio`. Aunque la entidad almacena `producto_id` y el nombre de sucursal, esos campos de `Venta` son escalares en el modelo Java actual, no relaciones JPA declaradas. Las líneas de relación del diagrama muestran relaciones JPA explícitas para existencias y movimientos, no claves foráneas de venta.

## 4. Recorrido de una venta

```mermaid
sequenceDiagram
    actor Cajero
    participant Web as React en navegador
    participant Nginx
    participant API as Spring Boot
    participant DB as MariaDB
    Cajero->>Web: Selecciona sucursal, productos y pago
    Web->>Nginx: POST /api/ventas/lote
    Nginx->>API: Reenvía solicitud y sesión/CSRF
    API->>API: Valida sesión, rol, datos y existencias
    API->>DB: Guarda renglones de venta y actualiza existencias
    DB-->>API: Confirma transacción
    API-->>Web: Folio y resultado
    Web-->>Cajero: Muestra confirmación y prepara ticket
    Cajero->>Web: Pulsa Imprimir último ticket
    Web-->>Cajero: Abre diálogo de impresión del navegador
```

