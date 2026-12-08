# Samsung Debloater

App de Android **solo para Samsung** que aplica y revierte, sin computadora, una
serie de ajustes probados en un Galaxy S24 FE (SM-S721B, One UI, Android 16 y 17).

> [!IMPORTANT]
> **La app necesita [Shizuku](https://shizuku.rikka.app/) para funcionar. Sin él no
> hace nada. Después de cada reinicio del teléfono hay que volver a iniciar Shizuku.**
>
> Los cambios ya aplicados se conservan al reiniciar; Shizuku solo hace falta para
> aplicar o restaurar.

## Capturas

| Elegís qué desactivar | Ves el resultado |
|---|---|
| <img src="docs/lista.png" width="300" alt="Lista de apps con icono, nombre, descripción y casilla para marcar"> | <img src="docs/resultado.png" width="300" alt="Pantalla principal con los botones Aplicar cambios y Restaurar todo y el resultado de cada cambio"> |

## Por qué Shizuku

Desactivar paquetes o escribir ajustes del sistema requiere
permisos de `shell`, que Android no otorga a una app común. Shizuku ejecuta esos
comandos con la depuración inalámbrica del propio teléfono. No requiere root.

## Descargas

- **[Shizuku 13.6.0 (APK oficial)](https://github.com/RikkaApps/Shizuku/releases/download/v13.6.0/shizuku-v13.6.0.r1086.2650830c-release.apk)**
  · [versiones más nuevas](https://github.com/RikkaApps/Shizuku/releases/latest)
- **[Samsung Debloater](https://github.com/Thomi33/samsung-debloater/releases/latest)**

Si Samsung bloquea la instalación del APK, revisá Ajustes → Seguridad y
privacidad → **Bloqueador automático**. Si lo desactivás para instalar, volvé a
activarlo después.

## Activar ADB por red (depuración inalámbrica)

No hace falta computadora. Necesitás estar conectado a una red wifi.

**Una sola vez:**

1. Activá las opciones de desarrollador: Ajustes → Acerca del teléfono →
   Información de software → tocá 7 veces **Número de compilación**.
2. Abrí Shizuku y, en «Iniciar mediante depuración inalámbrica», tocá
   **Emparejar**. Permitile las notificaciones.
3. Andá a Ajustes → Opciones de desarrollador → **Depuración inalámbrica**:
   activala y tocá sobre el texto para entrar.
4. Tocá **Vincular dispositivo con código de vinculación** y dejá ese cuadro
   abierto. El «dispositivo» es el propio Shizuku.
5. Bajá el panel de notificaciones y escribí el código en la notificación de Shizuku.
6. Volvé a Shizuku y tocá **Iniciar**.

**Para volver a usar la app (por ejemplo, después de reiniciar):**

1. Conectate a wifi y activá la Depuración inalámbrica.
2. Abrí Shizuku y tocá **Iniciar**.
3. Abrí Samsung Debloater. La primera vez, autorizá el permiso de Shizuku.

## Antes de jugar: desactivá ADB

Cuando termines de aplicar los cambios, y **antes de jugar**, desactivá la
**Depuración inalámbrica** (y la depuración por USB, si la tenés activada) en
Opciones de desarrollador.

**Las optimizaciones persisten:** no dependen de que ADB ni Shizuku sigan activos.
Al desactivarlo, Shizuku puede detenerse; para volver a usar la app, repetí los
pasos de arriba.

## Qué cambia

| Cambio | Efecto secundario |
|---|---|
| Animaciones a 0.5x | Ninguno conocido |
| `wifi_scan_always_enabled` a 0 | Ubicación menos precisa con el wifi apagado |
| Fortnite: modo rendimiento y sin ahorro de batería | Puede gastar más batería y calentar más |
| Desactivar apps y paquetes preinstalados (`pm disable-user --user 0`) | Se pierde la función de cada uno |

La lista de paquetes y lo que se pierde con cada uno está en
[`Changes.java`](app/src/main/java/dev/s24fe/tune/Changes.java). Antes de aplicar,
la app muestra cada elemento con su icono, nombre y descripción: **de los paquetes, solo los de telemetría vienen marcados**.
El resto lo elegís vos, incluidas apps como Facebook, las de Meta o Netflix si
están instaladas. Desactivar telemetría es sobre todo una mejora de
privacidad: no esperes notarlo en el rendimiento. Desactivar conserva la app y sus datos. Si el sistema no deja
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

## Equipos probados

| Equipo | Resultado |
|---|---|
| Galaxy S24 FE (SM-S721B), Android 17 | Aplicar y **Restaurar todo** verificados |
| Galaxy A15 4G (SM-A155F) | Una usuaria la instaló y aplicó cambios, y reportó que el teléfono anduvo bien al jugar. Restaurar con la app no está verificado en este modelo |

Usala bajo tu responsabilidad.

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
