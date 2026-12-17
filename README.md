# Kamaky Products

Aplicación web de repostería artesanal para consultar el catálogo, ver promociones, comprar con un carrito, hacer pedidos y solicitar productos personalizados. El administrador gestiona productos, categorías, promociones, pedidos e información del negocio.

Proyecto del curso **Desarrollo de Aplicaciones Web y Patrones**, Universidad Fidélitas.

## Integrantes
- Katherine Arias Molina
- Luis Sebastián Caravaca Rojas
- Roberto Arias Badilla
- Minor Gabriel Segura Solano

## Tecnologías
Java 21, Spring Boot 4.1.1, Thymeleaf, Spring Data JPA, MySQL 8, Bootstrap 5.3, Font Awesome, Firebase Storage y Lombok.

## Cómo ejecutarlo
1. Ejecutar completo el script `kamaky.sql` en MySQL Workbench con el usuario `root`. El script crea la base `kamaky`, el usuario `usuario_kamaky`, las tablas y los datos de prueba.
2. Colocar la llave de Firebase del grupo en `src/main/resources/firebase/`. La llave no se sube a GitHub, se comparte de forma privada.
3. Abrir el proyecto en NetBeans con JDK 21, hacer Clean and Build y Run.
4. Entrar a **http://localhost**.

## Forma de trabajo
Cada integrante trabaja en su propia rama `feature/...` y abre un Pull Request hacia `main`. Otro integrante revisa y aprueba el Pull Request antes de unirlo.

## Avance 2
| Integrante | Historias de usuario |
|---|---|
| Luis | HU-009, HU-010, HU-016, HU-019 |
| Minor | HU-001, HU-003, HU-013, HU-015 |
| Roberto | HU-004, HU-005, HU-006, HU-007, HU-008, HU-017 |
| Katherine | HU-011, HU-012, HU-020 |

## Usuarios y seguridad

El sistema cuenta con autenticación mediante Spring Security,
contraseñas protegidas con BCrypt y dos roles: ADMIN y CLIENTE.
## Estado del avance 2
| Historia | Descripción | Responsable | Estado |
|---|---|---|---|
| HU-001 | Visualizar catálogo de productos | Minor | Pendiente |
| HU-004 | Agregar productos al carrito | Roberto | Pendiente |
| HU-007 | Consultar resumen del carrito | Roberto | Pendiente |
| HU-008 | Realizar un pedido | Roberto | Pendiente |
| HU-009 | Solicitar producto personalizado | Luis | Implementada |
| HU-010 | Consultar promociones | Luis | Implementada |
| HU-011 | Consultar información de contacto | Katherine | Pendiente |
| HU-012 | Consultar información del negocio | Katherine | Pendiente |
| HU-013 | Agregar productos al catálogo | Minor | Pendiente |
| HU-015 | Gestionar categorías | Minor | Pendiente |
| HU-016 | Gestionar promociones | Luis | Implementada |
| HU-020 | Gestionar información de contacto | Katherine | Pendiente |

Los usuarios nuevos se registran desde la opción Crear cuenta
y reciben automáticamente el rol CLIENTE.

Para crear un administrador de prueba local:

1. Registrar una cuenta desde la aplicación.
2. Ejecutar en MySQL la siguiente consulta, utilizando el correo
   de la cuenta registrada:

   UPDATE usuario
   SET rol = 'ADMIN'
   WHERE correo = 'admin1@gmail.com';

3. Cerrar sesión y volver a iniciarla.