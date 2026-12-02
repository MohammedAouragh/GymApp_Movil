# GymApp Móvil

> Tu mejor versión empieza hoy.

Aplicación Android para gestionar rutinas de gimnasio y registrar el progreso individual de los usuarios. Desarrollada como proyecto académico de **2.º DAM**, en el módulo de Programación Multimedia y Dispositivos Móviles (PMDM), del CIFP Elorrieta-Erreka Mari.

## Funcionalidades

### Cliente

- Pantalla inicial con logotipo y animaciones.
- Inicio de sesión con «Recordarme» y registro con foto de la cámara (opcional).
- Perfil: modificar los datos y la foto, tema claro u oscuro e idioma (castellano, inglés y árabe).
- Consulta de workouts y filtrado por nivel.
- Vídeos de entrenamiento en YouTube, que se abren fuera de la App con un Intent.
- Listado de ejercicios ordenados, con tipo, descripción, duración estimada y estado de realización.
- Filtrado de ejercicios por tipo.
- Marcado y desmarcado de workouts completos.
- Detalle de ejercicios y gestión secuencial del progreso.
- Actualización del nivel del usuario según los workouts completados.

### Entrenador

- Acceso a una pantalla de gestión reservada al rol de entrenador.
- Gestión de workouts y ejercicios: alta, consulta, modificación y eliminación (con confirmación antes de borrar).

## Tecnologías

| Tecnología | Uso |
| --- | --- |
| Kotlin | Lógica de la aplicación |
| Android Studio | Entorno de desarrollo |
| XML | Diseño de interfaces |
| Room | Persistencia local de datos |
| RecyclerView y Adapter | Listados de workouts y ejercicios |
| Fragments y Navigation Component | Navegación entre pantallas |
| Corrutinas | Operaciones de base de datos fuera del hilo principal |
| SharedPreferences | Sesión, «Recordarme», tema e idioma |
| Intents | Cámara y vídeos de YouTube |
| strings.xml (es, en, ar) | Textos en tres idiomas |
| ObjectAnimator y AnimatorSet | Animaciones de la pantalla inicial |
| Gradle | Compilación y dependencias |
| Git y GitHub | Control de versiones y colaboración |
| Trello | Organización de tareas |

## Estructura del proyecto

```text
GymApp/
└── app/src/main/
    ├── java/es/elorrieta/gymapp/
    │   ├── adapters/       # Adaptadores de RecyclerView
    │   ├── bd/
    │   │   ├── dao/        # Consultas y operaciones de Room
    │   │   ├── entidades/  # Entidades de la base de datos
    │   │   └── GymDatabase.kt
    │   ├── domain/model/   # Clases de apoyo (Nivel del filtro)
    │   ├── fragments/      # Pantallas de la aplicación
    │   └── utils/          # Utilidades compartidas
    └── res/
        ├── drawable/      # Imágenes y recursos gráficos
        ├── layout/        # Interfaces XML
        ├── navigation/    # Grafo de navegación
        ├── values/        # Textos, colores y estilos
        ├── values-en/     # Textos en inglés
        ├── values-ar/     # Textos en árabe
        └── values-night/  # Colores del tema oscuro
```

## Base de datos

La aplicación utiliza Room para almacenar la información localmente.

| Entidad | Descripción |
| --- | --- |
| Usuario | Datos del usuario, rol y nivel |
| Workout | Rutina de entrenamiento |
| Ejercicio | Ejercicio asociado a un workout |
| EjercicioCompletado | Relación entre usuario y ejercicio realizado |
| WorkoutCompletado | Relación entre usuario y workout realizado |

Un workout puede contener varios ejercicios. El progreso se registra de forma independiente para cada usuario.

## Navegación

```mermaid
flowchart TD
    A[Logo] --> B[Login]
    B --> C[Registro]
    B --> D[Workouts]
    D --> E[Perfil]
    D --> F[Ejercicios]
    F --> G[Detalle del ejercicio]
    F --> E
    D --> H[Entrenador]
    H --> I[Gestión de workouts]
    H --> J[Gestión de ejercicios]
    J --> K[Formulario de ejercicio]
```

## Lógica del progreso

Los ejercicios se realizan siguiendo su orden dentro del workout. Al completar un ejercicio, se deben marcar también los anteriores. Al desmarcarlo, se deben desmarcar los posteriores y el workout correspondiente.

El porcentaje de progreso se calcula mediante la siguiente fórmula:

```text
Porcentaje = (Ejercicios completados × 100) / Total de ejercicios
```

Si el workout no contiene ejercicios, el porcentaje es 0 %. El nivel del usuario se revisa según los workouts completados.

## Instalación y ejecución

1. Clonar el repositorio:

   ```bash
   git clone https://github.com/MohammedAouragh/GymApp_Movil.git
   ```

2. Abrir la carpeta `GymApp` con Android Studio.
3. Sincronizar las dependencias de Gradle.
4. Configurar un emulador Android o conectar un dispositivo físico.
5. Ejecutar el módulo `app` mediante **Run**.
6. Entrar con los usuarios de prueba: `cliente` / `1234` o `entrenador` / `1234`.
   Los datos iniciales solo se cargan con la base de datos vacía: si se cambian, hay que desinstalar la app.

## Estado del proyecto

Versión completa para la entrega del Sprint 2 (4/12/2026). Están implementadas todas las pantallas del reto: logo, login, registro, workouts, ejercicios, detalle del ejercicio, perfil y gestión del entrenador, en castellano, inglés y árabe y con tema claro y oscuro.

## Equipo de desarrollo

- Hanae
- Hajar
- Mohamed
- Rodny

---

**GymApp Móvil — 2.º DAM | PMDM | Curso 2026–2027**
