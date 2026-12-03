# Air Quality Monitoring in the Basque Country

A web application developed with **Java and Spring Boot** to monitor and visualize air quality in the Basque Country using data provided by the official Euskadi API.

The project allows users to explore air quality monitoring stations, view their locations on an interactive map, and check air quality levels and measurements of different atmospheric pollutants.

## Features

- **Interactive station map:** displays monitoring stations using geographic markers.
- **Province selection:** browse stations in Álava, Bizkaia, and Gipuzkoa.
- **Air quality by station:** visual representation of the recorded air quality levels.
- **Pollutant measurements:** access available hourly measurements for each station.
- **Last 24 hours:** retrieves measurements from the previous 24-hour period.
- **Station search:** filter stations by name directly from the map.
- **Geographic information:** view station coordinates and locations.
- **Street and satellite maps:** switch between different map layers.
- **Air quality legend:** color-coded representation of different air quality levels.

## Technologies Used

- **Java:** main programming language.
- **Spring Boot:** backend application development.
- **Spring Web / RestClient:** sends HTTP requests to the external API.
- **Thymeleaf:** server-side rendering of HTML views.
- **HTML5 and CSS3:** interface structure and styling.
- **JavaScript:** map, search, and marker interactions.
- **Leaflet:** interactive map library.
- **OpenStreetMap:** street map data.
- **Esri World Imagery:** satellite imagery layer.
- **Jackson:** processes JSON responses from the API.
- **SLF4J:** logging of events, errors, and application activity.

## Data API

The project uses the Euskadi air quality API:

[https://api.euskadi.eus/air-quality/stations/](https://api.euskadi.eus/air-quality/stations/)

Data is retrieved through HTTP requests to the external service. In the described implementation, no dedicated database is required to store monitoring stations and their measurements.

### Endpoints Used

| Endpoint | Description |
|---|---|
| `/stations` | Retrieves available monitoring stations, which are then filtered by province. |
| `/stations/counties/{countyId}` | Retrieves stations belonging to a specific province. |
| `/measurements/hourly/counties/{countyId}/from/{from}/to/{to}` | Retrieves hourly measurements for a given province and time interval. |

Query dates are generated dynamically using `LocalDateTime`, covering the previous 24 hours.

## Interactive Map

The map is implemented with Leaflet and allows users to:

- Locate monitoring stations using map markers.
- View each station's name, coordinates, and air quality level.
- Select a station from the list to center the map on its location.
- Search for stations by name.
- Hide markers that do not match the search.
- Switch between street and satellite views.
- Distinguish air quality levels using color-coded markers.

The application normalizes text to improve searching and name matching, ignoring differences in capitalization and accented characters.

## Project Architecture

The project follows a structure based on Spring Boot responsibilities:

- **Controller:** handles HTTP routes, receives the selected province, and prepares data for the views.
- **Service:** queries the API, filters stations, processes measurements, and retrieves air quality information.
- **Model:** represents monitoring stations, measurements, and data grouped by station.
- **Config:** contains HTTP client and SSL connection configuration.
- **Templates:** contains Thymeleaf views used to display information.
- **Static:** contains stylesheets, JavaScript, and other static resources.

## Configuration

The API base URL is configured through a Spring property:

```properties
airquality.base-url=https://api.euskadi.eus/air-quality
```

The value must point to the API base URL without appending `/stations`, since the endpoint paths are constructed within the service code.

### Requirements

- A JDK compatible with the Java version configured in the project.
- Maven or the Maven wrapper included in the repository, if available.
- An Internet connection to access the API and load external mapping resources.

### Running the Application

Clone the repository:

```bash
git clone <REPOSITORY_URL>
cd <PROJECT_FOLDER>
```

Run the application with Maven:

```bash
mvn spring-boot:run
```

Once the application has started, open the local address corresponding to the port configured in Spring Boot. If the default configuration has not been changed, use:

[http://localhost:8080](http://localhost:8080)

## 🔒 Security Considerations

The `JavaCertConfig` class configures an HTTP client that accepts TLS certificates without validating them. This configuration may help with testing in environments experiencing certificate chain issues, but **it is not suitable for production**, as it disables server identity verification and exposes communications to potential man-in-the-middle attacks.

For production deployments, standard Java TLS certificate validation should be used. If necessary, configure a trusted certificate store (*truststore*) correctly.

## Limitations

- The application depends on the availability and response format of the Euskadi API.
- Some stations may not have recent measurements or available air quality information.
- Displayed data reflects information published by the external service and does not replace independent measurements.
- External map layers and fonts require an Internet connection.

## Project Goal

The goal is to develop a web application that makes air quality information in the Basque Country easier to access by combining REST API integration, JSON data processing, and interactive data visualization.

The project provides practical experience in backend development with Spring Boot, integration with external services, server-side rendering with Thymeleaf, and geographic data visualization using Leaflet.
