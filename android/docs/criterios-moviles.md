# Aplicación de los criterios de IHM a Android

## Continuidad con la web

El alcance y los perfiles proceden del charter, el análisis IHM y las tareas 3, 4 y 5 conservadas en `frontend`. Se mantiene un actor Paciente y las ocho funciones actuales. La navegación móvil usa Inicio, Mis citas, Ejercicios y Más; la solicitud tiene un acceso destacado en Inicio y accesos contextuales desde profesionales y disponibilidad.

## Visibilidad y orientación

Cada pantalla tiene título, las opciones de navegación muestran texto y selección, y la solicitud indica Paso 1 a 4 con una barra de avance. La confirmación muestra código, fecha, hora y profesional. Los cambios relevantes usan regiones semánticas de estado para los servicios de accesibilidad. No se depende solamente del color para distinguir una selección o el estado de una cita.

## Control y libertad

Volver permite corregir sin perder datos. Al salir de la solicitud se pide una decisión y el borrador sigue en memoria; Inicio muestra Continuar solicitud. La cancelación y el borrado total requieren una confirmación que identifica la consecuencia. Cerrar el diálogo conserva los datos. Los videos y la lectura se activan voluntariamente y pueden detenerse.

## Prevención y recuperación de errores

El nombre y la cédula se validan antes de avanzar; el error describe la corrección y dirige el foco al campo. El registro valida el correo. Los horarios pertenecen al calendario del profesional y excluyen el pasado, las horas actuales y los cupos ya ocupados. Al confirmar se comprueba de nuevo la disponibilidad. Reprogramar conserva el código y no compite con el cupo de la misma cita. Cancelar libera el cupo. Una fecha sin disponibilidad explica qué hacer a continuación.

## Reconocimiento y consistencia

Se mantienen nombre RehabFlow, azul institucional de referencia, nombres de las funciones y contenido del sitio. Botones, campos, selección, diálogos y navegación utilizan componentes de Android con semántica. No se exige memorizar códigos para encontrar una cita y el resumen reduce la carga de memoria. Los profesionales se pueden buscar por nombre o especialidad.

## Lectura y tamaño

La tipografía usa las unidades escalables de Android y respeta el tamaño del sistema. Texto grande añade un factor 1,2. Las pantallas y los diálogos desplazan su contenido verticalmente. No se fijan alturas para textos de formularios o tarjetas; las horas saltan a la siguiente fila. La barra inferior puede crecer al aumentar el texto. No se requiere desplazar una tabla horizontal para elegir un cupo.

## Tacto y acceso alternativo

Se establece una dimensión mínima de interacción de 56 dp en los componentes y de 64 dp al activar controles grandes. Hay separación entre opciones y ninguna tarea exige arrastrar, mantener pulsado o reconocer gestos ocultos. Los elementos tienen etiquetas; las elecciones exponen rol y estado. Las imágenes decorativas no repiten los textos al lector. Se conservan los controles Material de foco y selección para el teclado y los servicios de Android.

TalkBack sustituye a la comprobación con NVDA o JAWS de la web. Teclado externo, Switch Access, foco visible y orden de lectura deben verificarse manualmente. Tener semántica implementada no constituye evidencia de haber superado esas pruebas.

## Contraste y multimedia

El tema normal usa texto oscuro y azul institucional sobre superficies claras. Alto contraste usa fondo negro, texto blanco y acentos amarillos. Se medirán combinaciones de texto, contorno y selección; los estados inactivos y las imágenes se revisan aparte. El material audiovisual cuenta con pausa, reinicio, subtítulos WebVTT sincronizados fuera del cuadro del video, pasos y transcripción expandible. No hay reproducción automática. La lectura en español depende de las voces instaladas y avisa si no están disponibles.

## Privacidad y alcance comprensible

Se indica que el proyecto es académico y que las citas no son reales. El perfil es local y no simula una autenticación real. La cédula no forma parte del modelo persistido. Se permite borrar perfil y citas conservando las preferencias de accesibilidad. Las reglas de copia de seguridad excluyen las preferencias privadas. Los recordatorios describen su alcance dentro de la app; no se promete un aviso en segundo plano.

## Referencias

- Documentación actual del proyecto: `frontend/docs/01-project-charter.md`, `03-analisis-ihm.md` y `04-protocolo-evaluacion.md`.
- Android Developers: https://developer.android.com/develop/ui/compose/accessibility
- Android Developers, accesibilidad de las vistas y áreas táctiles: https://developer.android.com/guide/topics/ui/accessibility/views/apps-views
- Heurísticas de Nielsen como marco de revisión: visibilidad del estado, correspondencia con el mundo real, control, consistencia, prevención de errores, reconocimiento, eficiencia, diseño mínimo, recuperación y ayuda.
