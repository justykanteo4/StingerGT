# Stinger GT Performance

App Android de panel de conducci�n y personalizaci�n para Kia Stinger GT, desarrollada sobre AA Torque.

## Estado actual

- App m�vil en espa�ol para elegir temas y ajustar brillo, intensidad ne�n y fondo.
- Panel Android Auto derivado del servicio de proyecci�n de AA Torque, con men� que aparece al tocar y se oculta autom�ticamente.
- Relojes con halo ne�n y agujas; las lecturas muestran `-` sin conexi�n para no inventar valores.
- Pantallas de rendimiento, registros, diagn�stico y veh�culo con lectura solamente donde a�n no hay integraci�n verificada.
- La app usa un identificador Android propio para poder instalarse junto a AA Torque.

La conexi�n directa ELM327, los PID Kia espec�ficos, las lecturas del coche, los controles de escritura, el emulador y la prueba en el Kia a�n requieren implementaci�n y validaci�n. No se env�an comandos CAN experimentales. El firmware original no se modifica.

## Android Auto

Se conserva el `CarActivityService` y el SDK de proyecci�n utilizados por AA Torque. Esta ruta no es una integraci�n oficial de Android for Cars ni garantiza que Android Auto muestre la app en todas las versiones, tel�fonos o unidades. El m�todo de proyecci�n no publicado puede depender de la versi�n de Android Auto y del m�todo de instalaci�n. AA Torque original queda intacto como alternativa.

## Compilaci�n

La compilaci�n de GitHub Actions es el m�todo recomendado. En Android Studio, clona este repositorio y ejecuta la tarea `assembleDebug` del m�dulo `app`.

## Licencia y origen

Este repositorio es un fork de [agronick/aa-torque](https://github.com/agronick/aa-torque), publicado bajo GNU GPL-3.0. Se conservan sus avisos y la licencia completa en `LICENSE.md`. Los cambios de este proyecto se distribuyen tambi�n bajo GPL-3.0. La integraci�n usa el SDK incluido en el repositorio y conserva el reconocimiento de AA Torque.

