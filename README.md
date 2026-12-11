# Stinger GT Performance

App Android de panel de conducción y personalización para Kia Stinger GT, desarrollada sobre AA Torque.

## Estado actual

- App móvil en español para elegir temas y ajustar brillo, intensidad neón y fondo.
- Panel Android Auto derivado del servicio de proyección de AA Torque, con menú que aparece al tocar y se oculta automáticamente.
- Relojes con halo neón y agujas; las lecturas muestran `—` sin conexión para no inventar valores.
- Cliente Bluetooth clásico ELM327 de solo lectura y sondeo de PID SAE estándar: RPM, velocidad, temperatura del refrigerante, temperatura del aceite cuando la ECU la anuncia, y presión de sobrealimentación solo cuando se leen presión de admisión y presión barométrica.
- Pantallas de rendimiento, registros, diagnóstico y vehículo con lectura solamente donde aún no hay integración verificada.
- Para conservar la ruta de proyección reconocida por AA Torque, la APK recupera el identificador original `com.aatorque.stats`. No se puede instalar a la vez que AA Torque; la APK original sigue disponible en el historial del repositorio.

La conexión ELM327 está implementada, pero todavía necesita compilación y prueba física en el coche. Los PID Kia específicos, potencia/par estimados, otros sensores, lectura de códigos y actualización dentro de la app requieren trabajo adicional. No se envían comandos de escritura ni CAN experimentales. El firmware original no se modifica.

## Android Auto

Se conserva el `CarActivityService`, el SDK y el identificador de paquete de AA Torque para intentar mantener su reconocimiento. Esta ruta de proyección no es una integración oficial de Android for Cars ni garantiza que Android Auto muestre la app en todas las versiones, teléfonos o unidades. Al compartir el identificador, no pueden instalarse simultáneamente AA Torque y Stinger GT; se puede reinstalar AA Torque desde su código fuente si se quiere volver atrás.

## Compilación

GitHub Actions compila APK de depuración al enviar cambios a `stinger-gt-app`. Las publicaciones etiquetadas `v*` crean una Release firmada; para ello hay que configurar una clave de firma estable en los secretos del repositorio. En Android Studio, clona este repositorio y ejecuta `assembleDebug` del módulo `app`.

## Licencia y origen

Este repositorio es un fork de [agronick/aa-torque](https://github.com/agronick/aa-torque), publicado bajo GNU GPL-3.0. Se conservan sus avisos y la licencia completa en `LICENSE.md`. Los cambios de este proyecto se distribuyen también bajo GPL-3.0. La integración usa el SDK incluido en el repositorio y conserva el reconocimiento de AA Torque.
