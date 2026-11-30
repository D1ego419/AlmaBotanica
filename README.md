# Alma Botánica 🌿

Aplicación móvil para Android desarrollada en Java orientada a la gestión de un catálogo de plantas, control de inventario y administración de usuarios mediante Firebase.

## 🚀 Características Principales

- **Autenticación de Usuarios:** Inicio de sesión y gestión segura de usuarios con Firebase Authentication.
- **Catálogo de Plantas:** Visualización de fichas de plantas con detalles (nombre, descripción, stock, estado, etc.) e imágenes almacenadas en Firebase Storage.
- **Gestión de Inventario:** Permite añadir, editar y consultar plantas.
- **Reportes y Control:** Módulo para identificar y reportar plantas inactivas o fuera de stock.
- **Administración:** Panel de gestión de usuarios y roles.

## 🛠️ Tecnologías y Arquitectura

- **Lenguaje:** Java
- **Plataforma:** Android (Min SDK: 26, Compile SDK: 37)
- **Base de Datos y Backend:** Firebase Firestore, Firebase Storage, Firebase Auth
- **Interfaz de Usuario:** Vistas XML tradicionales con componentes de Material Design.

## ⚙️ Configuración del Proyecto

1. Clonar el repositorio.
2. Asegurarse de contar con el archivo de configuración de Firebase (`google-services.json`) ubicado en el directorio `app/`.
3. Sincronizar el proyecto con Gradle en Android Studio.
4. Ejecutar la aplicación en un emulador o dispositivo físico con Android 8.0 (API 26) o superior.
