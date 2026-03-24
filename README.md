# BOM Service

Este proyecto es un microservicio reactivo desarrollado con Spring Boot WebFlux y arquitectura hexagonal. Permite crear productos, asociar materiales requeridos por unidad y calcular la cantidad total de materiales necesaria para una producción.

## Tecnologías utilizadas

- Java 17
- Spring Boot
- Spring WebFlux
- Spring Data R2DBC
- H2 Database
- Maven

## Requisitos para ejecutar

Antes de correr el proyecto, asegúrate de tener instalado:

- Java 17 o superior
- Maven 3.9 o superior

Para validar versiones puedes usar:

java -version
mvn -version

## Cómo ejecutar el proyecto

1. Clona o descarga el proyecto.
2. Abre una terminal en la raíz del proyecto.
3. Ejecuta el siguiente comando:

mvn spring-boot:run

Si todo está correcto, la aplicación iniciará en:

http://localhost:8080

## Base de datos

El proyecto utiliza H2 en memoria, por lo tanto:

- no necesitas instalar una base de datos externa
- el esquema se crea automáticamente al iniciar la aplicación
- los datos se pierden al detener la aplicación

## Endpoints disponibles

### 1. Crear producto

POST /products

Ejemplo request:

{
"name": "Zapato"
}

Ejemplo con cURL:

curl -X POST http://localhost:8080/products \
-H "Content-Type: application/json" \
-d "{\"name\":\"Zapato\"}"

### 2. Agregar material a un producto

POST /products/{productId}/materials

Ejemplo request:

{
"material": "Cuero",
"quantity": 2
}

Ejemplo con cURL:

curl -X POST http://localhost:8080/products/1/materials \
-H "Content-Type: application/json" \
-d "{\"material\":\"Cuero\",\"quantity\":2}"

Puedes repetir el proceso para más materiales, por ejemplo:

curl -X POST http://localhost:8080/products/1/materials \
-H "Content-Type: application/json" \
-d "{\"material\":\"Suela\",\"quantity\":1}"

curl -X POST http://localhost:8080/products/1/materials \
-H "Content-Type: application/json" \
-d "{\"material\":\"Cordones\",\"quantity\":1}"

### 3. Calcular materiales para producción

GET /production/calculate?productId=1&quantity=100

Ejemplo con cURL:

curl "http://localhost:8080/production/calculate?productId=1&quantity=100"

Ejemplo respuesta esperada:

{
"product": "Zapato",
"quantity": 100,
"materials": [
{
"material": "Cuero",
"required": 200
},
{
"material": "Suela",
"required": 100
},
{
"material": "Cordones",
"required": 100
}
]
}

## Flujo rápido para probar la aplicación

Para validar el funcionamiento completo, sigue este orden:

1. Crear un producto
2. Agregar materiales a ese producto
3. Consultar el cálculo de producción

Ejemplo práctico:

- Crear producto: Zapato
- Agregar material: Cuero con cantidad 2
- Agregar material: Suela con cantidad 1
- Agregar material: Cordones con cantidad 1
- Calcular producción para 100 unidades

## Validaciones implementadas

El servicio valida lo siguiente:

- el nombre del producto es obligatorio
- el nombre del material es obligatorio
- la cantidad debe ser mayor a cero
- no se permite registrar el mismo material dos veces para el mismo producto
- si el producto no existe, retorna error controlado

## Manejo de errores

La API retorna respuestas estructuradas con códigos HTTP apropiados:

- 400 Bad Request para datos inválidos
- 404 Not Found cuando el producto no existe
- 409 Conflict cuando el material ya fue registrado para el producto

## Notas de implementación

- Se utilizó arquitectura hexagonal para separar dominio, casos de uso y adaptadores.
- Se utilizó programación reactiva con WebFlux y R2DBC.
- Se agregaron logs en controladores, servicios y persistencia para mejorar trazabilidad.
