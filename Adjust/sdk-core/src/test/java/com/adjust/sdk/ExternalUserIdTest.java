package com.adjust.sdk;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static java.util.Arrays.asList;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * The order in which external user ID changes are stored and passed to the activity handler,
 * input checks, and the warning when removing an external user ID that was never set.
 */
public class ExternalUserIdTest {
    private static final String PREFS_KEY_EXTERNAL_USER_ID = "external_user_id";

    @Before
    public void setUp() throws Exception {
        resetSharedPreferencesManager();
        AdjustFactory.setLogger((ILogger) Proxy.newProxyInstance(
                ILogger.class.getClassLoader(),
                new Class<?>[]{ILogger.class},
                (proxy, method, args) -> null));
    }

    @After
    public void tearDown() throws Exception {
        resetSharedPreferencesManager();
        AdjustFactory.setLogger(null);
        AdjustFactory.setActivityHandler(null);
    }

    @Test
    public void overlappingSetters_reachActivityHandlerInStoredOrder() throws Exception {
        Map<String, Object> stored = new HashMap<>();
        Context context = context(stored);
        AdjustInstance adjustInstance = new AdjustInstance();
        AtomicReference<Thread.State> concurrentState = new AtomicReference<>();
        Thread[] concurrentSetter = new Thread[1];

        // the first setter has stored user_1 and is passing it to the activity handler when
        // a second setter on another thread stores user_2. The second setter must wait, so
        // that the activity handler applies the changes in the order they were stored.
        List<String> calls = recordingActivityHandlerCalls(adjustInstance, (call) -> {
            if (call.equals("set user_1")) {
                concurrentSetter[0] = new Thread(() ->
                        adjustInstance.setExternalUserId("user_2", context));
                concurrentSetter[0].start();
                concurrentState.set(awaitBlockedOrTerminated(concurrentSetter[0]));
            }
        });

        adjustInstance.setExternalUserId("user_1", context);
        concurrentSetter[0].join(5000);

        assertEquals(Thread.State.BLOCKED, concurrentState.get());
        assertEquals("user_2", stored.get(PREFS_KEY_EXTERNAL_USER_ID));
        assertEquals(asList("set user_1", "set user_2"), calls);
    }

    @Test
    public void overlappingSetterAndRemover_reachActivityHandlerInStoredOrder() throws Exception {
        Map<String, Object> stored = new HashMap<>();
        stored.put(PREFS_KEY_EXTERNAL_USER_ID, "user_0");
        Context context = context(stored);
        AdjustInstance adjustInstance = new AdjustInstance();
        AtomicReference<Thread.State> concurrentState = new AtomicReference<>();
        Thread[] concurrentSetter = new Thread[1];

        List<String> calls = recordingActivityHandlerCalls(adjustInstance, (call) -> {
            if (call.equals("remove")) {
                concurrentSetter[0] = new Thread(() ->
                        adjustInstance.setExternalUserId("user_1", context));
                concurrentSetter[0].start();
                concurrentState.set(awaitBlockedOrTerminated(concurrentSetter[0]));
            }
        });

        adjustInstance.removeExternalUserId(context);
        concurrentSetter[0].join(5000);

        assertEquals(Thread.State.BLOCKED, concurrentState.get());
        assertEquals("user_1", stored.get(PREFS_KEY_EXTERNAL_USER_ID));
        assertEquals(asList("remove", "set user_1"), calls);
    }

    @Test
    public void setterDuringSdkStart_reachesCreatedActivityHandler() throws Exception {
        Map<String, Object> stored = new HashMap<>();
        Context context = context(stored);
        AdjustInstance adjustInstance = new AdjustInstance();
        AtomicReference<Thread.State> concurrentState = new AtomicReference<>();
        Thread[] concurrentSetter = new Thread[1];

        // a setter on another thread stores user_1 while initSdk creates the activity handler,
        // which reads the stored ID when it is created. The setter must wait until the handler
        // is published, and then pass user_1 to it.
        List<String> calls = Collections.synchronizedList(new ArrayList<>());
        AdjustFactory.setActivityHandler(recordingActivityHandler(calls, (call) -> {
            if (call.equals("init")) {
                concurrentSetter[0] = new Thread(() ->
                        adjustInstance.setExternalUserId("user_1", context));
                concurrentSetter[0].start();
                concurrentState.set(awaitBlockedOrTerminated(concurrentSetter[0]));
            }
        }));

        adjustInstance.initSdk(new AdjustConfig(context, "123456789012", AdjustConfig.ENVIRONMENT_SANDBOX));
        concurrentSetter[0].join(5000);

        assertEquals(Thread.State.BLOCKED, concurrentState.get());
        assertEquals("user_1", stored.get(PREFS_KEY_EXTERNAL_USER_ID));
        assertEquals(asList("init", "set user_1"), calls);
    }

    @Test
    public void invalidIdOnInstance_changesNothing() throws Exception {
        Map<String, Object> stored = new HashMap<>();
        stored.put(PREFS_KEY_EXTERNAL_USER_ID, "user_1");
        Context context = context(stored);
        AdjustInstance adjustInstance = new AdjustInstance();
        List<String> calls = recordingActivityHandlerCalls(adjustInstance, (call) -> {});
        List<String> errors = recordLogs("error");

        adjustInstance.setExternalUserId("", context);
        adjustInstance.setExternalUserId(null, context);

        assertEquals("user_1", stored.get(PREFS_KEY_EXTERNAL_USER_ID));
        assertTrue(calls.isEmpty());
        assertEquals(asList("External user ID can't be null or empty",
                "External user ID can't be null or empty"), errors);
    }

    @Test
    public void removeNeverSet_warnsOnce() throws Exception {
        Context context = context(new HashMap<>());
        AdjustInstance adjustInstance = new AdjustInstance();
        List<String> calls = recordingActivityHandlerCalls(adjustInstance, (call) -> {});
        List<String> warnings = recordLogs("warn");

        adjustInstance.removeExternalUserId(context);

        assertTrue(calls.isEmpty());
        assertEquals(asList("External user ID was never set"), warnings);
    }

    @Test
    public void removeSetOrRemoved_doesNotWarn() throws Exception {
        Map<String, Object> stored = new HashMap<>();
        stored.put(PREFS_KEY_EXTERNAL_USER_ID, "user_1");
        Context context = context(stored);
        AdjustInstance adjustInstance = new AdjustInstance();
        List<String> calls = recordingActivityHandlerCalls(adjustInstance, (call) -> {});
        List<String> warnings = recordLogs("warn");

        adjustInstance.removeExternalUserId(context);
        adjustInstance.removeExternalUserId(context);

        assertEquals(asList("remove", "remove"), calls);
        assertTrue(warnings.isEmpty());
    }

    @Test
    public void removeWithUnavailablePreferences_doesNotWarn() {
        Context context = new ContextWrapper(null) {
            @Override
            public SharedPreferences getSharedPreferences(String name, int mode) {
                throw new IllegalStateException("preferences unavailable");
            }
        };
        List<String> warnings = recordLogs("warn");

        new AdjustInstance().removeExternalUserId(context);

        assertTrue(warnings.isEmpty());
    }

    /** Replaces the logger with one that records messages of the given level. */
    private static List<String> recordLogs(final String level) {
        List<String> messages = Collections.synchronizedList(new ArrayList<>());
        AdjustFactory.setLogger((ILogger) Proxy.newProxyInstance(
                ILogger.class.getClassLoader(),
                new Class<?>[]{ILogger.class},
                (proxy, method, args) -> {
                    if (method.getName().equals(level)) {
                        messages.add((String) args[0]);
                    }
                    return defaultValue(method.getReturnType());
                }));
        return messages;
    }

    private interface CallHook {
        void onCall(String call) throws Exception;
    }

    /** Sets a recording activity handler on the instance, as if the SDK had started. */
    private static List<String> recordingActivityHandlerCalls(final AdjustInstance adjustInstance,
                                                              final CallHook hook) throws Exception {
        List<String> calls = Collections.synchronizedList(new ArrayList<>());
        Field activityHandler = AdjustInstance.class.getDeclaredField("activityHandler");
        activityHandler.setAccessible(true);
        activityHandler.set(adjustInstance, recordingActivityHandler(calls, hook));
        return calls;
    }

    private static IActivityHandler recordingActivityHandler(final List<String> calls,
                                                             final CallHook hook) {
        return (IActivityHandler) Proxy.newProxyInstance(
                IActivityHandler.class.getClassLoader(),
                new Class<?>[]{IActivityHandler.class},
                (proxy, method, args) -> {
                    String call;
                    switch (method.getName()) {
                        case "init":
                            call = "init";
                            break;
                        case "setExternalUserId":
                            call = "set " + args[0];
                            break;
                        case "removeExternalUserId":
                            call = "remove";
                            break;
                        default:
                            return defaultValue(method.getReturnType());
                    }
                    calls.add(call);
                    hook.onCall(call);
                    return null;
                });
    }

    private static Object defaultValue(final Class<?> type) {
        if (type == boolean.class) {
            return false;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == double.class) {
            return 0.0;
        }
        return null;
    }

    private static Thread.State awaitBlockedOrTerminated(Thread thread) {
        long deadline = System.currentTimeMillis() + 5000;
        while (System.currentTimeMillis() < deadline) {
            Thread.State state = thread.getState();
            if (state == Thread.State.BLOCKED || state == Thread.State.TERMINATED) {
                return state;
            }
            Thread.yield();
        }
        return thread.getState();
    }

    private static Context context(Map<String, Object> stored) {
        return new ContextWrapper(null) {
            @Override
            public SharedPreferences getSharedPreferences(String name, int mode) {
                return preferences(stored);
            }

            @Override
            public Context getApplicationContext() {
                return this;
            }

            @Override
            public int checkCallingOrSelfPermission(String permission) {
                return android.content.pm.PackageManager.PERMISSION_GRANTED;
            }
        };
    }

    /** In-memory preferences; getString throws ClassCastException for non-string values. */
    private static SharedPreferences preferences(Map<String, Object> stored) {
        SharedPreferences.Editor editor = (SharedPreferences.Editor) Proxy.newProxyInstance(
                SharedPreferences.Editor.class.getClassLoader(),
                new Class<?>[]{SharedPreferences.Editor.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "putString":
                            synchronized (stored) {
                                stored.put((String) args[0], args[1]);
                            }
                            return proxy;
                        case "apply":
                            return null;
                        case "commit":
                            return true;
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
        return (SharedPreferences) Proxy.newProxyInstance(
                SharedPreferences.class.getClassLoader(),
                new Class<?>[]{SharedPreferences.class},
                (proxy, method, args) -> {
                    synchronized (stored) {
                        switch (method.getName()) {
                            case "edit":
                                return editor;
                            case "contains":
                                return stored.containsKey(args[0]);
                            case "getString":
                                Object value = stored.containsKey(args[0])
                                        ? stored.get(args[0]) : args[1];
                                return (String) value;
                            default:
                                throw new UnsupportedOperationException(method.getName());
                        }
                    }
                });
    }

    private static void resetSharedPreferencesManager() throws Exception {
        Field defaultInstance = SharedPreferencesManager.class.getDeclaredField("defaultInstance");
        defaultInstance.setAccessible(true);
        defaultInstance.set(null, null);
    }
}
