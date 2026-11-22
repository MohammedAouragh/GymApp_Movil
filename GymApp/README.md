# 🏋️ GymApp

**Sistema de gestión y seguimiento de entrenamientos deportivos**

![Estado](https://img.shields.io/badge/Estado-En%20desarrollo-blue)
![Curso](https://img.shields.io/badge/Curso-2%C2%BA%20DAM-64748b)
![Java](https://img.shields.io/badge/Java-Desktop-orange)
![Angular](https://img.shields.io/badge/Angular-TypeScript-red)
![Firebase](https://img.shields.io/badge/Database-Firebase-yellow)
![Equipo](https://img.shields.io/badge/Equipo-4%20desarrolladores-green)

## 📋 Descripción

**GymApp** es un proyecto académico de desarrollo de software realizado por un equipo de cuatro estudiantes de segundo curso de Desarrollo de Aplicaciones Multiplataforma (DAM) del CIFP Elorrieta-Errekamari, durante el curso 2026–2027.

Su objetivo es desarrollar un sistema que permita gestionar y consultar rutinas de entrenamiento, realizar un seguimiento individualizado de los usuarios y registrar su progreso deportivo.

El proyecto integra diferentes áreas del desarrollo de software: programación orientada a objetos, acceso a datos, comunicación cliente-servidor, concurrencia, desarrollo web, administración de sistemas y análisis de datos.

## 🎯 Objetivos

- Desarrollar una aplicación de escritorio con arquitectura MVC.
- Implementar comunicación cliente-servidor mediante sockets TCP y JSON.
- Gestionar usuarios, workouts, ejercicios y series.
- Registrar los entrenamientos y consultar el histórico.
- Implementar cronómetros independientes y coordinados.
- Gestionar copias de seguridad y determinadas operaciones sin conexión.
- Desarrollar una aplicación web responsive para consultar rutinas.
- Configurar un entorno de sistemas con usuarios, permisos y recursos compartidos.
- Analizar los datos generados para obtener información útil.

## 🛠️ Tecnologías

| Área | Tecnología |
|---|---|
| Aplicación de escritorio | Java |
| Arquitectura | MVC |
| Comunicación | TCP Sockets, JSON |
| Concurrencia | Java Threads |
| Procesos | Java ProcessBuilder / procesos secundarios |
| Base de datos | Firebase |
| Acceso a datos | DAO |
| Aplicación web | Angular, TypeScript, HTML, CSS |
| Sistemas | Windows 10 Pro, VMware Workstation Pro |
| Análisis de datos | Excel, Power Query, Google Sheets |
| Control de versiones | Git y GitHub |

Las versiones y bibliotecas concretas se documentarán cuando se configure el entorno de desarrollo.

## 🏗️ Arquitectura

La aplicación de escritorio sigue una arquitectura cliente-servidor.

**Cliente Java (MVC)**

Responsable de la interacción con el usuario, la presentación de información y el seguimiento de los entrenamientos.

**Servidor Java (MVC + DAO)**

Responsable de procesar las solicitudes del cliente y gestionar las operaciones sobre la base de datos.

**Firebase**

Base de datos documental utilizada para almacenar y consultar la información de la aplicación.

**Comunicación**

El cliente y el servidor intercambian mensajes JSON mediante sockets TCP. El servidor utiliza hilos para gestionar las comunicaciones.

**Sistema de backups**

Un proceso secundario genera copias de seguridad en archivos binarios `.dat` y archivos XML, permitiendo las operaciones offline especificadas en los requisitos.

La aplicación Angular constituye un módulo independiente de consulta de rutinas a partir de un archivo JSON.

## ✨ Funcionalidades previstas

### Aplicación de escritorio

- Inicio de sesión y registro de usuarios.
- Consulta y modificación del perfil.
- Visualización y filtrado de workouts por nivel.
- Consulta de ejercicios y series.
- Seguimiento de entrenamientos con cronómetros.
- Pausa, reanudación y finalización de ejercicios.
- Desbloqueo de nuevos niveles.
- Consulta del histórico de entrenamientos.
- Cálculo de tiempos y porcentajes de realización.
- Generación de copias de seguridad.
- Inicio de sesión offline y consulta del histórico local.

### Aplicación web

- Consulta de rutinas de entrenamiento.
- Búsqueda por nombre.
- Filtrado por nivel.
- Visualización de ejercicios e imágenes.
- Cálculo de la duración estimada.
- Diseño responsive.
- Mensajes informativos cuando no existen resultados.

La aplicación web es exclusivamente de consulta.

### Sistemas Informáticos

- Elaboración de presupuestos y comparativas de hardware.
- Configuración de máquinas virtuales.
- Gestión de usuarios, grupos y permisos.
- Configuración de recursos compartidos.
- Aplicación de políticas de seguridad y auditoría.
- Planificación y automatización de copias de seguridad.

### Análisis de datos

- Transformación de archivos XML y JSON mediante Power Query.
- Consultas QUERY en Google Sheets.
- Modelado de datos y tablas dinámicas en Excel.
- Integración de los datos generados por GymApp.
- Elaboración de informes con conclusiones y recomendaciones.

## 📁 Organización del repositorio

La estructura propuesta es la siguiente:

```text
GymApp-DAM2/
├── cliente-java/
├── servidor-java/
├── backup-proceso/
├── web-angular/
├── datos/
├── sistemas/
├── analisis-sge/
├── docs/
├── .gitignore
└── README.md
```

La estructura podrá ajustarse durante la configuración inicial, manteniendo una separación clara entre los distintos módulos.

## 🚀 Instalación y ejecución

**Estado: pendiente de configuración.**

Las instrucciones de instalación y ejecución se incorporarán cuando estén definidos y probados los proyectos Java, las dependencias, las credenciales de desarrollo y la aplicación Angular.

No se incluirán contraseñas, claves privadas ni archivos de configuración sensibles en el repositorio.

## 🌿 Flujo de trabajo Git

El desarrollo se organiza mediante ramas por funcionalidad.

- `main`: versión estable e integrada.
- `feature/*`: desarrollo de nuevas funcionalidades.
- `fix/*`: corrección de errores.
- `docs/*`: documentación.

Cada tarea se desarrolla en su propia rama y se integra mediante Pull Request, después de su revisión y validación.

### Convención de commits

```bash
feat: implementar consulta de workouts
fix: corregir validacion de login
docs: actualizar documentacion
refactor: reorganizar clases del modelo
test: agregar pruebas de usuario
```

### Criterios para integrar cambios

1. El código compila correctamente.
2. La funcionalidad ha sido probada.
3. No se incluyen credenciales ni archivos innecesarios.
4. Se respetan los acuerdos de arquitectura.
5. Otro integrante revisa los cambios antes de integrarlos.

## 👥 Equipo de desarrollo

Proyecto realizado de forma colaborativa por cuatro estudiantes de 2.º DAM.

| Integrante | Responsabilidad |
|---|---|
| Integrante 1 | Desarrollo, pruebas y documentación |
| Integrante 2 | Desarrollo, pruebas y documentación |
| Integrante 3 | Desarrollo, pruebas y documentación |
| Integrante 4 | Desarrollo, pruebas y documentación |

Las tareas se distribuyen entre todos los integrantes para fomentar el aprendizaje de las diferentes tecnologías y asignaturas.

## 📅 Planificación

**Inicio:** 14 de octubre de 2026.

**Duración estimada:** 3 semanas, aproximadamente 90 horas lectivas.

El desarrollo se organiza en las siguientes fases:

1. Análisis de requisitos y preparación del entorno.
2. Implementación de la arquitectura y funcionalidades principales.
3. Desarrollo de los módulos complementarios.
4. Integración y pruebas.
5. Documentación, validación y entrega.

El equipo utiliza Trello como herramienta principal para la planificación, asignación y seguimiento de tareas durante el desarrollo de GymApp.

## 🧪 Calidad y pruebas

Antes de considerar una funcionalidad terminada, se comprobarán:

- El funcionamiento esperado.
- El tratamiento de errores habituales.
- La integración con los módulos relacionados.
- La correspondencia con los requisitos de evaluación.
- La capacidad de los integrantes para explicar su implementación.

## 📊 Estado del proyecto

**En desarrollo — Fase inicial de planificación y configuración.**

Las funcionalidades descritas representan el alcance previsto y no implican que estén implementadas o verificadas.

El progreso se actualizará conforme se completen las tareas.

## 📚 Contexto académico

**Centro:** CIFP Elorrieta-Errekamari  
**Ciclo:** Desarrollo de Aplicaciones Multiplataforma  
**Curso:** 2.º DAM — 2026/2027  
**Proyecto:** RETO 1 — GymApp

El desarrollo se basa en el enunciado y las rúbricas oficiales facilitadas por el profesorado.

---

**GymApp — Desarrollo colaborativo, aprendizaje práctico y calidad del software.**
