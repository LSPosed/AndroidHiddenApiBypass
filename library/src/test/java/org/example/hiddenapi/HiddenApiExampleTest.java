package org.example.hiddenapi;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ApplicationInfo;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.lsposed.hiddenapibypass.HiddenApiBypass;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE,
        shadows = HiddenApiExampleTest.ShadowHiddenApiBypass.class)
public class HiddenApiExampleTest {
    private ApplicationInfo applicationInfo;
    private Context context;

    @Before
    public void setUp() {
        ShadowHiddenApiBypass.reset();
        applicationInfo = new ApplicationInfo();
        context = new ContextWrapper(null) {
            @Override
            public ApplicationInfo getApplicationInfo() {
                return applicationInfo;
            }
        };
    }

    @Test
    public void invokesHiddenMethodOnApplicationInfoAndReturnsPolicy() throws Exception {
        ShadowHiddenApiBypass.result = 2;

        int policy = HiddenApiExample.getHiddenApiEnforcementPolicy(context);

        assertEquals(2, policy);
        assertEquals(1, ShadowHiddenApiBypass.calls);
        assertSame(ApplicationInfo.class, ShadowHiddenApiBypass.declaringClass);
        assertSame(applicationInfo, ShadowHiddenApiBypass.receiver);
        assertEquals("getHiddenApiEnforcementPolicy", ShadowHiddenApiBypass.methodName);
        assertEquals(0, ShadowHiddenApiBypass.arguments.length);
    }

    @Test
    public void propagatesInvocationFailure() {
        ReflectiveOperationException failure = new NoSuchMethodException("Hidden method unavailable");
        ShadowHiddenApiBypass.failure = failure;

        ReflectiveOperationException thrown = assertThrows(
                ReflectiveOperationException.class,
                () -> HiddenApiExample.getHiddenApiEnforcementPolicy(context)
        );

        assertSame(failure, thrown);
        assertEquals(1, ShadowHiddenApiBypass.calls);
    }

    @Test
    @Config(sdk = 27)
    public void rejectsOlderAndroidWithoutInvokingLibrary() {
        assertThrows(
                UnsupportedOperationException.class,
                () -> HiddenApiExample.getHiddenApiEnforcementPolicy(context)
        );

        assertEquals(0, ShadowHiddenApiBypass.calls);
    }

    @Implements(value = HiddenApiBypass.class, isInAndroidSdk = false)
    public static class ShadowHiddenApiBypass {
        static int calls;
        static Class<?> declaringClass;
        static Object receiver;
        static String methodName;
        static Object[] arguments;
        static Object result;
        static ReflectiveOperationException failure;

        static void reset() {
            calls = 0;
            declaringClass = null;
            receiver = null;
            methodName = null;
            arguments = null;
            result = null;
            failure = null;
        }

        @Implementation
        protected static void __staticInitializer__() {
            // ART and Unsafe initialization must not run on the desktop JVM.
        }

        @Implementation
        protected static Object invoke(Class<?> clazz, Object thiz, String name, Object... args)
                throws ReflectiveOperationException {
            calls++;
            declaringClass = clazz;
            receiver = thiz;
            methodName = name;
            arguments = args;
            if (failure != null) {
                throw failure;
            }
            return result;
        }
    }
}
