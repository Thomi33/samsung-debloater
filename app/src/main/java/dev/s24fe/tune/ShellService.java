package dev.s24fe.tune;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Corre dentro del proceso de Shizuku, con los mismos permisos que "adb shell". */
public class ShellService extends IShell.Stub {
    @Override
    public String run(String cmd) {
        try {
            Process p = new ProcessBuilder("sh", "-c", cmd).redirectErrorStream(true).start();
            try (InputStream in = p.getInputStream()) {
                // InputStream.readAllBytes() recién existe en Android 13
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                byte[] chunk = new byte[8192];
                for (int n; (n = in.read(chunk)) != -1; ) buffer.write(chunk, 0, n);
                String out = new String(buffer.toByteArray(), StandardCharsets.UTF_8).trim();
                return p.waitFor() + "\n" + out;
            }
        } catch (Exception e) {
            return "-1\n" + e;
        }
    }

    @Override
    public void destroy() {
        System.exit(0);
    }
}
