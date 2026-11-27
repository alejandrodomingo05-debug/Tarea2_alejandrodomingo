# TAREA2_alejandrodomingo

Gestión de una clínica dental (Acceso a Datos, 2º DAM). Java 8 + Maven + MySQL (JDBC).

## Puesta en marcha
1. Arrancar MySQL (XAMPP → Start).
2. Importar en MySQL el script `src/main/resources/clinica_alejandrodomingo.sql`
   (phpMyAdmin → Importar). Crea la BD `clinica_alejandrodomingo` con datos de ejemplo.
   Se puede volver a importar las veces que haga falta: borra la BD y la crea de cero.
3. Si MySQL tiene contraseña, escribirla en `src/main/resources/db.properties`.
4. Importar en Eclipse: *File → Import → Maven → Existing Maven Projects*.
5. Ejecutar `vista.Principal`.

## Usuarios de prueba
| Usuario | Contraseña | Perfil |
|---|---|---|
| admin | admin | Administrador General (en `application.properties`) |
| luisdbb | miP@ss | Secretariado |
| camila | cam1las | Secretariado |
| patrigc | patri | Enfermería |
| gcasas | gcasas | Cirugía |

Pacientes de ejemplo: Marta López (NIF 12345678Z) y Jorge Martín (NIF 87654321X).
Alergias de ejemplo (ficheros): ids 1, 2 y 3.

## Estructura por capas
| Paquete | Capa | Contenido |
|---|---|---|
| `modelo` | Modelo | Entidades (Empleado, Paciente, Alergia, Sesion...) |
| `dao` | Acceso a datos | `ConexionBD` (Singleton) y los DAO: únicos que tocan la BD y los ficheros |
| `servicio` | Servicios (controladora) | Lógica de los CU y validaciones |
| `vista` | Vista | `Principal` (main y menús), pantallas de cada CU y lectura de teclado |

## Casos de uso
- **CU1** Login/Logout: admin desde `application.properties`, resto desde la BD.
- **CU2** Alta de empleado (Secretariado y Admin): BD, en una transacción.
- **CU3** Alergias (Enfermería y Admin): ficheros binarios, uno por alergia.
- **CU4** Pacientes (Secretariado y Admin): crear, modificar y buscar con filtros.
- **CU6** Ver su ficha (Cirugía).

## Decisiones
- El perfil **Cirugía** tiene su propio menú con el CU6.
- Las alergias del historial se guardan en la BD solo como id (`historial_alergia`), porque
  las alergias viven en ficheros (CU3); al mostrar un paciente se completan leyendo sus ficheros.
- La BD calcula los ids automáticamente (`AUTO_INCREMENT`); las alergias usan el mayor id + 1.
