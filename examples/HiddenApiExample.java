package org.example.hiddenapi;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.os.Build;

import org.lsposed.hiddenapibypass.HiddenApiBypass;

/**
 * Copy into an Android app that depends on
 * org.lsposed.hiddenapibypass:hiddenapibypass.
 */
public final class HiddenApiExample {
    private HiddenApiExample() {
    }

    /**
     * Calls a hidden instance method without changing runtime exemptions.
     *
     * @return the runtime's hidden-API enforcement policy for this application
     * @throws UnsupportedOperationException on Android versions below API 28
     * @throws ReflectiveOperationException if the method is unavailable or its
     *                                      invocation fails
     */
    public static int getHiddenApiEnforcementPolicy(Context context)
            throws ReflectiveOperationException {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            throw new UnsupportedOperationException("This example requires Android 9 or newer");
        }

        ApplicationInfo applicationInfo = context.getApplicationInfo();
        Object result = HiddenApiBypass.invoke(
                ApplicationInfo.class,
                applicationInfo,
                "getHiddenApiEnforcementPolicy"
        );
        return (Integer) result;
    }
}
