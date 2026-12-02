# RehabFlow — Frontend y Prototipo de Rehabilitación IESS

> 🎓 **Proyecto Académico** | Universidad Estatal de Bolívar  
> • **Materia:** Interacción Hombre-Máquina (IHM)  
> • **Ciclo:** 6to Ciclo — Ingeniería de Software  

Aplicación React y Vite para la exploración de profesionales y solicitud accesible de citas médicas de rehabilitación física en Guaranda.

**Sitio publicado:** [ver el prototipo en GitHub Pages](https://ceof10.github.io/rehab-flow/).

**Entrega para la docente:** [documentos originales, diagrama actualizado y guía de exposición](ENTREGA.md).

La cabecera usa el [logotipo publicado por el IESS](https://www.iess.gob.ec/wp-content/themes/s5_business_line/images/s5_logo.png) y el azul `#004394` de su [portal oficial](https://www.iess.gob.ec/). La identidad se usa como referencia académica; el contenido, los profesionales y los horarios de esta aplicación son simulados.

La solicitud de cita usa **un solo recorrido de tres pasos** para todas las personas: datos, profesional y fecha/hora. Después muestra un resumen antes de confirmar. Quien necesite ayudas puede ampliar el texto, aumentar los controles, activar alto contraste o usar la lectura por voz. El diseño se orienta a personas jóvenes, adultos mayores y personas con discapacidad visual o motriz sin pedirles que se clasifiquen.

## Probar el prototipo

1. Abre la demo y entra en **Disponibilidad**. Elige un cupo para iniciar la solicitud con profesional y horario ya seleccionados.
2. Completa el formulario con datos ficticios, revisa el resumen y confirma. En **Mis citas** puedes probar la reprogramación o la cancelación.
3. Abre **Accesibilidad** y prueba texto grande, alto contraste y botones grandes. Recorre los controles con Tab y prueba la lectura en voz alta en un navegador compatible.
4. Para la exposición, abre **Mis citas → Datos y privacidad** y carga las citas ficticias de ejemplo.

## Funciones

1. Registro local de nombre y correo para esta sesión.
2. Solicitud y confirmación de citas.
3. Consulta de profesionales.
4. Disponibilidad por día y profesional.
5. Historial, reprogramación y cancelación.
6. Ejercicios con video subtitulado y transcripción.
7. Recordatorios de próximas citas.
8. Información del centro.

Las citas y los horarios usan datos simulados; la dirección, el teléfono y la foto del hospital proceden del IESS. Los horarios no permiten reservar una hora pasada ni una ocupada en la sesión. Desde «Disponibilidad» se puede elegir un cupo para iniciar la misma solicitud guiada con profesional y fecha preparados.

## Ejecutar

El flujo de publicación usa Node.js 22.

```bash
git clone https://github.com/CeoF10/rehab-flow.git
cd rehab-flow
npm ci
npm run dev
```

Para comprobar el proyecto:

```bash
npm test
npm run lint
npm run build
```

## Datos y privacidad

Las citas y los datos de registro se guardan solo en `sessionStorage` y las preferencias de accesibilidad en `localStorage`; los diez dígitos de la cédula solicitados en el formulario no se guardan.

## Organización

- `src/App.jsx`: navegación, preferencias y estado de citas.
- `src/components/`: inicio, solicitud guiada y secciones informativas.
- `src/utils/appointments.js`: reglas de disponibilidad, recordatorios y datos de demostración.
- `src/data/mock.js`: profesionales y horarios ficticios; datos de contacto verificados del hospital.
- `public/ejercicios/`: videos, subtítulos y miniaturas extraídas de esos videos.
- `public/profesionales/`: retratos ilustrativos generados para las fichas ficticias.
- `public/centro/`: fotografía institucional del Hospital de Guaranda.
- `public/inicio/`: fotografía ilustrativa generada para la portada; no representa un centro ni personal real del IESS.
- `docs/`: charter, mapa de navegación, análisis IHM y protocolo de evaluación.
- `diagramas/`: caso de uso editable de la versión actual.
- `presentacion/`: vista previa de la portada de la exposición.
- `android/`: aplicación móvil nativa en Kotlin y Jetpack Compose (**IESS Rehabilitación — Hospital Básico Guaranda**) con inicio de sesión / registro local, modo «Explorar sin cuenta», cumplimiento W3C WCAG 2.2 (contraste AA/AAA, texto grande, controles de 64 dp, espaciado amplio de lectura, lectura por voz y subtítulos WebVTT) y pruebas automatizadas. Consulta [android/README.md](android/README.md) para compilarla en Android Studio.

La dirección y el teléfono del centro proceden del [directorio de unidades médicas del IESS](https://www.iess.gob.ec/es/mapa-de-unidades-medicas). La fotografía de la fachada procede del [Plan Médico Funcional del Hospital de Guaranda](https://www.iess.gob.ec/documents/10162/3321619/PMF+HOSPITAL+GUARANDA.pdf), publicado por el IESS. Las fichas de profesionales y sus retratos son referenciales, no identifican a personal real.
