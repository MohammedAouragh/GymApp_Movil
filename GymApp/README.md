# GymApp Móvil

> Tu mejor versión empieza hoy.

Aplicación Android para gestionar rutinas de gimnasio y registrar el progreso individual de los usuarios. Desarrollada como proyecto académico de **2.º DAM**, en el módulo de Programación Multimedia y Dispositivos Móviles (PMDM), del CIFP Elorrieta-Erreka Mari.

## Funcionalidades

### Cliente

- Pantalla inicial con logotipo y animaciones.
- Inicio de sesión, registro y acceso al perfil.
- Consulta de workouts y filtrado por nivel.
- Acceso a vídeos de entrenamiento.
- Listado de ejercicios ordenados, con tipo, descripción, duración estimada y estado de realización.
- Filtrado de ejercicios por tipo.
- Marcado y desmarcado de workouts completos.
- Detalle de ejercicios y gestión secuencial del progreso.
- Actualización del nivel del usuario según los workouts completados.

### Entrenador

- Acceso a una pantalla de gestión reservada al rol de entrenador.
- Gestión de workouts y ejercicios (alta, consulta, modificación y eliminación), prevista en el alcance del reto.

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
| SharedPreferences | Datos de sesión |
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
    │   ├── fragments/      # Pantallas de la aplicación
    │   └── utils/          # Utilidades compartidas
    └── res/
        ├── drawable/      # Imágenes y recursos gráficos
        ├── layout/        # Interfaces XML
        ├── navigation/    # Grafo de navegación
        └── values/        # Textos, colores y estilos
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

## Estado del proyecto

Proyecto académico en desarrollo. Queda pendiente verificar la integración completa de las funcionalidades, el cálculo dinámico del porcentaje de progreso y las pruebas finales de acuerdo con la rúbrica del reto.

## Equipo de desarrollo

- Hanae
- Hajar
- Mohamed
- Rodny

---

**GymApp Móvil — 2.º DAM | PMDM | Curso 2026–2027**
