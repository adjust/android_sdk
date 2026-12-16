package com.adjust.testapp;

import static com.adjust.testapp.MainActivity.baseUrl;
import static com.adjust.testapp.MainActivity.gdprUrl;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.SparseArray;

import com.adjust.sdk.Adjust;
import com.adjust.sdk.AdjustAdRevenue;
import com.adjust.sdk.AdjustAttribution;
import com.adjust.sdk.AdjustConfig;
import com.adjust.sdk.AdjustDeeplink;
import com.adjust.sdk.AdjustEvent;
import com.adjust.sdk.AdjustEventFailure;
import com.adjust.sdk.AdjustEventSuccess;
import com.adjust.sdk.AdjustPlayStoreSubscription;
import com.adjust.sdk.AdjustPlayStorePurchase;
import com.adjust.sdk.AdjustPurchaseVerificationResult;
import com.adjust.sdk.AdjustRemoteTrigger;
import com.adjust.sdk.AdjustSessionFailure;
import com.adjust.sdk.AdjustSessionSuccess;
import com.adjust.sdk.AdjustStoreInfo;
import com.adjust.sdk.AdjustTestOptions;
import com.adjust.sdk.AdjustThirdPartySharing;
import com.adjust.sdk.AdjustThirdPartySharingResult;
import com.adjust.sdk.LogLevel;
import com.adjust.sdk.OnAttributionChangedListener;
import com.adjust.sdk.OnDeeplinkResolvedListener;
import com.adjust.sdk.OnDeferredDeeplinkResponseListener;
import com.adjust.sdk.OnEventTrackingFailedListener;
import com.adjust.sdk.OnEventTrackingSucceededListener;
import com.adjust.sdk.OnLastDeeplinkReadListener;
import com.adjust.sdk.OnPurchaseVerificationFinishedListener;
import com.adjust.sdk.OnRemoteTriggerListener;
import com.adjust.sdk.OnSessionTrackingFailedListener;
import com.adjust.sdk.OnSessionTrackingSucceededListener;
import com.adjust.sdk.OnThirdPartySharingSettingsChangedListener;
import com.adjust.test_options.TestConnectionOptions;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by nonelse on 10.03.17.
 */

public class AdjustCommandExecutor {
    private static final String TAG = "AdjustCommandExecutor";
    private Context context;
    private String basePath;
    private String gdprPath;
    private String subscriptionPath;
    private String purchaseVerificationPath;
    private SparseArray<AdjustEvent> savedEvents = new SparseArray<>();
    private SparseArray<AdjustConfig> savedConfigs = new SparseArray<>();
    private Command command;

    public AdjustCommandExecutor(Context context) {
        this.context = context;
    }

    public void executeCommand(final Command sentCommand) {
        new Handler(Looper.getMainLooper()).post(() -> {
            command = sentCommand;
            switch (sentCommand.methodName) {
                // case "factory": factory(); break;
                case "testOptions": testOptions(); break;
                case "config": config(); break;
                case "start": start(); break;
                case "event": event(); break;
                case "trackEvent": trackEvent(); break;
                case "resume": resume(); break;
                case "pause": pause(); break;
                case "setEnabled": setEnabled(); break;
                case "setReferrer": setReferrer(); break;
                case "setOfflineMode": setOfflineMode(); break;
                case "addGlobalCallbackParameter": addGlobalCallbackParameter(); break;
                case "addGlobalPartnerParameter": addGlobalPartnerParameter(); break;
                case "removeGlobalCallbackParameter": removeGlobalCallbackParameter(); break;
                case "removeGlobalPartnerParameter": removeGlobalPartnerParameter(); break;
                case "removeGlobalCallbackParameters": removeGlobalCallbackParameters(); break;
                case "removeGlobalPartnerParameters": removeGlobalPartnerParameters(); break;
                case "setPushToken": setPushToken(); break;
                case "setExternalUserId": setExternalUserId(); break;
                case "removeExternalUserId": removeExternalUserId(); break;
                // case "teardown": teardown(); break;
                case "openDeeplink": openDeeplink(); break;
                case "sendReferrer": sendReferrer(); break;
                case "gdprForgetMe": gdprForgetMe(); break;
                case "thirdPartySharing" : thirdPartySharing(); break;
                case "measurementConsent" : measurementConsent(); break;
                case "trackAdRevenue" : trackAdRevenue(); break;
                case "trackSubscription": trackPlayStoreSubscription(); break;
                case "verifyPurchase": verifyPurchase(); break;
                case "verifyTrack": verifyTrack(); break;
                case "processDeeplink" : processDeeplink(); break;
                case "attributionGetter" : attributionGetter(); break;
                case "attributionGetterWithTimeout" : attributionGetterWithTimeout(); break;
                case "adidGetter" : adidGetter(); break;
                case "adidGetterWithTimeout" : adidGetterWithTimeout(); break;
                case "getLastDeeplink" : getLastDeeplink(); break;
                case "endFirstSessionDelay" : endFirstSessionDelay(); break;
                case "coppaComplianceInDelay" : coppaComplianceInDelay(); break;
                case "playStoreKidsComplianceInDelay" : playStoreKidsComplianceInDelay(); break;
                case "externalDeviceIdInDelay" : externalDeviceIdInDelay(); break;
                case "sdkVersionGetter" : sdkVersionGetter(); break;
                case "externalUserIdGetter" : externalUserIdGetter(); break;
                case "googleAdIdGetter" : googleAdIdGetter(); break;
                case "amazonAdIdGetter" : amazonAdIdGetter(); break;
                case "tpsSettingsGetter" : tpsSettingsGetter(); break;
                //case "testBegin": testBegin(); break;
                // case "testEnd": testEnd(); break;
            }
        });
    }
/*
    private void factory() {
        if (command.containsParameter("basePath")) {
            this.basePath = command.getFirstParameterValue("basePath");
        }
        if (command.containsParameter("timerInterval")) {
            long timerInterval = Long.parseLong(command.getFirstParameterValue("timerInterval"));
            AdjustFactory.setTimerInterval(timerInterval);
        }
        if (command.containsParameter("timerStart")) {
            long timerStart = Long.parseLong(command.getFirstParameterValue("timerStart"));
            AdjustFactory.setTimerStart(timerStart);
        }
        if (command.containsParameter("sessionInterval")) {
            long sessionInterval = Long.parseLong(command.getFirstParameterValue("sessionInterval"));
            AdjustFactory.setSessionInterval(sessionInterval);
        }
        if (command.containsParameter("subsessionInterval")) {
            long subsessionInterval = Long.parseLong(command.getFirstParameterValue("subsessionInterval"));
            AdjustFactory.setSubsessionInterval(subsessionInterval);
        }
    }
*/

    private void testOptions() {
        AdjustTestOptions testOptions = new AdjustTestOptions();
        testOptions.baseUrl = baseUrl;
        testOptions.gdprUrl = gdprUrl;
        testOptions.subscriptionUrl = baseUrl; // TODO: for now, consider making it separate
        testOptions.purchaseVerificationUrl = baseUrl; // TODO: for now, consider making it separate
        if (command.containsParameter("basePath")) {
            basePath = command.getFirstParameterValue("basePath");
            gdprPath = command.getFirstParameterValue("basePath");
            subscriptionPath = command.getFirstParameterValue("basePath");
            purchaseVerificationPath = command.getFirstParameterValue("basePath");
        }
        if (command.containsParameter("timerInterval")) {
            long timerInterval = Long.parseLong(command.getFirstParameterValue("timerInterval"));
            testOptions.timerIntervalInMilliseconds = timerInterval;
        }
        if (command.containsParameter("timerStart")) {
            long timerStart = Long.parseLong(command.getFirstParameterValue("timerStart"));
            testOptions.timerStartInMilliseconds = timerStart;
        }
        if (command.containsParameter("sessionInterval")) {
            long sessionInterval = Long.parseLong(command.getFirstParameterValue("sessionInterval"));
            testOptions.sessionIntervalInMilliseconds = sessionInterval;
        }
        if (command.containsParameter("subsessionInterval")) {
            long subsessionInterval = Long.parseLong(command.getFirstParameterValue("subsessionInterval"));
            testOptions.subsessionIntervalInMilliseconds = subsessionInterval;
        }
        if (command.containsParameter("tryInstallReferrer")) {
            String tryInstallReferrerString = command.getFirstParameterValue("tryInstallReferrer");
            Boolean tryInstallReferrerBoolean = Util.strictParseStringToBoolean(tryInstallReferrerString);
            if (tryInstallReferrerBoolean != null) {
                testOptions.tryInstallReferrer = tryInstallReferrerBoolean;
            }
        }
        if (command.containsParameter("noBackoffWait")) {
            String noBackoffWaitString = command.getFirstParameterValue("noBackoffWait");
            Boolean noBackoffWaitBoolean = Util.strictParseStringToBoolean(noBackoffWaitString);
            if (noBackoffWaitBoolean != null) {
                testOptions.noBackoffWait = noBackoffWaitBoolean;
            }
        }
        if (command.containsParameter("doNotIgnoreSystemLifecycleBootstrap")) {
            String doNotIgnoreSystemLifecycleBootstrapString =
              command.getFirstParameterValue("doNotIgnoreSystemLifecycleBootstrap");
            Boolean doNotIgnoreSystemLifecycleBootstrap =
              Util.strictParseStringToBoolean(doNotIgnoreSystemLifecycleBootstrapString);
            if (doNotIgnoreSystemLifecycleBootstrap != null
              && doNotIgnoreSystemLifecycleBootstrap.booleanValue())
            {
                testOptions.ignoreSystemLifecycleBootstrap = false;
            }
        }

        boolean useTestConnectionOptions = false;
        if (command.containsParameter("teardown")) {
            List<String> teardownOptions = command.parameters.get("teardown");
            for (String teardownOption : teardownOptions) {
                if (teardownOption.equals("resetSdk")) {
                    testOptions.teardown = true;
                    testOptions.basePath = basePath;
                    testOptions.gdprPath = gdprPath;
                    testOptions.subscriptionPath = subscriptionPath;
                    testOptions.purchaseVerificationPath = purchaseVerificationPath;
                    useTestConnectionOptions = true;
                    testOptions.tryInstallReferrer = false;
                }
                if (teardownOption.equals("deleteState")) {
                    testOptions.context = this.context;
                }
                if (teardownOption.equals("resetTest")) {
                    savedEvents.clear();
                    savedConfigs.clear();
                    testOptions.timerIntervalInMilliseconds = (long) -1;
                    testOptions.timerStartInMilliseconds = (long) -1;
                    testOptions.sessionIntervalInMilliseconds = (long) -1;
                    testOptions.subsessionIntervalInMilliseconds = (long) -1;
                }
                if (teardownOption.equals("sdk")) {
                    testOptions.teardown = true;
                    testOptions.basePath = null;
                    testOptions.gdprPath = null;
                    testOptions.subscriptionPath = null;
                    testOptions.purchaseVerificationPath = null;
                }
                if (teardownOption.equals("test")) {
                    savedEvents = null;
                    savedConfigs = null;
                    testOptions.timerIntervalInMilliseconds = (long) -1;
                    testOptions.timerStartInMilliseconds = (long) -1;
                    testOptions.sessionIntervalInMilliseconds = (long) -1;
                    testOptions.subsessionIntervalInMilliseconds = (long) -1;
                }
            }
        }
        Adjust.setTestOptions(testOptions);
        if (useTestConnectionOptions) {
            TestConnectionOptions.setTestConnectionOptions();
        }
    }

    private void config() {
        int configNumber = 0;
        if (command.parameters.containsKey("configName")) {
            String configName = command.getFirstParameterValue("configName");
            configNumber = Integer.parseInt(configName.substring(configName.length() - 1));
        }

        AdjustConfig adjustConfig;

        if (savedConfigs.indexOfKey(configNumber) >= 0) {
            adjustConfig = savedConfigs.get(configNumber);
        } else {
            String environment = command.getFirstParameterValue("environment");
            String appToken = command.getFirstParameterValue("appToken");
            Context context = this.context;
            if ("null".equalsIgnoreCase(command.getFirstParameterValue("context"))) {
                context = null;
            }
            adjustConfig = new AdjustConfig(context, appToken, environment);
//            String logLevel = command.getFirstParameterValue("logLevel");
//            adjustConfig.setLogLevel(LogLevel.valueOf(logLevel));
            adjustConfig.setLogLevel(LogLevel.VERBOSE);

            savedConfigs.put(configNumber, adjustConfig);
        }

        if (command.containsParameter("logLevel")) {
            String logLevelS = command.getFirstParameterValue("logLevel");
            LogLevel logLevel = null;
            switch (logLevelS) {
                case "verbose": logLevel = LogLevel.VERBOSE;
                    break;
                case "debug": logLevel = LogLevel.DEBUG;
                    break;
                case "info": logLevel = LogLevel.INFO;
                    break;
                case "warn": logLevel = LogLevel.WARN;
                    break;
                case "error": logLevel = LogLevel.ERROR;
                    break;
                case "assert": logLevel = LogLevel.ASSERT;
                    break;
                case "suppress": logLevel = LogLevel.SUPPRESS;
                    break;
            }
            Log.d("TestApp", logLevel.toString());
            adjustConfig.setLogLevel(logLevel);
        }

        if (command.containsParameter("sdkPrefix")) {
            String sdkPrefix = command.getFirstParameterValue("sdkPrefix");
            adjustConfig.setSdkPrefix(sdkPrefix);
        }

        if (command.containsParameter("defaultTracker")) {
            String defaultTracker = command.getFirstParameterValue("defaultTracker");
            adjustConfig.setDefaultTracker(defaultTracker);
        }

        if (command.containsParameter("needsCost")) {
            String isCostDataInAttributionEnabledS = command.getFirstParameterValue("needsCost");
            boolean isCostDataInAttributionEnabled = "true".equals(isCostDataInAttributionEnabledS);
            if (isCostDataInAttributionEnabled) {
                adjustConfig.enableCostDataInAttribution();
            }
        }

        if (command.containsParameter("sendInBackground")) {
            String isSendingInBackgroundEnabledS = command.getFirstParameterValue("sendInBackground");
            boolean isSendingInBackgroundEnabled = "true".equals(isSendingInBackgroundEnabledS);
            if (isSendingInBackgroundEnabled) {
                adjustConfig.enableSendingInBackground();
            }
        }

        if (command.containsParameter("eventDeduplicationIdsMaxSize")) {
            String eventDeduplicationIdsMaxSizeS = command.getFirstParameterValue("eventDeduplicationIdsMaxSize");
            int eventDeduplicationIdsMaxSize = Integer.parseInt(eventDeduplicationIdsMaxSizeS);
            adjustConfig.setEventDeduplicationIdsMaxSize(eventDeduplicationIdsMaxSize);
        }

        if (command.containsParameter("externalDeviceId")) {
            String externalDeviceId = command.getFirstParameterValue("externalDeviceId");
            adjustConfig.setExternalDeviceId(externalDeviceId);
        }

        if (command.containsParameter("coppaCompliant")) {
            String coppaCompliantS = command.getFirstParameterValue("coppaCompliant");
            boolean coppaCompliant = "true".equals(coppaCompliantS);
            if (coppaCompliant) {
                adjustConfig.enableCoppaCompliance();
            }
        }

        if (command.containsParameter("playStoreKids")) {
            String playStoreKidsS = command.getFirstParameterValue("playStoreKids");
            boolean playStoreKids = "true".equals(playStoreKidsS);
            if (playStoreKids) {
                adjustConfig.enablePlayStoreKidsCompliance();
            }
        }

        if (command.containsParameter("storeName")) {
            AdjustStoreInfo storeInfo;
            String storeName = command.getFirstParameterValue("storeName");
            storeInfo = new AdjustStoreInfo(storeName);

            if (command.containsParameter("storeAppId")) {
                String storeAppId = command.getFirstParameterValue("storeAppId");
                storeInfo.setStoreAppId(storeAppId);
            }
            adjustConfig.setStoreInfo(storeInfo);
        }

        if(command.containsParameter("deferredDeeplinkCallback")) {
            adjustConfig.setOnDeferredDeeplinkResponseListener(new OnDeferredDeeplinkResponseListener() {
                @Override
                public boolean launchReceivedDeeplink(Uri deeplink) {
                    if (deeplink == null) {
                        Log.d("TestApp", "Deeplink Response, uri = null");
                        return false;
                    }

                    Log.d("TestApp", "Deeplink Response, uri = " + deeplink.toString());

                    return deeplink.toString().startsWith("adjusttest");
                }
            });
        }

        if (command.containsParameter("attributionCallbackSendAll")) {
            final String localBasePath = basePath;
            adjustConfig.setOnAttributionChangedListener(new OnAttributionChangedListener() {
                @Override
                public void onAttributionChanged(AdjustAttribution attribution) {
                    Log.d("TestApp", "attribution = " + attribution.toString());

                    // TODO: do we wanna map actual backend param names into the toMap() method?
                    // MainActivity.testLibrary.setInfoToSend(attribution.toMap());
                    Map<String, String> fields = new HashMap<>();
                    if (attribution.trackerToken != null) fields.put("tracker_token", attribution.trackerToken);
                    if (attribution.trackerName != null) fields.put("tracker_name", attribution.trackerName);
                    if (attribution.network != null) fields.put("network", attribution.network);
                    if (attribution.campaign != null) fields.put("campaign", attribution.campaign);
                    if (attribution.adgroup != null) fields.put("adgroup", attribution.adgroup);
                    if (attribution.creative != null) fields.put("creative", attribution.creative);
                    if (attribution.clickLabel != null) fields.put("click_label", attribution.clickLabel);
                    if (attribution.costType != null) fields.put("cost_type", attribution.costType);
                    if (attribution.costAmount != null) fields.put("cost_amount", attribution.costAmount.toString());
                    if (attribution.costCurrency != null) fields.put("cost_currency", attribution.costCurrency);
                    if (attribution.fbInstallReferrer != null) fields.put("fb_install_referrer", attribution.fbInstallReferrer);
                    if (attribution.jsonResponse != null) fields.put("json_response", attribution.jsonResponse);
                    MainActivity.testLibrary.setInfoToSend(fields);
                    MainActivity.testLibrary.sendInfoToServer(localBasePath);
                }
            });
        }

        if (command.containsParameter("thirdPartySharingSettingsChangedCallbackSendAll")) {
            final String localBasePath = basePath;
            adjustConfig.setOnThirdPartySharingSettingsChangedListener(new OnThirdPartySharingSettingsChangedListener() {
                @Override
                public void onThirdPartySharingSettingsChanged(AdjustThirdPartySharingResult result) {
                    Map<String, String> fields = new HashMap<>();
                    if (result != null && result.getThirdPartySharingSettingsJson() != null) {
                        fields.put("third_party_sharing_settings", result.getThirdPartySharingSettingsJson());
                    }
                    MainActivity.testLibrary.setInfoToSend(fields);
                    MainActivity.testLibrary.sendInfoToServer(localBasePath);
                }
            });
        }

        if (command.containsParameter("sessionCallbackSendSuccess")) {
            final String localBasePath = basePath;
            adjustConfig.setOnSessionTrackingSucceededListener(new OnSessionTrackingSucceededListener() {
                @Override
                public void onSessionTrackingSucceeded(AdjustSessionSuccess sessionSuccessResponseData) {
                    Log.d("TestApp", "session_success = " + sessionSuccessResponseData.toString());

                    MainActivity.testLibrary.addInfoToSend("message", sessionSuccessResponseData.message);
                    MainActivity.testLibrary.addInfoToSend("timestamp", sessionSuccessResponseData.timestamp);
                    MainActivity.testLibrary.addInfoToSend("adid", sessionSuccessResponseData.adid);
                    if (sessionSuccessResponseData.jsonResponse != null) {
                        MainActivity.testLibrary.addInfoToSend("jsonResponse", sessionSuccessResponseData.jsonResponse.toString());
                    }
                    MainActivity.testLibrary.sendInfoToServer(localBasePath);
                }
            });
        }

        if (command.containsParameter("sessionCallbackSendFailure")) {
            final String localBasePath = basePath;
            adjustConfig.setOnSessionTrackingFailedListener(new OnSessionTrackingFailedListener() {
                @Override
                public void onSessionTrackingFailed(AdjustSessionFailure sessionFailureResponseData) {
                    Log.d("TestApp", "session_fail = " + sessionFailureResponseData.toString());

                    MainActivity.testLibrary.addInfoToSend("message", sessionFailureResponseData.message);
                    MainActivity.testLibrary.addInfoToSend("timestamp", sessionFailureResponseData.timestamp);
                    MainActivity.testLibrary.addInfoToSend("adid", sessionFailureResponseData.adid);
                    MainActivity.testLibrary.addInfoToSend("willRetry", String.valueOf(sessionFailureResponseData.willRetry));
                    if (sessionFailureResponseData.jsonResponse != null) {
                        MainActivity.testLibrary.addInfoToSend("jsonResponse", sessionFailureResponseData.jsonResponse.toString());
                    }
                    MainActivity.testLibrary.sendInfoToServer(localBasePath);
                }
            });
        }

        if (command.containsParameter("eventCallbackSendSuccess")) {
            final String localBasePath = basePath;
            adjustConfig.setOnEventTrackingSucceededListener(new OnEventTrackingSucceededListener() {
                @Override
                public void onEventTrackingSucceeded(AdjustEventSuccess eventSuccessResponseData) {
                    Log.d("TestApp", "event_success = " + eventSuccessResponseData.toString());

                    MainActivity.testLibrary.addInfoToSend("message", eventSuccessResponseData.message);
                    MainActivity.testLibrary.addInfoToSend("timestamp", eventSuccessResponseData.timestamp);
                    MainActivity.testLibrary.addInfoToSend("adid", eventSuccessResponseData.adid);
                    MainActivity.testLibrary.addInfoToSend("eventToken", eventSuccessResponseData.eventToken);
                    MainActivity.testLibrary.addInfoToSend("callbackId", eventSuccessResponseData.callbackId);
                    if (eventSuccessResponseData.jsonResponse != null ) {
                        MainActivity.testLibrary.addInfoToSend("jsonResponse", eventSuccessResponseData.jsonResponse.toString());
                    }
                    MainActivity.testLibrary.sendInfoToServer(localBasePath);
                }
            });
        }

        if (command.containsParameter("eventCallbackSendFailure")) {
            final String localBasePath = basePath;
            adjustConfig.setOnEventTrackingFailedListener(new OnEventTrackingFailedListener() {
                @Override
                public void onEventTrackingFailed(AdjustEventFailure eventFailureResponseData) {
                    Log.d("TestApp", "event_fail = " + eventFailureResponseData.toString());

                    MainActivity.testLibrary.addInfoToSend("message", eventFailureResponseData.message);
                    MainActivity.testLibrary.addInfoToSend("timestamp", eventFailureResponseData.timestamp);
                    MainActivity.testLibrary.addInfoToSend("adid", eventFailureResponseData.adid);
                    MainActivity.testLibrary.addInfoToSend("eventToken", eventFailureResponseData.eventToken);
                    MainActivity.testLibrary.addInfoToSend("callbackId", eventFailureResponseData.callbackId);
                    MainActivity.testLibrary.addInfoToSend("willRetry", String.valueOf(eventFailureResponseData.willRetry));
                    if (eventFailureResponseData.jsonResponse != null) {
                        MainActivity.testLibrary.addInfoToSend("jsonResponse", eventFailureResponseData.jsonResponse.toString());
                    }
                    MainActivity.testLibrary.sendInfoToServer(localBasePath);
                }
            });
        }

        if (command.containsParameter("deferredDeeplinkCallback")) {
            String launchDeferredDeeplinkS = command.getFirstParameterValue("deferredDeeplinkCallback");
            final boolean launchDeferredDeeplink = "true".equals(launchDeferredDeeplinkS);
            final String localBasePath = basePath;
            adjustConfig.setOnDeferredDeeplinkResponseListener(new OnDeferredDeeplinkResponseListener() {
                @Override
                public boolean launchReceivedDeeplink(Uri deeplink) {
                    Log.d("TestApp", "deferred_deep_link = " + deeplink.toString());
                    MainActivity.testLibrary.addInfoToSend("deeplink", deeplink.toString());
                    MainActivity.testLibrary.sendInfoToServer(localBasePath);
                    return launchDeferredDeeplink;
                }
            });
        }

        if (command.containsParameter("remoteTriggerCallback")) {
            Log.d("TestApp", "remoteTriggerCallback detected");
            final String localBasePath = basePath;
            adjustConfig.setOnRemoteTriggerListener(new OnRemoteTriggerListener() {
                @Override
                public void onRemoteTrigger(AdjustRemoteTrigger trigger) {
                    Log.d("TestApp", "Remote trigger callback called!");
                    Log.d("TestApp", String.format("onRemoteTrigger label: %s, payload: %s", trigger.getLabel(), trigger.getPayload()));
                    MainActivity.testLibrary.addInfoToSend("label", trigger.getLabel());

                    if (trigger.getPayload() != null) {
                        MainActivity.testLibrary.addInfoToSend("payload", trigger.getPayload().toString());
                    } else {
                        Log.d("TestApp", "Remote trigger payload is null");
                        MainActivity.testLibrary.addInfoToSend("payload", "null");
                    }

                    MainActivity.testLibrary.sendInfoToServer(localBasePath);
                }
            });
        }

        if (command.containsParameter("firstSessionDelayEnabled")) {
            String firstSessionDelayEnabledS = command.getFirstParameterValue("firstSessionDelayEnabled");
            boolean firstSessionDelayEnabled = "true".equals(firstSessionDelayEnabledS);
            if (firstSessionDelayEnabled) {
                adjustConfig.enableFirstSessionDelay();
            }
        }

        if (command.containsParameter("googleAdIdReadingEnabled")) {
            String googleAdIdReadingEnabledS = command.getFirstParameterValue("googleAdIdReadingEnabled");
            boolean googleAdIdReadingEnabled = "true".equals(googleAdIdReadingEnabledS);
            if (!googleAdIdReadingEnabled) {
                adjustConfig.disableGoogleAdIdReading();
            }
        }

        if (command.containsParameter("androidIdReadingEnabled")) {
            String androidIdReadingEnabledS = command.getFirstParameterValue("androidIdReadingEnabled");
            boolean androidIdReadingEnabled = "true".equals(androidIdReadingEnabledS);
            if (!androidIdReadingEnabled) {
                adjustConfig.disableAndroidIdReading();
            }
        }

        if (command.containsParameter("appSetIdReadingEnabled")) {
            String appSetIdReadingEnabledS = command.getFirstParameterValue("appSetIdReadingEnabled");
            boolean appSetIdReadingEnabled = "true".equals(appSetIdReadingEnabledS);
            if (!appSetIdReadingEnabled) {
                adjustConfig.disableAppSetIdReading();
            }
        }

        if (command.containsParameter("fbIdReadingEnabled")) {
            String fbIdReadingEnabledS = command.getFirstParameterValue("fbIdReadingEnabled");
            boolean fbIdReadingEnabled = "true".equals(fbIdReadingEnabledS);
            if (!fbIdReadingEnabled) {
                adjustConfig.disableFbIdReading();
            }
        }

        if (command.containsParameter("fireAdIdReadingEnabled")) {
            String fireAdIdReadingEnabledS = command.getFirstParameterValue("fireAdIdReadingEnabled");
            boolean fireAdIdReadingEnabled = "true".equals(fireAdIdReadingEnabledS);
            if (!fireAdIdReadingEnabled) {
                adjustConfig.disableFireAdIdReading();
            }
        }

        if (command.containsParameter("deviceIdsFromPluginsReadingEnabled")) {
            String deviceIdsFromPluginsReadingEnabledS = command.getFirstParameterValue("deviceIdsFromPluginsReadingEnabled");
            boolean deviceIdsFromPluginsReadingEnabled = "true".equals(deviceIdsFromPluginsReadingEnabledS);
            if (!deviceIdsFromPluginsReadingEnabled) {
                adjustConfig.disableDeviceIdsFromPluginsReading();
            }
        }

        if (command.containsParameter("deviceIdsReadingEnabled")) {
            String deviceIdsReadingEnabledS = command.getFirstParameterValue("deviceIdsReadingEnabled");
            boolean deviceIdsReadingEnabled = "true".equals(deviceIdsReadingEnabledS);
            if (!deviceIdsReadingEnabled) {
                adjustConfig.disableDeviceIdsReading();
            }
        }
    }

    private void start() {
        config();
        int configNumber = 0;
        if (command.parameters.containsKey("configName")) {
            String configName = command.getFirstParameterValue("configName");
            configNumber = Integer.parseInt(configName.substring(configName.length() - 1));
        }

        AdjustConfig adjustConfig = savedConfigs.get(configNumber);

        //adjustConfig.setBasePath(basePath);
        Adjust.initSdk(adjustConfig);

        this.savedConfigs.remove(0);
    }

    private void event() throws NullPointerException {
        int eventNumber = 0;
        if (command.parameters.containsKey("eventName")) {
            String eventName = command.getFirstParameterValue("eventName");
            eventNumber = Integer.parseInt(eventName.substring(eventName.length() - 1));
        }

        AdjustEvent adjustEvent;
        if (savedEvents.indexOfKey(eventNumber) >= 0) {
            adjustEvent = savedEvents.get(eventNumber);
        } else {
            String eventToken = command.getFirstParameterValue("eventToken");
            adjustEvent = new AdjustEvent(eventToken);
            savedEvents.put(eventNumber, adjustEvent);
        }

        if (command.parameters.containsKey("revenue")) {
            List<String> revenueParams = command.parameters.get("revenue");
            String currency = revenueParams.get(0);
            double revenue = Double.parseDouble(revenueParams.get(1));
            adjustEvent.setRevenue(revenue, currency);
        }

        if (command.parameters.containsKey("callbackParams")) {
            List<String> callbackParams = command.parameters.get("callbackParams");
            for (int i = 0; i < callbackParams.size(); i = i + 2) {
                String key = callbackParams.get(i);
                String value = callbackParams.get(i + 1);
                adjustEvent.addCallbackParameter(key, value);
            }
        }
        if (command.parameters.containsKey("partnerParams")) {
            List<String> partnerParams = command.parameters.get("partnerParams");
            for (int i = 0; i < partnerParams.size(); i = i + 2) {
                String key = partnerParams.get(i);
                String value = partnerParams.get(i + 1);
                adjustEvent.addPartnerParameter(key, value);
            }
        }
        if (command.parameters.containsKey("orderId")) {
            String orderId = command.getFirstParameterValue("orderId");
            adjustEvent.setOrderId(orderId);
        }
        if (command.parameters.containsKey("deduplicationId")) {
            String deduplicationId = command.getFirstParameterValue("deduplicationId");
            adjustEvent.setDeduplicationId(deduplicationId);
        }
        if (command.parameters.containsKey("callbackId")) {
            String callbackId = command.getFirstParameterValue("callbackId");
            adjustEvent.setCallbackId(callbackId);
        }
        if (command.parameters.containsKey("productId")) {
            String productId = command.getFirstParameterValue("productId");
            adjustEvent.setProductId(productId);
        }
        if (command.parameters.containsKey("purchaseToken")) {
            String purchaseToken = command.getFirstParameterValue("purchaseToken");
            adjustEvent.setPurchaseToken(purchaseToken);
        }

//        Adjust.trackEvent(adjustEvent);
    }

    private void trackEvent() {
        event();
        int eventNumber = 0;
        if (command.parameters.containsKey("eventName")) {
            String eventName = command.getFirstParameterValue("eventName");
            eventNumber = Integer.parseInt(eventName.substring(eventName.length() - 1));
        }

        AdjustEvent adjustEvent = savedEvents.get(eventNumber);
        Adjust.trackEvent(adjustEvent);

        this.savedEvents.remove(0);
    }

    private void setReferrer() {
        String referrer = command.getFirstParameterValue("referrer");
        Adjust.setReferrer(referrer, this.context);
    }

    private void pause() {
        Adjust.onPause();
    }

    private void resume() {
        Adjust.onResume();
    }

    private void setEnabled() {
        Boolean enabled = Boolean.valueOf(command.getFirstParameterValue("enabled"));
        if (enabled){
            Adjust.enable();
        }else {
            Adjust.disable();
        }
    }

    private void setOfflineMode() {
        Boolean enabled = Boolean.valueOf(command.getFirstParameterValue("enabled"));
        if (enabled) {
            Adjust.switchToOfflineMode();
        }else {
            Adjust.switchBackToOnlineMode();
        }
    }

    private void addGlobalCallbackParameter() {
        if (command.containsParameter("KeyValue")) {
            List<String> keyValuePairs = command.parameters.get("KeyValue");
            for (int i = 0; i<keyValuePairs.size() ; i = i+2) {
                String key = keyValuePairs.get(i);
                String value = keyValuePairs.get(i+1);
                Adjust.addGlobalCallbackParameter(key, value);
            }
        }
    }

    private void addGlobalPartnerParameter() {
        if (command.containsParameter("KeyValue")) {
            List<String> keyValuePairs = command.parameters.get("KeyValue");
            for (int i = 0; i<keyValuePairs.size() ; i = i+2) {
                String key = keyValuePairs.get(i);
                String value = keyValuePairs.get(i+1);
                Adjust.addGlobalPartnerParameter(key, value);
            }
        }
    }

    private void removeGlobalCallbackParameter() {
        if (command.containsParameter("key")) {
            List<String> keys = command.parameters.get("key");
            for (int i = 0; i<keys.size() ; i = i+1) {
                String key = keys.get(i);
                Adjust.removeGlobalCallbackParameter(key);
            }
        }
    }

    private void removeGlobalPartnerParameter() {
        if (command.containsParameter("key")) {
            List<String> keys = command.parameters.get("key");
            for (int i = 0; i<keys.size() ; i = i+1) {
                String key = keys.get(i);
                Adjust.removeGlobalPartnerParameter(key);
            }
        }
    }

    private void removeGlobalCallbackParameters() {
        Adjust.removeGlobalCallbackParameters();
    }

    private void removeGlobalPartnerParameters() {
        Adjust.removeGlobalPartnerParameters();
    }

    private void setPushToken() {
        String token = command.getFirstParameterValue("pushToken");

        Adjust.setPushToken(token, context);
    }

    private void setExternalUserId() {
        String externalUserId = command.getFirstParameterValue("externalUserId");
        Adjust.setExternalUserId(externalUserId, context);
    }

    private void removeExternalUserId() {
        Adjust.removeExternalUserId(context);
    }
/*
    private void teardown() throws NullPointerException {
        String deleteStateString = command.getFirstParameterValue("deleteState");
        boolean deleteState = Boolean.parseBoolean(deleteStateString);

        Log.d("TestApp", "calling teardown with delete state");
        AdjustFactory.teardown(this.context, deleteState);
    }
*/
    private void openDeeplink() {
        String deeplink = command.getFirstParameterValue("deeplink");
        String referrer = command.getFirstParameterValue("referrer");

        AdjustDeeplink adjustDeeplink = new AdjustDeeplink(Uri.parse(deeplink));
        if (referrer != null) {
            adjustDeeplink.setReferrer(Uri.parse(referrer));
        }

        Adjust.processDeeplink(adjustDeeplink, this.context);
    }

    private void sendReferrer() {
        String referrer = command.getFirstParameterValue("referrer");

        Adjust.setReferrer(referrer, this.context);
    }

    private void gdprForgetMe() {
        Adjust.gdprForgetMe(this.context);
    }

    private void thirdPartySharing() {
        String isEnabledString =
                command.getFirstParameterValue("isEnabled");
        Boolean isEnabledBoolean =
                Util.strictParseStringToBoolean(isEnabledString);

        AdjustThirdPartySharing adjustThirdPartySharing =
                new AdjustThirdPartySharing(isEnabledBoolean);

        if (command.parameters.containsKey("granularOptions")) {
            List<String> granularOptions = command.parameters.get("granularOptions");
            for (int i = 0; i < granularOptions.size(); i = i + 3) {
                String partnerName = granularOptions.get(i);
                String key = granularOptions.get(i + 1);
                String value = granularOptions.get(i + 2);
                adjustThirdPartySharing.addGranularOption(partnerName, key, value);
            }
        }

        if (command.parameters.containsKey("partnerSharingSettings")) {
            List<String> partnerSharingSettings = command.parameters.get("partnerSharingSettings");
            for (int i = 0; i < partnerSharingSettings.size(); i = i + 3) {
                String partnerName = partnerSharingSettings.get(i);
                String key = partnerSharingSettings.get(i + 1);
                String valueString = partnerSharingSettings.get(i + 2);
                Boolean valueBoolean = Util.strictParseStringToBoolean(valueString);
                if (valueBoolean != null) {
                    adjustThirdPartySharing.addPartnerSharingSetting(partnerName, key, valueBoolean);
                }
            }
        }

        Adjust.trackThirdPartySharing(adjustThirdPartySharing);
    }

    private void measurementConsent() {
        String measurementConsentString =
                command.getFirstParameterValue("isEnabled");
        boolean measurementConsent = "true".equals(measurementConsentString);

        Adjust.trackMeasurementConsent(measurementConsent);
    }

    private void trackAdRevenue() {
        String adRevenueSource = command.getFirstParameterValue("adRevenueSource");
        AdjustAdRevenue adjustAdRevenue = new AdjustAdRevenue(adRevenueSource);

        if (command.parameters.containsKey("revenue")) {
            List<String> revenueParams = command.parameters.get("revenue");
            String currency = revenueParams.get(0);
            Double revenue = Double.valueOf(revenueParams.get(1));
            adjustAdRevenue.setRevenue(revenue, currency);
        }

        if (command.parameters.containsKey("adImpressionsCount")) {
            Integer adImpressionsCount =
                    Integer.valueOf(command.getFirstParameterValue("adImpressionsCount"));
            adjustAdRevenue.setAdImpressionsCount(adImpressionsCount);
        }

        if (command.parameters.containsKey("adRevenueNetwork")) {
            String adRevenueNetwork = command.getFirstParameterValue("adRevenueNetwork");
            adjustAdRevenue.setAdRevenueNetwork(adRevenueNetwork);
        }

        if (command.parameters.containsKey("adRevenueUnit")) {
            String adRevenueUnit = command.getFirstParameterValue("adRevenueUnit");
            adjustAdRevenue.setAdRevenueUnit(adRevenueUnit);
        }

        if (command.parameters.containsKey("adRevenuePlacement")) {
            String adRevenuePlacement = command.getFirstParameterValue("adRevenuePlacement");
            adjustAdRevenue.setAdRevenuePlacement(adRevenuePlacement);
        }

        if (command.parameters.containsKey("callbackParams")) {
            List<String> callbackParams = command.parameters.get("callbackParams");
            for (int i = 0; i < callbackParams.size(); i = i + 2) {
                String key = callbackParams.get(i);
                String value = callbackParams.get(i + 1);
                adjustAdRevenue.addCallbackParameter(key, value);
            }
        }
        if (command.parameters.containsKey("partnerParams")) {
            List<String> partnerParams = command.parameters.get("partnerParams");
            for (int i = 0; i < partnerParams.size(); i = i + 2) {
                String key = partnerParams.get(i);
                String value = partnerParams.get(i + 1);
                adjustAdRevenue.addPartnerParameter(key, value);
            }
        }

        Adjust.trackAdRevenue(adjustAdRevenue);
    }

    private void trackPlayStoreSubscription() {
        long price = Long.parseLong(command.getFirstParameterValue("revenue"));
        String currency = command.getFirstParameterValue("currency");
        long purchaseTime = Long.parseLong(command.getFirstParameterValue("transactionDate"));
        String sku = command.getFirstParameterValue("productId");
        String signature = command.getFirstParameterValue("receipt");
        String purchaseToken = command.getFirstParameterValue("purchaseToken");
        String orderId = command.getFirstParameterValue("transactionId");

        AdjustPlayStoreSubscription subscription = new AdjustPlayStoreSubscription(
                price,
                currency,
                sku,
                orderId,
                signature,
                purchaseToken);
        subscription.setPurchaseTime(purchaseTime);

        if (command.parameters.containsKey("callbackParams")) {
            List<String> callbackParams = command.parameters.get("callbackParams");
            for (int i = 0; i < callbackParams.size(); i = i + 2) {
                String key = callbackParams.get(i);
                String value = callbackParams.get(i + 1);
                subscription.addCallbackParameter(key, value);
            }
        }
        if (command.parameters.containsKey("partnerParams")) {
            List<String> partnerParams = command.parameters.get("partnerParams");
            for (int i = 0; i < partnerParams.size(); i = i + 2) {
                String key = partnerParams.get(i);
                String value = partnerParams.get(i + 1);
                subscription.addPartnerParameter(key, value);
            }
        }

        Adjust.trackPlayStoreSubscription(subscription);
    }

    private void verifyPurchase() {
        String sku = command.getFirstParameterValue("productId");
        String purchaseToken = command.getFirstParameterValue("purchaseToken");

        final String localBasePath = basePath;
        AdjustPlayStorePurchase purchase = new AdjustPlayStorePurchase(sku, purchaseToken);
        Adjust.verifyPlayStorePurchase(purchase, new OnPurchaseVerificationFinishedListener() {
            @Override
            public void onVerificationFinished(AdjustPurchaseVerificationResult result) {
                MainActivity.testLibrary.addInfoToSend("verification_status", result.getVerificationStatus());
                MainActivity.testLibrary.addInfoToSend("code", String.valueOf(result.getCode()));
                MainActivity.testLibrary.addInfoToSend("message", result.getMessage());
                MainActivity.testLibrary.sendInfoToServer(localBasePath);
            }
        });
    }

    private void verifyTrack() {
        event();
        int eventNumber = 0;
        if (command.parameters.containsKey("eventName")) {
            String eventName = command.getFirstParameterValue("eventName");
            eventNumber = Integer.parseInt(eventName.substring(eventName.length() - 1));
        }

        AdjustEvent adjustEvent = savedEvents.get(eventNumber);
        final String localBasePath = basePath;

        Adjust.verifyAndTrackPlayStorePurchase(adjustEvent, result -> {
            MainActivity.testLibrary.addInfoToSend("verification_status", result.getVerificationStatus());
            MainActivity.testLibrary.addInfoToSend("code", String.valueOf(result.getCode()));
            MainActivity.testLibrary.addInfoToSend("message", result.getMessage());
            MainActivity.testLibrary.sendInfoToServer(localBasePath);
        });

        this.savedEvents.remove(0);
    }

    private void processDeeplink() {
        String deeplink = command.getFirstParameterValue("deeplink");
        Uri deeplinkUri = Uri.parse(deeplink);
        final String localBasePath = basePath;
        AdjustDeeplink adjustDeeplink = new AdjustDeeplink(deeplinkUri);
        Adjust.processAndResolveDeeplink(adjustDeeplink, context, new OnDeeplinkResolvedListener() {
            @Override
            public void onDeeplinkResolved(String resolvedLink) {
                MainActivity.testLibrary.addInfoToSend("resolved_link", resolvedLink);
                MainActivity.testLibrary.sendInfoToServer(localBasePath);
            }
        });
    }

    private void attributionGetter() {
        String testCallbackId = command.getFirstParameterValue("testCallbackId");

        Adjust.getAttribution(attribution -> {
            Map<String, String> fields = new HashMap<>();
            fields.put("test_callback_id", testCallbackId);
            if (attribution.trackerToken != null)
                fields.put("tracker_token", attribution.trackerToken);
            if (attribution.trackerName != null)
                fields.put("tracker_name", attribution.trackerName);
            if (attribution.network != null)
                fields.put("network", attribution.network);
            if (attribution.campaign != null)
                fields.put("campaign", attribution.campaign);
            if (attribution.adgroup != null)
                fields.put("adgroup", attribution.adgroup);
            if (attribution.creative != null)
                fields.put("creative", attribution.creative);
            if (attribution.clickLabel != null)
                fields.put("click_label", attribution.clickLabel);
            if (attribution.costType != null)
                fields.put("cost_type", attribution.costType);
            if (attribution.costAmount != null)
                fields.put("cost_amount", attribution.costAmount.toString());
            if (attribution.costCurrency != null)
                fields.put("cost_currency", attribution.costCurrency);
            if (attribution.fbInstallReferrer != null)
                fields.put("fb_install_referrer", attribution.fbInstallReferrer);
            if (attribution.jsonResponse != null)
                fields.put("json_response", attribution.jsonResponse);

            MainActivity.testLibrary.setInfoToSend(fields);
            MainActivity.testLibrary.sendInfoToServer(basePath);
        });
    }

    private void attributionGetterWithTimeout() {
        long timeout = Long.parseLong(command.getFirstParameterValue("timeout"));
        String testCallbackId = command.getFirstParameterValue("testCallbackId");

        Adjust.getAttributionWithTimeout(context, timeout, attribution -> {
            Map<String, String> fields = new HashMap<>();
            fields.put("test_callback_id", testCallbackId);
            if (attribution != null) {
                if (attribution.trackerToken != null)
                    fields.put("tracker_token", attribution.trackerToken);
                if (attribution.trackerName != null)
                    fields.put("tracker_name", attribution.trackerName);
                if (attribution.network != null)
                    fields.put("network", attribution.network);
                if (attribution.campaign != null)
                    fields.put("campaign", attribution.campaign);
                if (attribution.adgroup != null)
                    fields.put("adgroup", attribution.adgroup);
                if (attribution.creative != null)
                    fields.put("creative", attribution.creative);
                if (attribution.clickLabel != null)
                    fields.put("click_label", attribution.clickLabel);
                if (attribution.costType != null)
                    fields.put("cost_type", attribution.costType);
                if (attribution.costAmount != null)
                    fields.put("cost_amount", attribution.costAmount.toString());
                if (attribution.costCurrency != null)
                    fields.put("cost_currency", attribution.costCurrency);
                if (attribution.fbInstallReferrer != null)
                    fields.put("fb_install_referrer", attribution.fbInstallReferrer);
                if (attribution.jsonResponse != null)
                    fields.put("json_response", attribution.jsonResponse);

                MainActivity.testLibrary.setInfoToSend(fields);
            } else {
                MainActivity.testLibrary.addInfoToSend("attribution", "null");
            }

            MainActivity.testLibrary.sendInfoToServer(basePath);
        });
    }

    private void adidGetter() {
        String testCallbackId = command.getFirstParameterValue("testCallbackId");

        Adjust.getAdid(adid -> {
            MainActivity.testLibrary.addInfoToSend("adid", adid);
            MainActivity.testLibrary.addInfoToSend("test_callback_id", testCallbackId);
            MainActivity.testLibrary.sendInfoToServer(basePath);
        });
    }

    private void adidGetterWithTimeout() {
        long timeout = Long.parseLong(command.getFirstParameterValue("timeout"));
        String testCallbackId = command.getFirstParameterValue("testCallbackId");

        Adjust.getAdidWithTimeout(context, timeout, adid -> {
            if (adid != null) {
                MainActivity.testLibrary.addInfoToSend("adid", adid);
            } else {
                MainActivity.testLibrary.addInfoToSend("adid", "null");
            }
            MainActivity.testLibrary.addInfoToSend("test_callback_id", testCallbackId);
            MainActivity.testLibrary.sendInfoToServer(basePath);
        });
    }

    private void tpsSettingsGetter() {
        long timeout = Long.parseLong(command.getFirstParameterValue("timeout"));
        String testCallbackId = command.getFirstParameterValue("testCallbackId");

        Adjust.getThirdPartySharingSettingsWithTimeout(context, timeout, adjustThirdPartySharingResult -> {
            Map<String, String> fields = new HashMap<>();
            if (adjustThirdPartySharingResult != null) {
                fields.put("third_party_sharing", adjustThirdPartySharingResult.getThirdPartySharingSettingsJson());
            }
            MainActivity.testLibrary.setInfoToSend(fields);
            MainActivity.testLibrary.addInfoToSend("test_callback_id", testCallbackId);
            MainActivity.testLibrary.sendInfoToServer(basePath);
        });
    }

    private void getLastDeeplink() {
        String testCallbackId = command.getFirstParameterValue("testCallbackId");
        final String localBasePath = basePath;

        Adjust.getLastDeeplink(context, new OnLastDeeplinkReadListener() {
            @Override
            public void onLastDeeplinkRead(Uri deeplink) {
                MainActivity.testLibrary.addInfoToSend("last_deeplink", deeplink == null ? "" : deeplink.toString());
                MainActivity.testLibrary.addInfoToSend("test_callback_id", testCallbackId);
                MainActivity.testLibrary.sendInfoToServer(localBasePath);
            }
        });
    }

    private void endFirstSessionDelay() {
        Adjust.endFirstSessionDelay();
    }

    private void coppaComplianceInDelay() {
        String isEnabledString = command.getFirstParameterValue("isEnabled");
        if ("true".equals(isEnabledString)) {
            Adjust.enableCoppaComplianceInDelay();
        }
        if ("false".equals(isEnabledString)) {
            Adjust.disableCoppaComplianceInDelay();
        }
    }

    private void playStoreKidsComplianceInDelay() {
        String isEnabledString = command.getFirstParameterValue("isEnabled");
        if ("true".equals(isEnabledString)) {
            Adjust.enablePlayStoreKidsComplianceInDelay();
        }
        if ("false".equals(isEnabledString)) {
            Adjust.disablePlayStoreKidsComplianceInDelay();
        }
    }

    private void externalDeviceIdInDelay() {
        String externalDeviceId = command.getFirstParameterValue("externalDeviceId");
        Adjust.setExternalDeviceIdInDelay(externalDeviceId);
    }

    private void sdkVersionGetter() {
        String testCallbackId = command.getFirstParameterValue("testCallbackId");

        Adjust.getSdkVersion(sdkVersion -> {
            MainActivity.testLibrary.addInfoToSend("sdk_version", sdkVersion);
            MainActivity.testLibrary.addInfoToSend("test_callback_id", testCallbackId);
            MainActivity.testLibrary.sendInfoToServer(basePath);
        });
    }

    private void externalUserIdGetter() {
        String testCallbackId = command.getFirstParameterValue("testCallbackId");

        Adjust.getExternalUserId(context, externalUserId -> {
            if (externalUserId != null) {
                MainActivity.testLibrary.addInfoToSend("external_user_id", externalUserId);
            } else {
                MainActivity.testLibrary.addInfoToSend("external_user_id", "null");
            }
            MainActivity.testLibrary.addInfoToSend("test_callback_id", testCallbackId);
            MainActivity.testLibrary.sendInfoToServer(basePath);
        });
    }

    private void googleAdIdGetter() {
        String testCallbackId = command.getFirstParameterValue("testCallbackId");

        Adjust.getGoogleAdId(context, googleAdId -> {
            MainActivity.testLibrary.addInfoToSend("gps_adid", googleAdId);
            MainActivity.testLibrary.addInfoToSend("test_callback_id", testCallbackId);
            MainActivity.testLibrary.sendInfoToServer(basePath);
        });
    }

    private void amazonAdIdGetter() {
        String testCallbackId = command.getFirstParameterValue("testCallbackId");

        Adjust.getAmazonAdId(context, amazonAdId -> {
            MainActivity.testLibrary.addInfoToSend("fire_adid", amazonAdId);
            MainActivity.testLibrary.addInfoToSend("test_callback_id", testCallbackId);
            MainActivity.testLibrary.sendInfoToServer(basePath);
        });
    }
/*
    private void testBegin() {
        if (command.containsParameter("teardown")) {
            this.basePath = command.getFirstParameterValue("basePath");
        }

        AdjustTestOptions teardownOption = new AdjustTestOptions();
        teardownOption.teardown = true;
        teardownOption.context = this.context;

        AdjustFactory.teardown(this.context);
        AdjustFactory.setTimerInterval(-1);
        AdjustFactory.setTimerStart(-1);
        AdjustFactory.setSessionInterval(-1);
        AdjustFactory.setSubsessionInterval(-1);
        savedEvents = new HashMap<Integer, AdjustEvent>();
        savedConfigs = new HashMap<Integer, AdjustConfig>();
    }

    private void testEnd() {
        AdjustFactory.teardown(this.context, true);
    }
    */
}
