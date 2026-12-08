package dev.s24fe.tune;

/** Lo que la app puede cambiar. Sin dependencias de Android: se prueba con "java -ea". */
final class Changes {
    static final String GAME = "com.epicgames.fortnite";

    /** {paquete, nombre, descripción}. Las que empiezan con "Telemetría" vienen marcadas. */
    static final String[][] PACKAGES = {
        {"com.facebook.katana", "Facebook", "Red social."},
        {"com.facebook.stella", "Meta AI", "Para las gafas Ray-Ban Meta. Sin las gafas, casi no se usa."},
        {"com.oculus.twilight", "Meta Horizon", "Para visores de realidad virtual Meta Quest."},
        {"com.linkedin.android", "LinkedIn", "Red social de trabajo."},
        {"com.netflix.mediaclient", "Netflix", "Películas y series."},
        {"com.microsoft.skydrive", "OneDrive", "Nube de Microsoft. Si respalda tus fotos, dejará de hacerlo."},
        {"com.microsoft.office.officehubrow", "Microsoft 365", "Word, Excel y PowerPoint."},
        {"com.google.android.videos", "Google TV", "Alquiler y compra de películas."},
        {"com.facebook.appmanager", "Gestor de Facebook", "Actualiza las apps de Facebook por su cuenta."},
        {"com.facebook.services", "Servicios de Facebook", "Componente preinstalado para las apps de Facebook."},
        {"com.facebook.system", "Instalador de Facebook", "Instala las apps de Facebook."},
        {"com.facebook.aura", "Recomendaciones de Meta", "Sugiere apps para instalar."},
        {"android.autoinstalls.config.samsung", "Instalación automática", "Lista de apps que se instalan solas al configurar el teléfono."},
        {"com.samsung.android.kidsinstaller", "Samsung Kids", "Modo para niños."},
        {"com.samsung.android.bixby.agent", "Bixby", "Asistente de voz de Samsung."},
        {"com.samsung.android.bixby.wakeup", "Activar Bixby por voz", "Escucha la frase para llamar a Bixby."},
        {"com.samsung.android.bixbyvision.framework", "Bixby Vision", "Reconoce cosas con la cámara."},
        {"com.samsung.android.bixby.ondevice.arae", "Bixby en árabe", "Idioma para usar Bixby sin conexión."},
        {"com.samsung.android.bixby.ondevice.enus", "Bixby en inglés", "Idioma para usar Bixby sin conexión."},
        {"com.samsung.android.bixby.ondevice.esmx", "Bixby en español (México)", "Idioma para usar Bixby sin conexión."},
        {"com.samsung.android.bixby.ondevice.esus", "Bixby en español (EE. UU.)", "Idioma para usar Bixby sin conexión."},
        {"com.samsung.android.visionintelligence", "Análisis de imágenes", "Lo usa Bixby Vision."},
        {"com.samsung.android.dqagent", "Diagnóstico de calidad", "Telemetría de Samsung."},
        {"com.sec.android.diagmonagent", "Envío de diagnósticos", "Telemetría: manda informes de uso y errores a Samsung."},
        {"com.samsung.android.da.daagent", "Mensajería dual", "Permite usar dos cuentas de una misma app. Si la usás, dejala activa."},
        {"com.samsung.android.rubin.app", "Servicio de personalización", "Telemetría: arma un perfil según cómo usás el teléfono."},
        {"com.samsung.android.knox.analytics.uploader", "Análisis de Knox", "Telemetría: envía datos de uso de Knox."},
        {"com.samsung.android.voc", "Samsung Members", "Soporte, novedades y comunidad de Samsung."},
        {"com.samsung.android.aremoji", "AR Emoji", "Crea un avatar animado con tu cara."},
        {"com.samsung.android.app.camera.sticker.facearavatar.preload", "Stickers de cámara", "Stickers animados para la cámara."},
        {"com.samsung.android.widget.pictureframe", "Marco de fotos", "Widget para mostrar fotos en el inicio."},
        {"com.samsung.android.app.watchmanagerstub", "Galaxy Watch", "Conexión con relojes Samsung. Si tenés uno, dejala activa."},
        {"com.samsung.android.smartswitchassistant", "Asistente de Smart Switch", "Ayuda a pasar datos a un teléfono nuevo."},
        {"com.sec.android.easyMover.Agent", "Agente de Smart Switch", "Ayuda a pasar datos a un teléfono nuevo."},
        {"com.microsoft.appmanager", "Enlace a Windows", "Conecta el teléfono con la PC. Si lo usás, dejalo activo."},
        {"com.google.android.apps.tachyon", "Google Meet", "Videollamadas."},
        {"com.samsung.android.mdx.kit", "Complemento de Enlace a Windows", "Si usás Enlace a Windows, dejalo activo."},
        {"com.samsung.android.beaconmanager", "Dispositivos cercanos", "Detecta dispositivos que están cerca."},
        {"com.samsung.android.smartsuggestions", "Sugerencias inteligentes", "Widget que sugiere apps y acciones."},
        {"com.samsung.android.mdx", "Servicio de Enlace a Windows", "Si usás Enlace a Windows, dejalo activo."},
        {"com.samsung.gpuwatchapp", "GPUWatch", "Herramienta para desarrolladores de juegos."},
        {"com.samsung.accessory.budsunitemgr", "Galaxy Buds", "Conexión con auriculares Samsung. Si tenés unos, dejala activa."},
        {"com.sec.imslogger", "Registro de llamadas por datos", "Telemetría: guarda registros técnicos de la telefonía."},
        {"com.samsung.slsi.telephony.silentlogging", "Registro del módem", "Telemetría: guarda registros técnicos de la señal."},
        {"com.samsung.android.networkdiagnostic", "Diagnóstico de red", "Telemetría sobre la conexión."},
        {"com.samsung.android.app.omcagent", "Apps de la operadora", "Instala apps elegidas por tu operadora."},
        {"com.sec.spp.push", "Samsung Push", "Notificaciones de las apps de Samsung. Sin esto pueden no llegar."},
    };

    /** {clave de "settings global", valor nuevo, nombre, descripción} */
    static final String[][] SETTINGS = {
        {"window_animation_scale", "0.5", "Ventanas más rápidas", "Acorta la animación al abrir ventanas."},
        {"transition_animation_scale", "0.5", "Transiciones más rápidas", "Acorta el paso de una pantalla a otra."},
        {"animator_duration_scale", "0.5", "Efectos más rápidos", "Acorta las animaciones dentro de las apps."},
        {"wifi_scan_always_enabled", "0", "No buscar wifi si está apagado", "La ubicación puede ser menos precisa."},
    };

    /** Nombre legible de lo que toca un comando, para no mostrar identificadores. */
    static String nameOf(String cmd) {
        for (String[] p : PACKAGES) if (cmd.endsWith(" " + p[0])) return p[1];
        for (String[] s : SETTINGS) if ((cmd + " ").contains(" " + s[0] + " ")) return s[2];
        if (cmd.startsWith("cmd game ")) return "Fortnite: modo rendimiento";
        if (cmd.startsWith("cmd deviceidle ")) return "Fortnite: sin ahorro de batería";
        return cmd;
    }

    static String undoSetting(String key, String previous) {
        if (previous.equals("null")) return "settings delete global " + key;
        // El valor previo viene del sistema: solo se acepta un número
        if (!previous.matches("[0-9]+(\\.[0-9]+)?")) throw new IllegalArgumentException(previous);
        return "settings put global " + key + " " + previous;
    }

    /** Modo actual según "cmd game list-modes", o null si no se reconoce. */
    static String currentGameMode(String listModes) {
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("current mode: (standard|performance|battery|custom)\\b").matcher(listModes);
        return m.find() ? m.group(1) : null;
    }

    public static void main(String[] args) {
        assert "performance".equals(currentGameMode("x current mode: performance, available game modes: []"));
        assert currentGameMode("sin modos") == null;
        assert undoSetting("a", "null").equals("settings delete global a");
        assert undoSetting("a", "1.0").equals("settings put global a 1.0");
        try {
            undoSetting("a", "1; reboot");
            throw new AssertionError("aceptó un valor no numérico");
        } catch (IllegalArgumentException expected) {
        }
        assert nameOf("pm enable --user 0 com.netflix.mediaclient").equals("Netflix");
        assert nameOf("settings delete global animator_duration_scale").equals("Efectos más rápidos");
        assert nameOf("settings put global window_animation_scale 1.0").equals("Ventanas más rápidas");
        System.out.println("OK");
    }
}
