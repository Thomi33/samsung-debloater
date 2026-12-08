package dev.s24fe.tune;

/** Lo que la app puede cambiar. Sin dependencias de Android: se prueba con "java -ea". */
final class Changes {
    static final String GAME = "com.epicgames.fortnite";

    /** {paquete, qué se pierde al desactivarlo} */
    static final String[][] PACKAGES = {
        // Apps: preguntar siempre, nunca vienen marcadas
        {"com.facebook.katana", "App: Facebook"},
        {"com.facebook.stella", "App: Meta AI (para gafas Ray-Ban Meta)"},
        {"com.oculus.twilight", "App: Meta Horizon (para visores de realidad virtual)"},
        {"com.linkedin.android", "App: LinkedIn"},
        {"com.netflix.mediaclient", "App: Netflix"},
        {"com.microsoft.skydrive", "App: OneDrive (también deja de respaldar fotos)"},
        {"com.microsoft.office.officehubrow", "App: Microsoft 365"},
        {"com.google.android.videos", "App: Google TV"},
        {"com.facebook.appmanager", "gestor de Facebook preinstalado"},
        {"com.facebook.services", "servicios de Facebook"},
        {"com.facebook.system", "instalador de Facebook"},
        {"com.facebook.aura", "recomendaciones de apps de Meta"},
        {"android.autoinstalls.config.samsung", "instalación automática de apps"},
        {"com.samsung.android.kidsinstaller", "Samsung Kids"},
        {"com.samsung.android.bixby.agent", "Bixby"},
        {"com.samsung.android.bixby.wakeup", "activar Bixby por voz"},
        {"com.samsung.android.bixbyvision.framework", "Bixby Vision"},
        {"com.samsung.android.bixby.ondevice.arae", "Bixby sin conexión (árabe)"},
        {"com.samsung.android.bixby.ondevice.enus", "Bixby sin conexión (inglés)"},
        {"com.samsung.android.bixby.ondevice.esmx", "Bixby sin conexión (español MX)"},
        {"com.samsung.android.bixby.ondevice.esus", "Bixby sin conexión (español US)"},
        {"com.samsung.android.visionintelligence", "análisis de imágenes de Bixby"},
        {"com.samsung.android.dqagent", "Telemetría: diagnóstico de calidad"},
        {"com.sec.android.diagmonagent", "Telemetría: envío de diagnósticos"},
        {"com.samsung.android.da.daagent", "NO desactivar si usás Mensajería dual"},
        {"com.samsung.android.rubin.app", "Telemetría: perfil de uso para personalización"},
        {"com.samsung.android.knox.analytics.uploader", "Telemetría: análisis de Knox"},
        {"com.samsung.android.voc", "Samsung Members"},
        {"com.samsung.android.aremoji", "AR Emoji"},
        {"com.samsung.android.app.camera.sticker.facearavatar.preload", "stickers AR de cámara"},
        {"com.samsung.android.widget.pictureframe", "widget marco de fotos"},
        {"com.samsung.android.app.watchmanagerstub", "NO desactivar si usás Galaxy Watch"},
        {"com.samsung.android.smartswitchassistant", "asistente de Smart Switch"},
        {"com.sec.android.easyMover.Agent", "agente de Smart Switch"},
        {"com.microsoft.appmanager", "NO desactivar si usás Enlace a Windows"},
        {"com.google.android.apps.tachyon", "Google Meet"},
        {"com.samsung.android.mdx.kit", "NO desactivar si usás Enlace a Windows"},
        {"com.samsung.android.beaconmanager", "detección de dispositivos cercanos"},
        {"com.samsung.android.smartsuggestions", "sugerencias y widgets inteligentes"},
        {"com.samsung.android.mdx", "NO desactivar si usás Enlace a Windows"},
        {"com.samsung.gpuwatchapp", "GPUWatch (herramienta de desarrollo)"},
        {"com.samsung.accessory.budsunitemgr", "NO desactivar si usás Galaxy Buds"},
        {"com.sec.imslogger", "Telemetría: registro de la telefonía IMS"},
        {"com.samsung.slsi.telephony.silentlogging", "Telemetría: registro silencioso del módem"},
        {"com.samsung.android.networkdiagnostic", "Telemetría: diagnóstico de red"},
        {"com.samsung.android.app.omcagent", "instalador de apps de la operadora"},
        {"com.sec.spp.push", "NO desactivar si querés notificaciones de apps Samsung"},
    };

    /** {clave de "settings global", valor nuevo, descripción} */
    static final String[][] SETTINGS = {
        {"window_animation_scale", "0.5", "Animaciones de ventana a 0.5x"},
        {"transition_animation_scale", "0.5", "Transiciones a 0.5x"},
        {"animator_duration_scale", "0.5", "Animador a 0.5x"},
        {"wifi_scan_always_enabled", "0", "Sin búsqueda de wifi con wifi apagado (ubicación menos precisa)"},
    };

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
        System.out.println("OK");
    }
}
