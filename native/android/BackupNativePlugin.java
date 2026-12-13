package se.handla.prototype;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import androidx.activity.result.ActivityResult;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.ActivityCallback;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

@CapacitorPlugin(name = "BackupNative")
public class BackupNativePlugin extends Plugin {
    private static final int LIMIT = 5 * 1024 * 1024;

    @PluginMethod public void saveFile(PluginCall call) {
        String data = call.getString("data", "");
        if (data.isEmpty() || data.getBytes(StandardCharsets.UTF_8).length > LIMIT) {
            call.reject("Ogiltig eller för stor säkerhetskopia."); return;
        }
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_TITLE, "Smahandla-sakerhetskopia.json");
        startActivityForResult(call, intent, "savedFile");
    }

    @ActivityCallback private void savedFile(PluginCall call, ActivityResult result) {
        if (call == null) return;
        JSObject response = new JSObject();
        Uri uri = result.getData() == null ? null : result.getData().getData();
        if (result.getResultCode() != Activity.RESULT_OK || uri == null) {
            response.put("saved", false); call.resolve(response); return;
        }
        try (OutputStream out = getContext().getContentResolver().openOutputStream(uri, "wt")) {
            if (out == null) throw new IllegalStateException();
            out.write(call.getString("data", "").getBytes(StandardCharsets.UTF_8));
            out.flush();
            response.put("saved", true);
            call.resolve(response);
        } catch (Exception e) { call.reject("Säkerhetskopian kunde inte sparas."); }
    }

    @PluginMethod public void openFile(PluginCall call) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        startActivityForResult(call, intent, "openedFile");
    }

    @ActivityCallback private void openedFile(PluginCall call, ActivityResult result) {
        if (call == null) return;
        JSObject response = new JSObject();
        Uri uri = result.getData() == null ? null : result.getData().getData();
        if (result.getResultCode() != Activity.RESULT_OK || uri == null) {
            call.resolve(response); return;
        }
        try (InputStream in = getContext().getContentResolver().openInputStream(uri);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            if (in == null) throw new IllegalStateException();
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) != -1) {
                if (out.size() + n > LIMIT) throw new IllegalStateException();
                out.write(buffer, 0, n);
            }
            response.put("data", new String(out.toByteArray(), StandardCharsets.UTF_8));
            call.resolve(response);
        } catch (Exception e) { call.reject("Säkerhetskopian kunde inte läsas."); }
    }
}
