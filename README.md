# Control de la Calidad del Aire en Euskadi

Aplicación web desarrollada con **Java y Spring Boot** para consultar y visualizar la calidad del aire en el País Vasco a partir de los datos proporcionados por la API oficial de Euskadi.

El proyecto permite consultar las estaciones de medición, visualizar su ubicación en un mapa interactivo y conocer los niveles de calidad del aire y las mediciones de distintos contaminantes atmosféricos.

## Funcionalidades

- **Mapa interactivo de estaciones:** visualización de las estaciones de medición mediante marcadores geográficos.
- **Selección de provincia:** consulta de estaciones de Álava, Bizkaia y Gipuzkoa.
- **Calidad del aire por estación:** identificación visual del nivel de calidad registrado.
- **Mediciones de contaminantes:** consulta de los datos horarios disponibles para las estaciones.
- **Últimas 24 horas:** obtención de mediciones correspondientes al último día.
- **Buscador de estaciones:** filtrado de estaciones por nombre desde el mapa.
- **Información geográfica:** visualización de coordenadas y localización de cada estación.
- **Mapa de calles y satélite:** posibilidad de cambiar entre distintas capas cartográficas.
- **Leyenda de calidad del aire:** representación mediante colores de los diferentes niveles de calidad.

## Tecnologías utilizadas

- **Java:** lenguaje de programación principal.
- **Spring Boot:** desarrollo de la aplicación backend.
- **Spring Web / RestClient:** realización de peticiones HTTP a la API externa.
- **Thymeleaf:** generación de las vistas HTML desde el servidor.
- **HTML5 y CSS3:** estructura y diseño de la interfaz.
- **JavaScript:** interacción con el mapa, el buscador y los marcadores.
- **Leaflet:** biblioteca para la creación del mapa interactivo.
- **OpenStreetMap:** cartografía de calles.
- **Esri World Imagery:** capa cartográfica de satélite.
- **Jackson:** procesamiento de las respuestas JSON de la API.
- **SLF4J:** registro de eventos, errores e información de ejecución.

## API de datos

El proyecto utiliza la API de calidad del aire de Euskadi:

[https://api.euskadi.eus/air-quality/stations/](https://api.euskadi.eus/air-quality/stations/)

Los datos se obtienen mediante peticiones HTTP al servicio externo, sin necesidad de mantener una base de datos propia para almacenar las estaciones y sus mediciones en el funcionamiento descrito.

### Endpoints utilizados

| Endpoint | Descripción |
|---|---|
| `/stations` | Obtención de las estaciones disponibles y filtrado por provincia. |
| `/stations/counties/{countyId}` | Consulta de estaciones de una provincia concreta. |
| `/measurements/hourly/counties/{countyId}/from/{desde}/to/{hasta}` | Obtención de mediciones horarias para un intervalo de tiempo y una provincia. |

Las fechas de consulta se generan dinámicamente utilizando `LocalDateTime`, tomando como referencia las últimas 24 horas.

## Mapa interactivo

El mapa se desarrolla con Leaflet y permite:

- Localizar las estaciones mediante marcadores.
- Consultar el nombre, las coordenadas y la calidad del aire de cada estación.
- Seleccionar una estación desde la lista para centrar el mapa en su ubicación.
- Buscar estaciones por su nombre.
- Ocultar los marcadores que no coinciden con la búsqueda.
- Cambiar entre la vista de calles y la vista de satélite.
- Diferenciar los niveles de calidad mediante colores.

La aplicación normaliza los textos para facilitar la búsqueda y la comparación de nombres, ignorando diferencias entre mayúsculas, minúsculas y tildes.

## Arquitectura del proyecto

El proyecto sigue una estructura basada en las responsabilidades de Spring Boot:

- **Controller:** gestiona las rutas HTTP, recibe la provincia seleccionada y prepara los datos que necesitan las vistas.
- **Service:** consulta la API, filtra las estaciones, procesa las mediciones y obtiene la calidad del aire.
- **Model:** representa las estaciones, las mediciones y los datos agrupados por estación.
- **Config:** contiene la configuración del cliente HTTP y de la conexión SSL.
- **Templates:** incluye las vistas Thymeleaf para presentar la información.
- **Static:** contiene las hojas de estilo, JavaScript y recursos estáticos.

## Configuración

La URL base de la API se configura mediante una propiedad de Spring:

```properties
airquality.base-url=https://api.euskadi.eus/air-quality
```

El valor debe corresponder a la base de la API utilizada por el servicio, sin añadir el segmento `/stations` al final, ya que las rutas se construyen dentro del código.

### Requisitos

- JDK compatible con la versión de Java configurada en el proyecto.
- Maven o el wrapper de Maven incluido en el repositorio, si está disponible.
- Conexión a Internet para consultar la API y cargar los recursos cartográficos externos.

### Ejecución

Clona el repositorio:

```bash
git clone <URL_DEL_REPOSITORIO>
cd <CARPETA_DEL_PROYECTO>
```

Ejecuta la aplicación con Maven:

```bash
mvn spring-boot:run
```

Una vez iniciada la aplicación, abre en el navegador la dirección local correspondiente al puerto configurado en Spring Boot. Si no se ha modificado la configuración habitual, será:

[http://localhost:8080](http://localhost:8080)

## 🔒 Consideraciones de seguridad

La clase `JavaCertConfig` configura un cliente HTTP que acepta certificados TLS sin validarlos. Esta configuración puede facilitar pruebas en entornos donde existen problemas con la cadena de certificados, pero **no es adecuada para producción**, ya que elimina la verificación de identidad del servidor y expone la comunicación a posibles ataques de intermediario.

Para un despliegue real, se recomienda utilizar la validación TLS estándar de Java y, si es necesario, configurar un almacén de certificados de confianza (*truststore*) correctamente.

## Limitaciones

- La aplicación depende de la disponibilidad y del formato de respuesta de la API de Euskadi.
- Algunas estaciones pueden no tener mediciones recientes o información de calidad disponible.
- Los datos mostrados reflejan los valores publicados por el servicio externo y no sustituyen a una medición independiente.
- Las capas cartográficas y las fuentes tipográficas externas requieren conexión a Internet.

## Objetivo del proyecto

Desarrollar una aplicación web que facilite el acceso a la información sobre la calidad del aire en Euskadi, combinando el consumo de una API REST, el procesamiento de datos JSON y su representación en una interfaz interactiva.

El proyecto permite poner en práctica el desarrollo backend con Spring Boot, la integración con servicios externos, la creación de vistas con Thymeleaf y la visualización geográfica de datos mediante Leaflet.
