# Products Microservice - Linktic

Microservicio encargado de la gestión de productos dentro **Linktic**.  
Desarrollado con **Java 21**, **Spring Boot 3**, **PostgreSQL**, **Docker** y siguiendo la **especificación JSON:API**.

---

## Contenido

1. [Arquitectura general](#arquitectura-general)
2. [Decisiones técnicas y justificaciones](#decisiones-técnicas-y-justificaciones)
3. [Instalación y ejecución](#instalación-y-ejecución)
4. [Autenticación por API Key](#autenticación-por-api-key)
5. [Diagrama de arquitectura](#Diagrama-de-arquitectura)
6. [Autor](#autor)

---

## Arquitectura general

El microservicio **Products** sigue una arquitectura basada en microservicios y utiliza el patrón CSR (
Controlador/Service/Repository) y buenas prácticas como principio SOLID. Utiliza *Mockito/Junit* para las pruebas
unitarias y *jaococo* para la visualización de la cobertura

## Decisiones técnicas y justificaciones


El microservicio está diseñado para ser **autónomo y desplegable de forma independiente**,
siguiendo los principios de una arquitectura **de microservicios desacoplada**.

---

## ⚙️ Decisiones técnicas y justificaciones

| Componente / Tecnología | Decisión                                        | Justificación                                                     |
|--------------------------|-------------------------------------------------|-------------------------------------------------------------------|
| **Java 21** | Versión LTS                                     | Compatibilidad a largo plazo                                      |
| **Spring Boot 3.3.x** | Framework versión más reciente                  | Configuraciónde dependencias                                      |
| **Gradle 8.14.3** | Sistema de construcción                         | Más rápido y moderno que Maven                                    |
| **PostgreSQL** | Base de datos relacional                        | Fiabilidad y cubrimiento de principios ACID                       |
| **MapStruct** | Mapper de conversión de DTO a Entity y visceversa | Genera mapeos en tiempo de compilación de manera rápida y segura) |
| **Spring Security + API Key** | Seguridad del microservicio                     | Uso de apikey cómo mecanismo básico de autenticación              |
| **SpringDoc OpenAPI** | Documentación Swagger            | Documentación de los endpoints                                    |
| **Docker + Docker Compose** | Contenerización                                 | Levantamiento de la app y su BD en ambiente local                 |
| **JSON:API** | Estandarización de respuestas REST              | Promueve consistencia y fácil integración con otros servicios     |

---

## Instalación y ejecución

### Requisitos previos
- **Docker Desktop**
- **Gradle 8.14.3**
- **Java 21**

###  Paso a paso

1. **Clonar el repositorio**

       git clone https://github.com/diego-h-rodriguez-g/products-ms.git
       cd products-ms

2. Verificar que el puerto sea el 8080 en application.yaml
   
       server:
         port: 8080

2. Bajar instancias de docker anteriores
       
       docker compose down

3. Construir la imagen (Solo es necesario si el código ha sido modificado)

       docker compose build

4. Levantar la aplicación
       
       docker compose up

5. Acceder a la aplicación vía swagger o colección de postman adjunta

       http://localhost:8080/linktic_inventory/swagger-ui.html 

6. Para ejecutar test unitarios
        
        ./gradlew clean build jacocoTestReport

7. Para ver el informe de pruebas unitarias
         
        ubicación en PC/inventory-ms/build/reports/jacoco/test/html/index.html

### Autenticación por API Key
     
       http://localhost:8080/linktic_inventory/swagger-ui.html 

### Diagrama de arquitectura

      +---------------------+         HTTP (x-api-key)         +---------------------+
      |                     |  <-----------------------------> |                     |
      |  inventory-ms       |                                  |   products-ms       |
      |  Reduce inventario  |   Consulta stock y actualiza     |   CRUD productos    |
      |  Consulta cantidades|   producto a través del API      |   y expone datos    |
      +---------+-----------+                                  +----------+----------+
      |         |                                              |
      |         |                                              |
      |         +----------+       +---------------------------+
      |                    |       |
      |        +--------------------------------------+
      |        |         PostgreSQL (Base de Datos)   |
      |        +--------------------------------------+
      |
      [Docker Network: products-ms_products-network]



### Autor

Diego H. Rodríguez G.

