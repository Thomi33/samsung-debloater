package dev.s24fe.tune;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {
    private record Change(Drawable icon, String description, String apply, String undo) {}

    private TextView status, log;
    private Button apply, restore;
    private IShell shell;
    /** Cada cambio aplicado: clave = comando, valor = cómo deshacerlo. */
    private SharedPreferences undo;
    private Shizuku.UserServiceArgs args;

    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            shell = IShell.Stub.asInterface(binder);
            ready(true, "Conectado a Shizuku.");
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            shell = null;
            ready(false, "Se perdió la conexión con Shizuku.");
        }
    };
    private final Shizuku.OnBinderReceivedListener received = this::connect;
    private final Shizuku.OnBinderDeadListener dead =
            () -> ready(false, "Shizuku se detuvo. Volvé a iniciarlo.");
    private final Shizuku.OnRequestPermissionResultListener permission = (code, result) -> connect();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        undo = getSharedPreferences("undo", MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);
        status = new TextView(this);
        status.setPadding(dp(24), dp(8), dp(24), dp(16));
        apply = button("Aplicar cambios…", v -> background(this::plan));
        restore = button("Restaurar todo", v -> background(this::restoreAll));
        log = new TextView(this);
        log.setTextIsSelectable(true);
        log.setPadding(dp(24), dp(16), dp(24), dp(16));
        ScrollView scroll = new ScrollView(this);
        scroll.addView(log);
        root.addView(status);
        root.addView(apply);
        root.addView(restore);
        root.addView(scroll);
        setContentView(root);

        if (!Build.MANUFACTURER.equalsIgnoreCase("samsung")) {
            ready(false, "Esta app es solo para equipos Samsung.");
            return;
        }
        ready(false, "Shizuku no está iniciado. Abrí Shizuku, tocá Iniciar y volvé acá. "
                + "Hay que repetirlo después de cada reinicio del teléfono.");
        args = new Shizuku.UserServiceArgs(new ComponentName(this, ShellService.class))
                .daemon(false).processNameSuffix("shell").version(1);
        Shizuku.addBinderDeadListener(dead);
        Shizuku.addRequestPermissionResultListener(permission);
        Shizuku.addBinderReceivedListenerSticky(received);
    }

    @Override
    protected void onDestroy() {
        Shizuku.removeBinderReceivedListener(received);
        Shizuku.removeBinderDeadListener(dead);
        Shizuku.removeRequestPermissionResultListener(permission);
        if (shell != null) Shizuku.unbindUserService(args, connection, true);
        super.onDestroy();
    }

    private void connect() {
        if (!Shizuku.pingBinder()) return;
        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
            Shizuku.bindUserService(args, connection);
        } else if (Shizuku.shouldShowRequestPermissionRationale()) {
            ready(false, "Permiso denegado: autorizá Samsung Debloater dentro de Shizuku.");
        } else {
            Shizuku.requestPermission(0);
        }
    }

    private Button button(String text, View.OnClickListener onClick) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(onClick);
        return b;
    }

    private void ready(boolean ok, String message) {
        runOnUiThread(() -> {
            status.setText(message);
            apply.setEnabled(ok);
            restore.setEnabled(ok);
        });
    }

    private interface Task { void run() throws RemoteException; }

    private void background(Task task) {
        apply.setEnabled(false);
        restore.setEnabled(false);
        new Thread(() -> {
            try {
                task.run();
            } catch (Exception e) {
                print("Error: " + e);
            }
            runOnUiThread(() -> {
                apply.setEnabled(shell != null);
                restore.setEnabled(shell != null);
            });
        }).start();
    }

    private void print(String line) {
        runOnUiThread(() -> log.append(line + "\n"));
    }

    /** Salida del comando, o excepción si falla. */
    private String sh(String cmd) throws RemoteException {
        String[] result = shell.run(cmd).split("\n", 2);
        String out = result.length > 1 ? result[1] : "";
        if (!result[0].equals("0")) throw new IllegalStateException(cmd + " → " + out);
        return out;
    }

    /** Arma la lista con lo que todavía falta aplicar en este equipo. */
    private void plan() throws RemoteException {
        List<Change> changes = new ArrayList<>();
        List<String> installed = Arrays.asList(sh("pm list packages --user 0").split("\\s+"));
        for (String[] s : Changes.SETTINGS) {
            String now = sh("settings get global " + s[0]);
            if (!now.equals(s[1])) {
                changes.add(new Change(icon("com.android.settings"), s[3], "settings put global " + s[0] + " " + s[1],
                        Changes.undoSetting(s[0], now)));
            }
        }
        if (installed.contains("package:" + Changes.GAME)) {
            String mode = Changes.currentGameMode(sh("cmd game list-modes " + Changes.GAME));
            if (mode != null && !mode.equals("performance")) {
                changes.add(new Change(icon(Changes.GAME), "Prioriza el rendimiento. Puede calentar más.",
                        "cmd game mode performance " + Changes.GAME,
                        "cmd game mode " + mode + " " + Changes.GAME));
            }
            if (!sh("cmd deviceidle whitelist").contains("," + Changes.GAME + ",")) {
                changes.add(new Change(icon(Changes.GAME), "El sistema no lo limita para ahorrar batería.",
                        "cmd deviceidle whitelist +" + Changes.GAME,
                        "cmd deviceidle whitelist -" + Changes.GAME));
            }
        }
        // Se desactivan en vez de desinstalar: Android 17 no deja quitar apps de sistema
        List<String> enabled = Arrays.asList(sh("pm list packages -e --user 0").split("\\s+"));
        for (String[] p : Changes.PACKAGES) {
            if (enabled.contains("package:" + p[0])) {
                changes.add(new Change(icon(p[0]), p[2], "pm disable-user --user 0 " + p[0],
                        "pm enable --user 0 " + p[0]));
            }
        }
        runOnUiThread(() -> choose(changes));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private Drawable icon(String pkg) {
        try {
            return getPackageManager().getApplicationIcon(pkg);
        } catch (PackageManager.NameNotFoundException e) {
            return getPackageManager().getDefaultActivityIcon();
        }
    }

    /** Fila con icono, nombre, descripción y casilla. Tocar cualquier parte la marca. */
    private View row(Change c, CheckBox box) {
        ImageView image = new ImageView(this);
        image.setImageDrawable(c.icon());

        TextView name = new TextView(this);
        name.setText(Changes.nameOf(c.apply()));
        name.setTextAppearance(android.R.style.TextAppearance_DeviceDefault_Medium);
        TextView description = new TextView(this);
        description.setText(c.description());
        description.setTextAppearance(android.R.style.TextAppearance_DeviceDefault_Small);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(dp(16), 0, dp(8), 0);
        texts.addView(name);
        texts.addView(description);

        box.setContentDescription(name.getText());
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(24), dp(10), dp(16), dp(10));
        row.addView(image, dp(40), dp(40));
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        row.addView(box);
        row.setOnClickListener(v -> box.toggle());
        return row;
    }

    private void choose(List<Change> changes) {
        if (changes.isEmpty()) {
            print("No queda nada por cambiar.");
            return;
        }
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        List<CheckBox> boxes = new ArrayList<>();
        for (Change c : changes) {
            CheckBox box = new CheckBox(this);
            // De los paquetes, solo la telemetría viene marcada; el resto se elige a mano
            box.setChecked(!c.apply().startsWith("pm ") || c.description().startsWith("Telemetría"));
            boxes.add(box);
            list.addView(row(c, box));
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        new AlertDialog.Builder(this)
                .setTitle("¿Qué querés desactivar o ajustar?")
                .setView(scroll)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Aplicar", (d, w) -> {
                    List<Change> chosen = new ArrayList<>();
                    for (int i = 0; i < boxes.size(); i++) {
                        if (boxes.get(i).isChecked()) chosen.add(changes.get(i));
                    }
                    background(() -> {
                        for (Change c : chosen) applyOne(c);
                        print("Listo.");
                    });
                })
                .show();
    }

    private static String failure(String cmd, Exception e) {
        String message = String.valueOf(e.getMessage());
        return "✗ " + Changes.nameOf(cmd) + ": no se pudo. "
                + message.substring(message.indexOf(" → ") + 1);
    }

    private void applyOne(Change c) throws RemoteException {
        boolean first = !undo.contains(c.apply());
        // Se guarda antes de ejecutar, por si la app muere a mitad de camino
        if (first) undo.edit().putString(c.apply(), c.undo()).commit();
        try {
            sh(c.apply());
            print("✓ " + Changes.nameOf(c.apply()));
        } catch (IllegalStateException e) {
            if (first) undo.edit().remove(c.apply()).commit();
            print(failure(c.apply(), e));
        }
    }

    private void restoreAll() throws RemoteException {
        for (Map.Entry<String, ?> e : undo.getAll().entrySet()) {
            String cmd = (String) e.getValue();
            try {
                sh(cmd);
                undo.edit().remove(e.getKey()).commit();
                print("✓ " + Changes.nameOf(cmd) + ": restaurado");
            } catch (IllegalStateException ex) {
                print(failure(cmd, ex));
            }
        }
        print("Restauración terminada.");
    }
}
