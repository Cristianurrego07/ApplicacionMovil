# PagoFlex

App Android para gestionar compromisos de pago. Usa Kotlin, Jetpack Compose y Retrofit. El backend `microserviciosPF` usa Java 21, Spring Boot y MySQL.

## Flujos por rol

- **Cliente** · Consulta compromisos, registra pagos de demostración, revisa comprobantes y reporta problemas. Puede enviar mensajes y adjuntar archivos a sus reportes.
- **Ejecutivo** · Busca clientes por nombre o RUT, asigna compromisos, gestiona cuotas y crea agentes de su empresa.
- **Agente** · Atiende los reportes de su empresa, intercambia mensajes y archivos de hasta 5 MB con el cliente y resuelve el cobro.

La foto de perfil se guarda en el servidor. Android usa WorkManager para los recordatorios de vencimiento.

## Backend

| Módulo | Puerto | Función |
|---|---:|---|
| Eureka | `8761` | Registro y descubrimiento de servicios |
| Gateway | `8080` | Entrada de la app y enrutamiento de solicitudes |
| Usuarios | `8081` | Cuentas, sesiones, empresas y perfiles |
| Cobranza | `8083` | Compromisos, cuotas, pagos y comprobantes |
| Hábito | `8084` | Avisos, estadísticas y reconocimientos |
| Reportes | `8085` | Atención, conversaciones y adjuntos |

## Ejecutar en local

1. Inicia MySQL, Eureka, los cuatro servicios de negocio y el Gateway.
2. Abre este repositorio en Android Studio, sincroniza Gradle y selecciona un emulador con API 24 o superior.
3. Conecta el emulador al Gateway local en el puerto 8080 y ejecuta la app desde Android Studio.

## Pruebas

- **Android** · 24 pruebas unitarias de validación, formularios y reglas de cuotas.
- **Backend** · 230 pruebas unitarias y de integración entre los seis módulos.
