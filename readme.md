PROGRAMACIÓN IV

Autor: [Hernan Gabriel Varas Guerrero]
Materia: [Programación IV]
Año: 2026-2027

📱 Objetivo Principal

El objetivo principal de la materia Programación IV es el diseño, arquitectura y desarrollo móvil multiplataforma y nativo, abarcando tanto el desarrollo de aplicaciones para smartphones como la creación de los servicios backend y APIs robustas necesarios para su funcionamiento integral.

🚀 Tecnologías del Curso

A lo largo de este espacio académico, exploraremos y trabajaremos con las siguientes tecnologías clave:

Node.js: Entorno de ejecución para JavaScript orientada a la creación de aplicaciones de red escalables y servidores backend eficientes basados en eventos.

NestJS: Framework progresivo de Node.js para construir aplicaciones del lado del servidor (backend) altamente escalables, estructuradas y basadas en TypeScript mediante el uso de arquitectura modular, decoradores e inyección de dependencias.

React Native: Framework de desarrollo móvil creado por Meta que permite construir aplicaciones nativas reales para iOS y Android utilizando JavaScript y React, compartiendo la mayor parte de la lógica de negocio.

Kotlin: Lenguaje de programación moderno, tipado estático y totalmente interoperable con Java, utilizado principalmente como el estándar moderno para el desarrollo de aplicaciones Android nativas.
ShopApp Android — Kotlin + Jetpack Compose

# ShopApp Android — Kotlin + Jetpack Compose

**Estudiante:** Hernán Gabriel Varas Guerrero
**Asignatura:** Programación IV

## Descripción

ShopApp es una tienda en línea para Android, desarrollada paso a paso a partir del tutorial del docente.
Consume el backend ShopAPI (FastAPI) y cubre dos zonas:

- **Cliente:** catálogo con filtros y paginación, detalle de producto, carrito en *BottomSheet* con desglose de IVA,
  checkout que crea el pedido real, historial de pedidos con barra de progreso, perfil con avatar y recuperación de contraseña.
- **Administración (staff):** panel con KPIs y alertas de stock, CRUD de categorías, productos (con restock e imagen),
  pedidos (cambio de estado) y usuarios (roles y activación), y envío de notificaciones por correo.

La interfaz usa **tema claro** (Material 3) y muestra el nombre completo del estudiante en las pantallas principales.

## Tecnologías

- Kotlin 2.0 · Jetpack Compose · Material 3
- Arquitectura por capas (`data`, `domain`, `presentation`) con ViewModels y `StateFlow`
- Hilt (inyección de dependencias) · Navigation Compose
- Retrofit + OkHttp (interceptor JWT con renovación automática de token) · Gson
- DataStore Preferences (persistencia de sesión) · Coil (imágenes)

## Estructura del repositorio

Este repositorio contiene varios trabajos de la materia. **El proyecto de esta entrega es `kotlin_projects/shopapp`.**
La carpeta `kotlin_projects/shopapp_mp` es un ejercicio previo de práctica y no forma parte de la evaluación.

## Cómo ejecutar la aplicación

1. Abrir la carpeta `kotlin_projects/shopapp` con **Android Studio**.
2. En *Settings → Build Tools → Gradle*, elegir **Gradle JDK 17 o 21**.
3. (Opcional) Indicar la URL del backend en `local.properties` (este archivo no se sube a Git):
   ```properties
   API_BASE_URL=https://higuera-fastapi-shopapi.francisco-higuera.site/api/
   ```
   Si no se define, se usa `http://10.0.2.2:8000/api/` (backend local visto desde el emulador).
4. *Sync Project with Gradle Files* y ejecutar en un emulador o dispositivo (API 26+).
5. Para probar la zona de administración se necesita un usuario **staff** del backend (proporcionado por el docente).

## Checkpoints completados

Cada checkpoint tiene su propia rama (`FEATURE-2026-2-11-SHOPAP-CHECKPOINT-XX-...`) integrada a `main`.

| # | Checkpoint | Contenido |
|---|---|---|
| 01 | Setup | Gradle, tema Material 3, modelos de dominio, Hilt |
| 02 | Auth + Interceptores | Retrofit, JWT, DTOs, DataStore, repositorio de categorías |
| 03 | Login y Registro | `AuthViewModel`, pantallas de acceso, sesión persistente |
| 04 | Navegación | `NavGraph`, barra inferior, Home y Catálogo |
| 05 | Carrito | Detalle de producto, carrito, checkout |
| 06 | Órdenes | Historial, detalle con progreso, perfil, tema claro |
| 07 | Administración | Menú lateral y dashboard de KPIs |
| 08 | CRUD Categorías | Lista, formulario, toggle optimista |
| 09 | CRUD Productos | Filtros, formulario, restock |
| 10 | CRUD Pedidos | Filtros y cambio de estado |
| 11 | CRUD Usuarios | Roles, activación, formulario |
| 12 | Subir Imágenes | Foto de producto y avatar |
| 13 | Emails | Recuperación de contraseña y notificaciones |
| 14 | Identificación | Nombre completo en pantallas principales y README |

## Tutorial de referencia

https://francisco-higuera.site/tutorials/shop-app-kotlin

Dart: Lenguaje de programación optimizado para el desarrollo rápido de clientes en cualquier plataforma, creado por Google y utilizado como base principal para el ecosistema Flutter.

Flutter: Kit de desarrollo de interfaz de usuario de código abierto creado por Google para compilar aplicaciones compiladas de forma nativa para móviles, web y escritorio a partir de una única base de código escrita en Dart.
