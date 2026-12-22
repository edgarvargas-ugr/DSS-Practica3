# DSSShop

**Repositorio:** [https://github.com/edgarvargas-ugr/DSS-Practica3](https://github.com/edgarvargas-ugr/DSS-Practica3)

Aplicación Android (Java, vistas XML) de comercio electrónico que consume la API REST desarrollada en la Práctica 1 (Spring Boot) e integra Google Maps.

Práctica 3 · Desarrollo de Sistemas Basados en Componentes y Servicios · Máster Universitario en Ingeniería Informática · Universidad de Granada · Curso 2026/27

## Arquitectura

![Arquitectura de DSSShop](imagenesReadme/arquitectura.png)

La app integra dos servicios independientes: el backend REST de la Práctica 1, mediante Retrofit, y Google Maps Platform. Los productos y las tiendas se guardan en el backend; en la app, el carrito se guarda en el dispositivo (SharedPreferences) y la sesión de administrador solo vive en memoria.

## Funcionalidades

- **Catálogo** de productos con imagen, nombre y precio (RecyclerView).
- **Buscador** por nombre o por rango de precios (mínimo y máximo), con botón «Limpiar».
- **Carrito**: añadir y quitar productos, cantidades y total (se conserva al cerrar la app).
- **Checkout** con usuario y contraseña (HTTP Basic), confirmación del pedido y mensajes de error.
- **Mapa** con las tiendas del backend, la ubicación del usuario, la distancia a cada una y las indicaciones con Google Maps.
- **Gestión de productos** solo para administradores: crear, editar y eliminar productos, con validación de permisos.
- **Gestión de tiendas físicas** solo para administradores: crear, editar y eliminar tiendas, con validación de permisos.

## Requisitos

| Componente | Versión |
|---|---|
| Android Studio | Compatible con Android Gradle Plugin 9.5.1 y Gradle 9.6.0, con el SDK 37 instalado |
| Dispositivo | Emulador con Google Play Services (referencia: Pixel 8, API 35) o móvil con Android 8.0 (API 26) o superior |
| Backend | Proyecto Spring Boot de la Práctica 1 (JDK 21), en el puerto 8080 |
| Google Maps | API key con «Maps SDK for Android» habilitado |

## Instalación y ejecución

### 1. Arrancar el backend

Comprobar que responde - Practica 1: `curl http://localhost:8080/api/product`

### 2. Configurar la clave de Google Maps

1. En Google Cloud Console, habilitar **Maps SDK for Android** y comprobar que el proyecto tiene una cuenta de facturación activa.
2. Obtener la huella SHA-1 de depuración:
   ```bash
   .\gradlew.bat signingReport
   ```
3. Restringir la API key a la app Android `es.ugr.dss.dssshop` con esa SHA-1 y a la API «Maps SDK for Android».
4. Añadir la clave en `local.properties`, en la raíz del proyecto. Ese archivo no se sube al repositorio.
   ```properties
   MAPS_API_KEY=su_clave_de_google_maps
   ```

`app/build.gradle.kts` lee la clave y la inyecta en el manifiesto con `manifestPlaceholders`. Si falta, el mapa se ve gris.

### 3. Dirección del backend

Se define en `app/src/main/java/es/ugr/dss/dssshop/api/ApiClient.java` (`BASE_URL`):

| Escenario | BASE_URL |
|---|---|
| Emulador (por defecto) | `http://10.0.2.2:8080/` |
| Dispositivo físico en la misma red | `http://<IP-del-equipo>:8080/` |

### 4. Compilar y ejecutar

Abrir la carpeta del proyecto en Android Studio, esperar a que Gradle sincronice, elegir el emulador o el dispositivo y pulsar **Run**. También se puede compilar desde la terminal:

```bash
.\gradlew.bat assembleDebug     # genera app/build/outputs/apk/debug/app-debug.apk
```

### Usuarios de prueba (definidos en el backend)

| Usuario | Contraseña | Rol | Puede |
|---|---|---|---|
| admin | admin | ADMIN | Comprar y gestionar productos y tiendas |
| user | user | USER | Comprar |
| user2 | user2 | USER | Comprar |

## Dependencias

| Dependencia | Versión | Uso |
|---|---|---|
| `com.squareup.retrofit2:retrofit` | 2.11.0 | Cliente HTTP para consumir la API REST |
| `com.squareup.retrofit2:converter-gson` | 2.11.0 | Conversión JSON ↔ objetos Java (Gson) |
| `androidx.recyclerview:recyclerview` | 1.4.0 | Listas del catálogo, el carrito y la gestión de productos y tiendas |
| `com.google.android.gms:play-services-maps` | 19.2.0 | Google Maps (SupportMapFragment) |
| `com.google.android.gms:play-services-location` | 21.3.0 | Ubicación del usuario |
| `com.github.bumptech.glide:glide` | 4.16.0 | Carga de las imágenes de los productos por URL |
| AppCompat, Material, ConstraintLayout | 1.6.1 · 1.10.0 · 2.1.4 | Interfaz |

Permisos declarados: `INTERNET`, `ACCESS_FINE_LOCATION` y `ACCESS_COARSE_LOCATION`. `usesCleartextTraffic="true"` está activado solo para el desarrollo con el servidor HTTP local.

## Estructura del proyecto

Las pantallas (Activities) llaman a la API con `ApiClient.getProductApi()` (productos y pedidos) y `ApiClient.getStoreApi()` (tiendas) de forma asíncrona (`enqueue`), y los resultados se muestran con un Adapter en un RecyclerView o, en el caso de las tiendas, también como marcadores en el mapa.

![Diagrama de clases](imagenesReadme/diagrama_clases.png)

## Endpoints de la API utilizados

| Método y ruta | Acceso | Descripción |
|---|---|---|
| `GET /api/product` | Público | Lista todos los productos: `[{id, nombre, precio, urlImagenProducto}]` |
| `GET /api/product/busqueda` | Público | Búsqueda por `?nombre=` (contiene, sin distinguir mayúsculas) o por rango `?precioMenor=&precioMayor=`. Si se envía nombre, se ignora el precio |
| `GET /api/tiendas` | Público | Lista las tiendas: `[{id, nombre, direccion, latitud, longitud}]` |
| `POST /api/orders` | ADMIN o USER | Procesa un pedido `{items:[{productId, quantity}]}` y devuelve `{orderId, status, total}` |
| `POST /api/product` | ADMIN | Crea un producto (201) |
| `PUT /api/product/{id}` | ADMIN | Actualiza un producto (200 o 404) |
| `DELETE /api/product/{id}` | ADMIN | Elimina un producto (202 o 404) |
| `POST /api/tiendas` | ADMIN | Crea una tienda (201) |
| `PUT /api/tiendas/{id}` | ADMIN | Actualiza una tienda (200 o 404) |
| `DELETE /api/tiendas/{id}` | ADMIN | Elimina una tienda (202 o 404) |
| `GET /admin/ping` | ADMIN | Valida las credenciales al entrar a la gestión: 200 válida, 401 contraseña errónea, 403 sin rol de administrador |

Ejemplo de pedido:

```http
POST /api/orders
Authorization: Basic dXNlcjp1c2Vy
Content-Type: application/json

{ "items": [ { "productId": 2, "quantity": 1 }, { "productId": 11, "quantity": 1 } ] }
```

```json
{ "orderId": 1001, "status": "CONFIRMED", "total": 25.1 }
```

## Ejemplos de uso

- **Buscar:** escribir parte del nombre (por ejemplo, «que») y pulsar «Buscar», o indicar «Precio mín.» y/o «Precio máx.» usando punto decimal (5.5). «Limpiar» vuelve a mostrar el catálogo completo.
- **Comprar:** «Añadir al carrito» → «Go to the cart» → «Checkout» → usuario `user` / `user` → «Order confirmed».
- **Gestionar:** «Admin products» → `admin` / `admin` → «Add new product», «Edit» o «Delete». «Close edit and back» cierra la sesión. «Admin stores» funciona igual para las tiendas físicas.
- **Mapa:** «Go to Map» muestra las tiendas y cuántas hay disponibles, con la primera seleccionada; al pulsar una se ve su distancia, y al pulsar la ventana de información se abre la navegación de Google Maps.

## Capturas de las pruebas

Capturas tomadas durante la ejecución de las pruebas en el emulador, en el orden de uso de la app: catálogo, buscador, carrito, checkout, mapa, gestión de productos, gestión de tiendas y error sin conexión.

<p>
<img src="imagenesReadme/01_catalogo.png" width="180" alt="Catálogo">
<img src="imagenesReadme/02_buscar_precio.png" width="180" alt="Búsqueda por precio">
<img src="imagenesReadme/03_sin_resultados.png" width="180" alt="Búsqueda sin resultados">
<img src="imagenesReadme/04_carrito.png" width="180" alt="Carrito">
</p>
<p>
<img src="imagenesReadme/05_checkout.png" width="180" alt="Checkout">
<img src="imagenesReadme/06_pedido_confirmado.png" width="180" alt="Pedido confirmado">
<img src="imagenesReadme/07_mapa.png" width="180" alt="Mapa con las tiendas">
<img src="imagenesReadme/13_mapa_otra_tienda.png" width="180" alt="Distancia a otra tienda">
</p>
<p>
<img src="imagenesReadme/08_indicaciones.png" width="180" alt="Indicaciones">
<img src="imagenesReadme/09_login_admin.png" width="180" alt="Login de administrador">
<img src="imagenesReadme/10_gestion.png" width="180" alt="Gestión de productos">
<img src="imagenesReadme/11_formulario.png" width="180" alt="Formulario de producto">
</p>
<p>
<img src="imagenesReadme/14_gestion_tiendas.png" width="180" alt="Gestión de tiendas">
<img src="imagenesReadme/15_formulario_tienda.png" width="180" alt="Formulario de tienda">
<img src="imagenesReadme/16_tienda_creada.png" width="180" alt="Tienda creada">
<img src="imagenesReadme/12_sin_conexion.png" width="180" alt="Error de conexión">
</p>

## Documentación

Los documentos de la entrega van en el ZIP de documentación:

- **Manual de usuario:** uso de la aplicación con capturas de pantalla.
- **Documentación técnica:** arquitectura, diagramas de clases y de secuencia, flujo de datos, autenticación y autorización.
- **Plan y ejecución de pruebas:** 60 casos de prueba manuales con resultados y capturas (60 superados).
