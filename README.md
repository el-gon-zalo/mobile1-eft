# LA TIENDITA - EFT


DESCRIPCIÓN

Aplicación Android que simula una tienda de productos para mascotas. El
usuario se registra, inicia sesión, busca productos en el catálogo, arma su
pedido y finaliza la compra. 


TECNOLOGÍAS

- Kotlin y Android Studio
- Jetpack Compose y Material 3
- Navigation Compose
- ViewModel y estado con mutableStateOf
- Corrutinas
- Intents (comunicación entre activities)
- Content Provider
- Broadcast Receiver
- Notificaciones (NotificationManagerCompat)


FUNCIONALIDADES

- Registro de cliente con validación de nombre, apellido, RUT, correo,
  teléfono y clave.
- Inicio de sesión con correo y clave.
- Recuperación de clave (demostrativa): verifica correo y clave actual, exige
  que la nueva sea distinta de la anterior y que coincida con su repetición.
- Catálogo con precio, categoría, stock y promociones, con buscador por
  nombre o categoría.
- Pedido tipo carrito con control de stock, límite de productos y cálculo
  del total con descuentos.
- Edición de todos los datos del usuario, validados con las mismas reglas
  del registro.
- Notificaciones al comprar un pedido y al modificar los datos del usuario
  (en Android 13 o superior se solicita el permiso POST_NOTIFICATIONS).
- Content Provider de solo lectura que expone los pedidos finalizados,
  protegido con un permiso propio.
- Broadcast Receiver que muestra una alerta al conectarse a una red Wi-Fi,
  simulando la sincronización de pedidos (registrado desde el código, funciona
  mientras la app está activa).


PANTALLAS Y RUTAS

Navegación dentro de MainActivity (Navigation Compose):

  login       Inicio de sesión (pantalla inicial)
  recuperar   Recuperación de clave
  catalogo    Catálogo de productos con buscador
  pedido      Carrito y finalización de la compra
  usuario     Modificación de los datos del usuario (solo tras iniciar sesión)

Fuera de la navegación:

  RegistroActivity   Formulario de registro, abierto con un Intent
                     desde el login o el menú

El menú superior deshabilita Productos, Pedido y Mis datos hasta iniciar
sesión, y deshabilita Login una vez iniciada.


CONTENT PROVIDER

  URI:      content://com.latiendita.provider/pedidos
  Permiso:  com.latiendita.permission.LEER_PEDIDOS (lectura)
  Columnas: _id, cliente, productos, total


ESTRUCTURA DEL PROYECTO

app    MainActivity, RegistroActivity, PedidosProvider, WifiReceiver,
       Notificador y manifiesto
data   Entidades (Cliente, Producto, Pedido) y repositorios
ui     Pantallas, navegación y TiendaViewModel
utils  Validaciones, manejo de excepciones y formatos


EJECUCIÓN

1. Clonar el repositorio.
2. Abrir el proyecto en Android Studio y esperar la sincronización de Gradle.
3. Ejecutar el módulo app en un emulador o dispositivo Android.
4. Registrarse, iniciar sesión y probar el flujo de compra.

NOTAS:

No posee base de datos asociada, por lo que toda la información se descarta al cerrar la app.
