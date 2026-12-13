package se.handla.prototype;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override public void onCreate(Bundle savedInstanceState) {
        registerPlugin(PrimatNativePlugin.class);
        registerPlugin(BackupNativePlugin.class);
        super.onCreate(savedInstanceState);
    }
}
