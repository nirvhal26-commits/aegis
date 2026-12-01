package com.shiryx.aegis;

import android.Manifest;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.telephony.SmsManager;
import com.getcapacitor.JSArray;
import com.getcapacitor.PermissionState;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import java.util.ArrayList;

@CapacitorPlugin(name = "AegisNative", permissions = {
    @Permission(alias = "call", strings = {Manifest.permission.CALL_PHONE}),
    @Permission(alias = "sms", strings = {Manifest.permission.SEND_SMS})
})
public class AegisNativePlugin extends Plugin {
    @PluginMethod
    public void call(PluginCall c) {
        String n = c.getString("number");
        if (n == null || getPermissionState("call") != PermissionState.GRANTED) { c.reject("no number/permission"); return; }
        try {
            Intent i = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + n));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            getContext().startActivity(i);
            c.resolve();
        } catch (Exception e) { c.reject(e.getMessage()); }
    }

    @PluginMethod
    public void sms(PluginCall c) {
        if (getPermissionState("sms") != PermissionState.GRANTED) { c.reject("no permission"); return; }
        try {
            JSArray a = c.getArray("numbers");
            String body = c.getString("body", "");
            SmsManager m = Build.VERSION.SDK_INT >= 31 ? getContext().getSystemService(SmsManager.class) : SmsManager.getDefault();
            ArrayList<String> parts = m.divideMessage(body);
            for (int k = 0; k < a.length(); k++) m.sendMultipartTextMessage(a.getString(k), null, parts, null, null);
            c.resolve();
        } catch (Exception e) { c.reject(e.getMessage()); }
    }
}
