# Evaluación de la interfaz móvil

## Prueba técnica reproducible

Ejecutar las pruebas de lógica y el análisis de Android; después conectar un emulador y ejecutar los recorridos instrumentados descritos en el README. Conservar los reportes y registrar versión de app, Android, tamaño de pantalla, tamaño de letra y fecha. Las capturas deben proceder de esta app, no de la web.

Las pruebas de lógica cubren fechas y horas pasadas, días sin atención, ocupación por profesional, liberación de cupos, reprogramación con el mismo código, rechazo de duplicados, validación de datos y estados. Una prueba adicional analiza marcas de tiempo de subtítulos.

Las pruebas de interfaz recorren solicitud, revisión, confirmación, reprogramación, cancelación, privacidad de cédula, ajustes durante el borrador, recreación de pantalla, búsqueda de profesionales, reproducción y transcripción, perfil local, recordatorios, contacto y borrado de datos.

## Revisión manual de accesibilidad

1. Probar el tamaño de texto de Android al 100 % y al 200 %, además de Texto grande, en una pantalla de 320 dp de ancho y en orientación horizontal. Comprobar que el teclado no tape la acción y que todos los textos sigan disponibles al desplazar.
2. Activar TalkBack. Recorrer menús, campos, profesionales, fechas, horas, resumen y diálogos. Registrar literalmente etiquetas, rol, selección, error y confirmación anunciados. Confirmar que las imágenes decorativas no duplican mensajes.
3. Recorrer con teclado externo y con Switch Access. Comprobar foco, orden y posibilidad de completar y cancelar sin gestos complejos.
4. Medir áreas de interacción y contraste de texto, ayuda, bordes y selección en ambos temas. Revisar por separado estados deshabilitados y enfoque del teclado.
5. Verificar voz española instalada y su ausencia, interrupción al salir de la app, pausa del video, subtítulos sincronizados y transcripción disponible sin audio.
6. Cerrar y volver a abrir la app. Comprobar citas persistidas, ausencia de cédula en el almacenamiento y confirmación previa al borrado.

## Prueba con personas

Invitar al menos a cinco participantes con distintas edades y experiencia digital; pedir consentimiento y usar datos ficticios. No es necesario que declaren una discapacidad. Anotar los apoyos que elijan.

Cada persona debe encontrar Fisioterapia, solicitar una cita, corregir un error, cambiar una ayuda de accesibilidad sin perder datos, confirmar, identificar el código, reprogramar, cancelar y consultar un ejercicio con subtítulos o transcripción.

Registrar por participante: ajustes, tiempo, finalización, errores críticos, recuperación, ayuda recibida, satisfacción de 1 a 5 y comentarios. Como metas propuestas: al menos 90 % de finalización sin ayuda, menos de tres minutos para la cita, cero errores críticos y satisfacción de 4 o más. Esas metas no son resultados obtenidos.

No inventar mediciones, testimonios ni aprobación con TalkBack. Los resultados técnicos y la evaluación con participantes deben mantenerse separados.

## Verificación realizada el 19 de noviembre de 2026

La compilación del APK y el análisis de Android terminaron correctamente. El análisis no reportó errores bloqueantes; conservó avisos de actualización de herramientas y sugerencias de código.

Aprobaron nueve pruebas de lógica y cuatro recorridos instrumentados con AndroidJUnitRunner en Android 17 / API 37, en una pantalla de 320 dp de ancho. La suite final registró `OK (4 tests)`. Cubrió citas y gestión posterior, preferencias durante la solicitud y recreación de pantalla, profesionales y reproducción multimedia, registro, recordatorios, centro y eliminación de datos. Los videos se leen directamente como recursos del paquete, evitando depender de copias temporales.

Los reportes, el registro de la ejecución y las capturas finales están en `../entrega/verificacion/` y `../entrega/capturas/final/`. Esta verificación no incluye participantes reales, una evaluación clínica del contenido, una prueba manual de TalkBack ni la matriz completa de tamaños y dispositivos propuesta arriba.
