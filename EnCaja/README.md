# EnCaja 1.2

App Android de control de caja por turno. Funciona 100% offline: los datos quedan en el
teléfono (SQLite/Room) y se comparten cuando vos querés.

## Qué cambió respecto de la 1.1

**Arreglos que impedían compilar**
- Faltaba `buildFeatures { compose = true }`: sin eso el proyecto no compilaba.
- Faltaba `gradle.properties` con `android.useAndroidX=true`.
- Faltaban `strings.xml`, ícono de la app, `themes.xml` y el plugin KSP declarado en la raíz.
- Java/Kotlin sin configurar (ahora 17).

**Funcionalidad nueva**
- **Arqueo automático**: caja esperada = apertura + ventas en efectivo + ingresos − egresos.
  La diferencia contra lo contado se muestra en vivo, antes de cerrar, y queda guardada.
- **Anulación de ventas**: la venta no se borra, queda marcada como ANULADA y sale del total.
- **Historial** por turno con filtro (hoy / 7 / 30 días / año) y detalle de cada turno cerrado.
- **Resumen para WhatsApp**: al cerrar, se genera el texto del cierre listo para mandar.
- **Exportación CSV** por turno (se abre en Excel o Sheets).
- **Movimientos de caja** con tipo Ingreso además de Gasto, Proveedor y Retiro,
  descripción obligatoria y posibilidad de borrar el último cargado mal.
- **PIN de encargado** (por defecto `1234`) para Gestión, Historial y Ajustes: el empleado
  cobra pero no ve los totales ni cierra.
- **Ajustes**: nombre del negocio, empleados, turnos, categorías, montos rápidos y PIN,
  editables desde la app (antes estaban fijos en el código).
- Teclado numérico más grande, montos rápidos (+500, +1000…), importes con formato $ 1.234,56,
  botón atrás del teléfono funcionando y la caja abierta se recupera si se cierra la app.

**Datos**
- Migración 1→2 escrita a mano: si ya hay turnos cargados con la 1.1, no se pierden.

## Cómo obtener el APK instalable

### Opción A — GitHub (no hace falta instalar nada)
1. Creá un repositorio nuevo en GitHub y subí esta carpeta completa.
2. Entrá a la pestaña **Actions**: el workflow "Compilar APK" arranca solo.
3. Cuando termina (unos 5 minutos), abrí la ejecución y descargá el artefacto **EnCaja-apk**.
4. Pasá el `app-debug.apk` al teléfono e instalalo (hay que permitir "orígenes desconocidos").

### Opción B — Android Studio
1. Abrí la carpeta con *Open* (Android Studio agrega el Gradle wrapper solo).
2. `Build > Build Bundle(s)/APK(s) > Build APK(s)`.

El APK es de tipo *debug*: se instala y funciona, pero no sirve para publicar en Play Store.
Para eso hay que generar una clave de firma.

## Uso diario
Empleado → turno → dinero inicial → **Abrir caja**.
Cobrar con NUEVA VENTA (importe, categoría, medio de pago).
Gastos y retiros con MOVIMIENTO DE CAJA.
Al terminar: GESTIÓN / CIERRE → PIN → contar la plata → CERRAR CAJA → compartir el resumen.

## Pendiente para una 1.3
- Firma de release y actualización desde el propio teléfono.
- Backup automático (Drive) y unificación de varios locales.
- Productos con precio y stock, si querés pasar de "importe suelto" a catálogo.
