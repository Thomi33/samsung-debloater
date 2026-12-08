# Samsung Debloater

App de Android **solo para Samsung** que aplica y revierte, sin computadora, una
serie de ajustes probados en un Galaxy S24 FE (SM-S721B, One UI, Android 16 y 17).

> [!IMPORTANT]
> **La app necesita [Shizuku](https://shizuku.rikka.app/) para funcionar. Sin él no
> hace nada. Después de cada reinicio del teléfono hay que volver a iniciar Shizuku.**
>
> Los cambios ya aplicados se conservan al reiniciar; Shizuku solo hace falta para
> aplicar o restaurar.

## Por qué Shizuku

Desactivar paquetes o escribir ajustes del sistema requiere
permisos de `shell`, que Android no otorga a una app común. Shizuku ejecuta esos
comandos con la depuración inalámbrica del propio teléfono. No requiere root.

## Preparación (una sola vez)

1. Instalá Shizuku desde su sitio oficial o Play Store.
2. Activá las opciones de desarrollador: Ajustes → Acerca del teléfono →
   Información de software → tocá 7 veces «Número de compilación».
3. En Opciones de desarrollador, activá **Depuración inalámbrica**.
4. En Shizuku, elegí «Iniciar mediante depuración inalámbrica» → **Emparejar** y
   seguí las instrucciones.

## En cada reinicio

1. Conectate a una red wifi.
2. Verificá que la Depuración inalámbrica siga activada.
3. Abrí Shizuku y tocá **Iniciar**.
4. Abrí Samsung Debloater. La primera vez, autorizá el permiso de Shizuku.

## Qué cambia

| Cambio | Efecto secundario |
|---|---|
| Animaciones a 0.5x | Ninguno conocido |
| `wifi_scan_always_enabled` a 0 | Ubicación menos precisa con el wifi apagado |
| Fortnite: modo rendimiento y sin ahorro de batería | Puede gastar más batería y calentar más |
| Desactivar paquetes preinstalados (`pm disable-user --user 0`) | Se pierde la función de cada uno |

La lista de paquetes y lo que se pierde con cada uno está en
[`Changes.java`](app/src/main/java/dev/s24fe/tune/Changes.java). Antes de aplicar,
la app muestra la lista: **ningún paquete viene marcado**, marcá solo los que quieras
desactivar. Desactivar conserva la app y sus datos. Si el sistema no deja
desactivar alguno, la app lo muestra con ✗ y no cambia nada.

## Restaurar

**Restaurar todo** deshace lo que aplicó la app, con los valores que tenía tu
teléfono antes.

- Restaurá **antes** de desinstalar la app o borrar sus datos: ahí se guarda qué
  deshacer.
- Si ya lo perdiste, un paquete se reactiva desde una PC con
  `adb shell pm enable NOMBRE_DEL_PAQUETE`.

## Lo que no hace

- No promete más FPS. En las pruebas, la mejora en Fortnite no se pudo atribuir a
  un cambio concreto; la temperatura y jugar mientras se carga influyen mucho.
- No modifica GOS, los límites térmicos, el driver de GPU ni archivos del juego.

Probada en el S24 FE con Android 17. En un Galaxy A15 (SM-A155F, Android 14) del
Samsung Remote Test Lab solo se probaron comandos por `adb`, porque el laboratorio
desinstala Shizuku. Usala bajo tu responsabilidad.

## Compilar

Requiere JDK 17 o superior y el SDK de Android 36. Creá `local.properties` con
`sdk.dir=/ruta/al/android-sdk` y ejecutá:

```bash
./gradlew assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/`.

Prueba de la lógica que no depende de Android:

```bash
java -ea app/src/main/java/dev/s24fe/tune/Changes.java
```

## Licencia

MIT. Ver [LICENSE](LICENSE). Proyecto no afiliado a Samsung, Epic Games ni Shizuku.
