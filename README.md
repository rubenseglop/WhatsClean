# WhatsClean

Aplicación Android para revisar vídeos almacenados en el teléfono y ayudar a identificar contenido que quizá ya no necesites. Su criterio es conservador: ayuda a revisar, no decide qué borrar.

## Funciones y criterios
- Inventario local de vídeos del dispositivo.
- Análisis visual mediante fotogramas representativos y etiquetas de ML Kit.
- Señales de protección para contenido que podría ser personal, como personas o mascotas.
- Resultados pensados para facilitar la revisión manual.
- No clasifica automáticamente un vídeo como basura por no detectar personas u objetos.
- No elimina ni modifica vídeos.

## Privacidad y seguridad
El análisis se realiza en el dispositivo. Los vídeos no se suben a un servidor. No necesitas una cuenta. Revisa siempre el contenido antes de decidir qué conservar o eliminar; WhatsClean no borra archivos.

## Requisitos
- Android 10 (API 29) o posterior.

## Descargar
Versión estable: **1.2.2**. [Descargar desde GitHub Releases](https://github.com/rubenseglop/WhatsClean/releases).

## Actualizaciones
Al abrir la aplicación se comprueba si existe una versión posterior en GitHub Releases. Si la hay, puedes descargar el APK y abrir el instalador del sistema. Android solicita confirmación antes de instalar.

Los cambios en main activan GitHub Actions, que compila y publica la APK firmada. Actualiza versionCode y versionName en app/build.gradle.kts para cada versión.

## Firma de publicación
WhatsClean utiliza el certificado maestro común de las nueve aplicaciones. La clave privada se almacena como secreto de GitHub Actions y nunca debe añadirse al repositorio. Secretos requeridos: SIGNING_KEYSTORE_BASE64, KEYSTORE_PASSWORD, KEY_ALIAS y KEY_PASSWORD.

## Compilar
Con JDK 17, Android SDK y Gradle:

~~~bash
gradle :app:assembleDebug
~~~

APK de depuración: app/build/outputs/apk/debug/app-debug.apk.

## Licencia

Este proyecto se distribuye bajo la **Apache License 2.0**. Consulta el archivo [LICENSE](LICENSE) para ver el texto completo.

Copyright 2026 rubenseglop.
