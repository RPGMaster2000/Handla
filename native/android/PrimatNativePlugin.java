package se.handla.prototype;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.text.InputType;
import android.util.Base64;
import android.view.WindowManager;
import android.widget.EditText;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.net.ssl.HttpsURLConnection;

@CapacitorPlugin(name = "PrimatNative")
public class PrimatNativePlugin extends Plugin {
    private static final String ALIAS = "smahandla.primat.aes.v1";
    private static final long DAY = 86400000L;
    private static final Object LOCK = new Object();
    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    private SharedPreferences prefs() {
        return getContext().getSharedPreferences("primat_native_v1", Context.MODE_PRIVATE);
    }
    private SecretKey key(boolean create) throws Exception {
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        if (ks.containsAlias(ALIAS)) return (SecretKey) ks.getKey(ALIAS, null);
        if (!create) throw new IllegalStateException("Missing key");
        KeyGenerator g = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        g.init(new KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setKeySize(256).build());
        return g.generateKey();
    }
    private void saveKey(String value) throws Exception {
        synchronized (LOCK) {
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE, key(true));
            byte[] data = c.doFinal(value.getBytes(StandardCharsets.UTF_8));
            if (!prefs().edit().putString("iv", Base64.encodeToString(c.getIV(), Base64.NO_WRAP))
                .putString("cipher", Base64.encodeToString(data, Base64.NO_WRAP)).commit()) throw new IllegalStateException("Save failed");
        }
    }
    private String readKey() throws Exception {
        String data = prefs().getString("cipher", null), iv = prefs().getString("iv", null);
        if (data == null || iv == null) return "";
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, key(false), new GCMParameterSpec(128, Base64.decode(iv, Base64.NO_WRAP)));
        return new String(c.doFinal(Base64.decode(data, Base64.NO_WRAP)), StandardCharsets.UTF_8);
    }
    private JSObject status() {
        JSObject result = new JSObject();
        boolean saved = false;
        synchronized (LOCK) {
            try { saved = !readKey().isEmpty(); } catch (Exception ignored) {}
            result.put("hasKey", saved);
            result.put("lastAttempt", prefs().getLong("lastAttempt", 0L));
        }
        return result;
    }
    @PluginMethod public void getStatus(PluginCall call) {
        worker.execute(() -> call.resolve(status()));
    }
    // Enter the secret in a native password dialog, not the WebView or JavaScript bridge.
    @PluginMethod public void configureKey(PluginCall call) {
        getActivity().runOnUiThread(() -> {
            EditText field = new EditText(getActivity());
            field.setSingleLine(true);
            field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            field.setHint("primat_live_…");
            AlertDialog dialog = new AlertDialog.Builder(getActivity())
                .setTitle("Primat – privat API-nyckel")
                .setMessage("Nyckeln krypteras på telefonen. Klistra in din privata nyckel.")
                .setView(field)
                .setNegativeButton("Avbryt", (d,w) -> call.resolve(status()))
                .setPositiveButton("Spara", null)
                .setOnCancelListener(d -> call.resolve(status())).create();
            dialog.show();
            if (dialog.getWindow() != null) dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String value = field.getText().toString().trim();
                if (!value.matches("primat_live_[A-Za-z0-9_-]+")) { field.setError("Ange en privat primat_live_-nyckel"); return; }
                field.setText("");
                dialog.dismiss();
                worker.execute(() -> {
                    try { saveKey(value); call.resolve(status()); }
                    catch (Exception e) { call.reject("Nyckeln kunde inte sparas krypterat."); }
                });
            });
        });
    }
    @PluginMethod public void removeKey(PluginCall call) {
        worker.execute(() -> {
            synchronized (LOCK) {
                if (!prefs().edit().remove("cipher").remove("iv").commit()) { call.reject("Nyckeln kunde inte tas bort."); return; }
            }
            call.resolve(status());
        });
    }
    @PluginMethod public void request(PluginCall call) {
        final String address = call.getString("url", "");
        worker.execute(() -> {
            HttpsURLConnection connection = null;
            try {
                URL url = new URL(address);
                String path = url.getPath();
                if (!"https".equals(url.getProtocol()) || !"primat.nu".equalsIgnoreCase(url.getHost())
                    || (url.getPort() != -1 && url.getPort() != 443) || url.getUserInfo() != null || url.getRef() != null
                    || !("/api/v3/stores".equals(path) || "/api/v3/prices".equals(path) || "/api/v3/products".equals(path))) {
                    call.reject("Ogiltig Primat-adress."); return;
                }
                String secret;
                synchronized (LOCK) {
                    secret = readKey();
                    if (secret.isEmpty()) { call.reject("Privat nyckel saknas."); return; }
                    long now = System.currentTimeMillis(), last = prefs().getLong("lastAttempt", 0L);
                    if (now - last < DAY) { call.reject("Nästa anrop tillgängligt efter 24 timmar."); return; }
                    if (!prefs().edit().putLong("lastAttempt", now).commit()) { call.reject("Anropsgränsen kunde inte sparas."); return; }
                }
                connection = (HttpsURLConnection) url.openConnection();
                connection.setInstanceFollowRedirects(false);
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(25000);
                connection.setReadTimeout(25000);
                connection.setUseCaches(false);
                connection.setRequestProperty("Authorization", "Bearer " + secret);
                connection.setRequestProperty("Accept", "application/json");
                int httpStatus = connection.getResponseCode();
                if (httpStatus >= 300 && httpStatus < 400) { call.reject("Omdirigering från Primat nekades."); return; }
                InputStream stream = httpStatus >= 400 ? connection.getErrorStream() : connection.getInputStream();
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                if (stream != null) {
                    try (InputStream input = stream) {
                        byte[] buffer = new byte[8192]; int n;
                        while ((n = input.read(buffer)) != -1) {
                            if (bytes.size() + n > 8 * 1024 * 1024) throw new IllegalStateException("Response too large");
                            bytes.write(buffer, 0, n);
                        }
                    }
                }
                JSObject result = new JSObject();
                result.put("status", httpStatus);
                result.put("body", new String(bytes.toByteArray(), StandardCharsets.UTF_8));
                call.resolve(result);
            } catch (Exception e) { call.reject("Primat-anropet misslyckades. Kontrollera anslutning och nyckel."); }
            finally { if (connection != null) connection.disconnect(); }
        });
    }
}
