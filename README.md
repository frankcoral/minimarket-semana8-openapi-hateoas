# MiniMarket Plus - Semana 8

## Implementación avanzada de documentación en Microservicios con OpenAPI y HATEOAS

Este repositorio corresponde a la actividad sumativa de la Semana 8 de la asignatura Desarrollo Backend II (PBY2202).

El objetivo de esta actividad fue implementar documentación avanzada para los microservicios del backend MiniMarket Plus, utilizando OpenAPI Specification, Swagger UI y HATEOAS. La implementación permite documentar los endpoints principales del sistema, generar una especificación JSON desde /v3/api-docs, validar la API en Postman e incorporar enlaces dinámicos en las respuestas para mejorar la navegabilidad y comprensión del backend.

---

## Contexto del proyecto

MiniMarket Plus es un sistema backend desarrollado con Spring Boot para gestionar operaciones asociadas a un minimarket, incluyendo productos, carrito de compras, inventario, usuarios, ventas, categorías y detalle de ventas.

En esta semana se avanzó desde una documentación inicial con OpenAPI hacia una documentación más completa y navegable, incorporando enlaces HATEOAS en los recursos principales. Esto permite que las respuestas JSON no solo entreguen datos, sino también rutas relacionadas para que otros desarrolladores puedan descubrir y recorrer la API de forma más clara.

---

## Tecnologías utilizadas

- Java 17
- Spring Boot 3.4.1
- Maven
- Spring Web
- Spring Data JPA
- Spring Security
- Spring HATEOAS
- Springdoc OpenAPI
- Swagger UI
- H2 Database
- Lombok
- JUnit
- Spring Security Test
- Postman
- GitHub

---

## Dependencias principales

Para la documentación OpenAPI se utilizó la dependencia springdoc-openapi-starter-webmvc-ui.

También se agregó Spring HATEOAS mediante la dependencia spring-boot-starter-hateoas, permitiendo construir respuestas con enlaces dinámicos usando EntityModel y CollectionModel.

Además, se configuró Lombok con versión explícita para evitar problemas de compatibilidad durante la compilación.

Dependencias principales utilizadas:

    springdoc-openapi-starter-webmvc-ui
    spring-boot-starter-hateoas
    spring-boot-starter-security
    spring-boot-starter-data-jpa
    spring-boot-starter-web
    spring-boot-starter-test
    spring-security-test
    lombok
    h2

---

## Configuración de seguridad

El proyecto mantiene Spring Security configurado para proteger los recursos del backend. Sin embargo, se permitió el acceso público a las rutas necesarias para consultar Swagger UI, generar el documento OpenAPI y realizar pruebas de validación.

Rutas públicas para documentación:

    /swagger-ui.html
    /swagger-ui/**
    /v3/api-docs
    /v3/api-docs/**
    /h2-console/**

Además, para validar los endpoints principales desde Swagger UI y Postman, se permitió el acceso GET a:

    /api/productos/**
    /api/carrito/**
    /api/inventario/**
    /api/usuarios/**

El resto de las solicitudes permanece protegido mediante autenticación.

---

## Endpoints documentados

Se documentaron los endpoints principales solicitados para los módulos de:

- Usuarios
- Productos
- Carrito
- Inventario

Cada controlador fue documentado mediante anotaciones OpenAPI como:

- @Tag
- @Operation
- @ApiResponse
- @Parameter
- @RequestBody
- @ExampleObject
- @Schema

Estas anotaciones permiten describir el propósito de cada endpoint, los parámetros esperados, los cuerpos de solicitud, los códigos de respuesta y ejemplos de uso.

---

## Microservicio de Usuarios

Ruta base:

    /api/usuarios

Endpoints principales:

    GET    /api/usuarios
    GET    /api/usuarios/{id}
    POST   /api/usuarios
    PUT    /api/usuarios/{id}
    DELETE /api/usuarios/{id}

El módulo de usuarios permite listar, consultar, crear, actualizar y eliminar usuarios del sistema. Además, incorpora enlaces HATEOAS hacia recursos relacionados, como carrito y productos.

Ejemplo de enlaces HATEOAS en listado de usuarios:

    {
      "_links": {
        "self": {
          "href": "http://localhost:8080/api/usuarios"
        },
        "crearUsuario": {
          "href": "http://localhost:8080/api/usuarios"
        },
        "carrito": {
          "href": "http://localhost:8080/api/carrito"
        }
      }
    }

---

## Microservicio de Productos

Ruta base:

    /api/productos

Endpoints principales:

    GET    /api/productos
    GET    /api/productos/{id}
    POST   /api/productos
    PUT    /api/productos/{id}
    DELETE /api/productos/{id}

El módulo de productos permite gestionar los productos disponibles en MiniMarket Plus. Se documentaron sus operaciones principales con OpenAPI y se agregaron enlaces HATEOAS para navegar al propio recurso, crear productos y acceder a recursos relacionados.

Ejemplo de respuesta HATEOAS:

    {
      "_links": {
        "self": {
          "href": "http://localhost:8080/api/productos"
        },
        "crearProducto": {
          "href": "http://localhost:8080/api/productos"
        }
      }
    }

---

## Microservicio de Carrito

Ruta base:

    /api/carrito

Endpoints principales:

    GET    /api/carrito
    GET    /api/carrito/{id}
    POST   /api/carrito
    PUT    /api/carrito/{id}
    DELETE /api/carrito/{id}

El módulo de carrito permite administrar los productos agregados al carrito de compra. Se incorporaron enlaces HATEOAS para navegar al listado del carrito, agregar productos y consultar productos disponibles.

Ejemplo de respuesta HATEOAS:

    {
      "_links": {
        "self": {
          "href": "http://localhost:8080/api/carrito"
        },
        "agregarProducto": {
          "href": "http://localhost:8080/api/carrito"
        },
        "productos": {
          "href": "http://localhost:8080/api/productos"
        }
      }
    }

---

## Microservicio de Inventario

Ruta base:

    /api/inventario

Endpoints principales:

    GET    /api/inventario
    GET    /api/inventario/{id}
    POST   /api/inventario
    PUT    /api/inventario/{id}
    DELETE /api/inventario/{id}

El módulo de inventario permite registrar y consultar movimientos de stock. Se documentó con OpenAPI y se incorporaron enlaces HATEOAS hacia el propio recurso, el registro de nuevos movimientos y el módulo de productos.

Ejemplo de respuesta HATEOAS:

    {
      "_links": {
        "self": {
          "href": "http://localhost:8080/api/inventario"
        },
        "registrarMovimiento": {
          "href": "http://localhost:8080/api/inventario"
        },
        "productos": {
          "href": "http://localhost:8080/api/productos"
        }
      }
    }

---

## Decisiones técnicas aplicadas

Se utilizó CollectionModel en los endpoints de listado porque permite representar colecciones de recursos junto con enlaces generales de navegación, como self, crearProducto, agregarProducto, registrarMovimiento o productos.

Se utilizó EntityModel en los endpoints individuales porque permite envolver un recurso específico y agregar enlaces relacionados con ese recurso, como el enlace self y rutas hacia otros módulos del sistema.

Los enlaces se definieron con nombres claros y funcionales para facilitar el autodescubrimiento de la API. Por ejemplo, en el carrito se agregó el enlace productos, ya que un consumidor de la API puede necesitar consultar los productos disponibles antes de agregar uno al carrito.

Esta decisión mejora la mantenibilidad porque los consumidores de la API no dependen únicamente de rutas escritas manualmente o documentación externa, sino que pueden descubrir operaciones relacionadas directamente desde la respuesta JSON.

---

## Ejecución del proyecto

Para compilar y ejecutar las pruebas del proyecto:

    .\mvnw clean test

Resultado esperado:

    BUILD SUCCESS

Para iniciar la aplicación:

    .\mvnw spring-boot:run

La aplicación queda disponible en:

    http://localhost:8080

---

## Acceso a Swagger UI

La documentación interactiva se puede revisar en:

    http://localhost:8080/swagger-ui.html

También se puede acceder directamente mediante:

    http://localhost:8080/swagger-ui/index.html

Desde Swagger UI se pueden visualizar los endpoints documentados, sus métodos HTTP, descripciones, parámetros, cuerpos de solicitud, respuestas esperadas y ejemplos.

---

## Generación del JSON OpenAPI

El documento OpenAPI generado automáticamente se encuentra en:

    http://localhost:8080/v3/api-docs

Para exportarlo a un archivo local se utilizó:

    Invoke-WebRequest -Uri http://localhost:8080/v3/api-docs -OutFile openapi-minimarket-hateoas.json

Archivo generado:

    openapi-minimarket-hateoas.json

Este archivo contiene la especificación OpenAPI del backend y fue importado posteriormente en Postman para validar la consistencia externa de la documentación.

---

## Validación en Postman

El archivo openapi-minimarket-hateoas.json fue importado en Postman como una colección.

La colección generada permitió validar endpoints como:

    GET /api/productos
    GET /api/carrito

Ambos endpoints respondieron correctamente con estado:

    200 OK

y mostraron respuestas JSON con enlaces dinámicos _links, confirmando la implementación de HATEOAS y la consistencia entre OpenAPI, Swagger UI y Postman.

---

## Evidencias generadas

Durante la actividad se generaron evidencias de:

- Compilación inicial exitosa con OpenAPI y HATEOAS configurados.
- Controladores principales documentados y compilando correctamente.
- Swagger UI con endpoints de Usuarios documentados.
- Swagger UI con endpoints de Productos documentados.
- Swagger UI con endpoints de Carrito documentados.
- Swagger UI con endpoints de Inventario documentados.
- Respuesta GET de Carrito con enlaces HATEOAS.
- Respuesta GET de Productos con enlaces HATEOAS.
- Respuesta GET de Inventario con enlaces HATEOAS.
- Respuesta GET de Usuarios con enlaces HATEOAS.
- Exportación correcta del archivo openapi-minimarket-hateoas.json.
- Importación del JSON en Postman.
- Validación de endpoints en Postman con respuesta 200 OK y enlaces _links.

---

## Aporte de OpenAPI y HATEOAS

OpenAPI permite documentar formalmente los endpoints del backend, estandarizando la forma en que otros desarrolladores comprenden y consumen la API.

HATEOAS complementa esta documentación al agregar enlaces dinámicos directamente en las respuestas JSON. Esto mejora la navegabilidad, ya que el consumidor puede descubrir rutas relacionadas sin conocer previamente toda la estructura del backend.

La combinación de OpenAPI y HATEOAS fortalece la calidad, mantenibilidad y escalabilidad del sistema, ya que permite mantener una API más clara, navegable y alineada con buenas prácticas RESTful.

---

## Mejoras futuras

Como mejoras futuras se propone:

- Extender la documentación avanzada a todos los controladores del sistema.
- Incorporar DTOs para evitar respuestas demasiado extensas o relaciones recursivas entre entidades.
- Agregar códigos de respuesta más específicos, como 400, 401, 403, 404 y 201.
- Incorporar esquemas de seguridad JWT dentro de la documentación OpenAPI.
- Automatizar pruebas de enlaces HATEOAS con Postman, Newman o pruebas de integración.
- Mantener actualizado el archivo openapi-minimarket-hateoas.json en cada nueva versión del backend.

---

## Autor

Frank Steven Córdoba Álvarez  