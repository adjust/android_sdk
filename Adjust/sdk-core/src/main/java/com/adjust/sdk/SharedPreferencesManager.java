package com.adjust.sdk;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.text.TextUtils;

/**
 * Class used for shared preferences manipulation.
 *
 * @author Ugljesa Erceg (uerceg)
 * @since 7th July 2017
 */

public class SharedPreferencesManager {
    /**
     * Name of Adjust preferences.
     */
    private static final String PREFS_NAME = "adjust_preferences";

    /**
     * Key name for referrers.
     */
    private static final String PREFS_KEY_RAW_REFERRERS = "raw_referrers";

    /**
     * Key name for push token.
     */
    private static final String PREFS_KEY_PUSH_TOKEN = "push_token";

    /**
     * Key name for external user ID.
     */
    private static final String PREFS_KEY_EXTERNAL_USER_ID = "external_user_id";

    /**
     * Key name for info about whether install has been tracked or not.
     */
    private static final String PREFS_KEY_INSTALL_TRACKED = "install_tracked";

    private static final String PREFS_KEY_GDPR_FORGET_ME = "gdpr_forget_me";

    private static final String PREFS_KEY_DEEPLINK_URL = "deeplink_url";

    private static final String PREFS_KEY_DEEPLINK_REFERRER = "deeplink_referrer";

    private static final String PREFS_KEY_DEEPLINK_CLICK_TIME = "deeplink_click_time";

    private static final String PREFS_KEY_DEEPLINK_URL_CACHED = "deeplink_url_cached";

    private static final String PREFS_KEY_PREINSTALL_PAYLOAD_READ_STATUS
            = "preinstall_payload_read_status";

    private static final String PREFS_KEY_PREINSTALL_SYSTEM_INSTALLER_REFERRER
            = "preinstall_system_installer_referrer";

    private static final String PREFS_KEY_CONTROL_PARAMS = "control_params";

    private static final String PREFS_KEY_LVL_TRACKED = "lvl_tracked";

    private static final String PREFS_KEY_TPS_RESULT_SETTINGS = "tps_result_settings";

    /**
     * Index for raw referrer string content in saved JSONArray object.
     */
    private static final int INDEX_RAW_REFERRER = 0;

    /**
     * Index for click time in saved JSONArray object.
     */
    private static final int INDEX_CLICK_TIME = 1;

    /**
     * Index for information whether referrer is being sent in saved JSONArray object.
     */
    private static final int INDEX_IS_SENDING = 2;

    /**
     * Number of persisted referrers.
     */
    private static final int REFERRERS_COUNT = 10;

    /**
     * Shared preferences of the app.
     */
    private static SharedPreferences sharedPreferences;

    /**
     * Shared preferences editor of the app.
     */
    private static SharedPreferences.Editor sharedPreferencesEditor;

    /**
     * Singleton instance.
     */
    private static SharedPreferencesManager defaultInstance;

    /**
     * Default constructor.
     *
     * @param context Application context
     */
    private SharedPreferencesManager(final Context context) {
        try {
            sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            sharedPreferencesEditor = sharedPreferences.edit();
        } catch (Exception exception) {
            AdjustFactory.getLogger().error("Cannot access to SharedPreferences", exception.getMessage());
            sharedPreferences = null;
            sharedPreferencesEditor = null;
        }
    }

    public static synchronized SharedPreferencesManager getDefaultInstance(final Context context) {
        if (defaultInstance == null) {
            defaultInstance = new SharedPreferencesManager(context);
        }
        return defaultInstance;
    }

    /**
     * Save raw referrer string into shared preferences.
     *
     * @param rawReferrer Raw referrer string
     * @param clickTime   Click time
     */
    public synchronized void saveRawReferrer(final String rawReferrer, final long clickTime) {
        try {
            if (getRawReferrer(rawReferrer, clickTime) != null) {
                return;
            }

            JSONArray rawReferrerArray = getRawReferrerArray();

            // There are exactly REFERRERS_COUNT saved referrers, do nothing.
            if (rawReferrerArray.length() == REFERRERS_COUNT) {
                return;
            }

            JSONArray newRawReferrer = new JSONArray();
            newRawReferrer.put(INDEX_RAW_REFERRER, rawReferrer);
            newRawReferrer.put(INDEX_CLICK_TIME, clickTime);
            newRawReferrer.put(INDEX_IS_SENDING, 0);

            rawReferrerArray.put(newRawReferrer);
            saveRawReferrerArray(rawReferrerArray);
        } catch (JSONException e) {
        }
    }

    /**
     * Save referrer array to shared preferences.
     *
     * @param rawReferrerArray Array of referrers to be saved
     */
    public synchronized void saveRawReferrerArray(final JSONArray rawReferrerArray) {
        try {
            saveString(PREFS_KEY_RAW_REFERRERS, rawReferrerArray.toString());
        } catch (Throwable t) {
            remove(PREFS_KEY_RAW_REFERRERS);
        }
    }

    /**
     * Remove referrer information from shared preferences.
     *
     * @param clickTime   Click time
     * @param rawReferrer Raw referrer string
     */
    public synchronized void removeRawReferrer(final String rawReferrer, final long clickTime) {
        // Don't even try to remove null or empty referrers since they shouldn't exist in shared preferences.
        if (rawReferrer == null || rawReferrer.length() == 0) {
            return;
        }

        int rawReferrerIndex = getRawReferrerIndex(rawReferrer, clickTime);

        if (rawReferrerIndex < 0) {
            return;
        }

        JSONArray rawReferrerArray = getRawReferrerArray();

        // Rebuild queue without referrer that should be removed.
        JSONArray updatedReferrers = new JSONArray();

        for (int i = 0; i < rawReferrerArray.length(); i += 1) {
            if (i == rawReferrerIndex) {
                continue;
            }

            try {
                updatedReferrers.put(rawReferrerArray.getJSONArray(i));
            } catch (JSONException e) {
            }
        }

        // Save new referrer queue JSON array as string back to shared preferences.
        saveString(PREFS_KEY_RAW_REFERRERS, updatedReferrers.toString());
    }

    /**
     * Get saved referrer JSONArray object.
     *
     * @param rawReferrer Raw referrer string
     * @param clickTime   Click time
     * @return JSONArray object containing referrer information. Defaults to null if not found.
     */
    public synchronized JSONArray getRawReferrer(final String rawReferrer, final long clickTime) {
        int rawReferrerIndex = getRawReferrerIndex(rawReferrer, clickTime);
        if (rawReferrerIndex >= 0) {
            try {
                return getRawReferrerArray().getJSONArray(rawReferrerIndex);
            } catch (JSONException e) {
            }
        }
        return null;
    }

    /**
     * Get array of saved referrer JSONArray objects.
     *
     * @return JSONArray of saved referrers. Defaults to empty JSONArray if none found.
     */
    public synchronized JSONArray getRawReferrerArray() {
        String referrerQueueString = getString(PREFS_KEY_RAW_REFERRERS);

        if (referrerQueueString != null) {
            try {
                JSONArray rawReferrerArray = new JSONArray(referrerQueueString);

                // Initial move for those who have more than REFERRERS_COUNT stored already.
                // Cut the array and leave it with only REFERRERS_COUNT elements.
                if (rawReferrerArray.length() > REFERRERS_COUNT) {
                    JSONArray tempReferrerArray = new JSONArray();
                    for (int i = 0; i < REFERRERS_COUNT; i += 1) {
                        tempReferrerArray.put(rawReferrerArray.get(i));
                    }
                    saveRawReferrerArray(tempReferrerArray);
                    return tempReferrerArray;
                }

                return new JSONArray(referrerQueueString);
            } catch (JSONException e) {
            } catch (Throwable t) {
            }
        }

        return new JSONArray();
    }

    /**
     * Save preinstall referrer string into shared preferences.
     *
     * @param referrer Preinstall referrer string
     */
    public synchronized void savePreinstallReferrer(final String referrer) {
        saveString(PREFS_KEY_PREINSTALL_SYSTEM_INSTALLER_REFERRER, referrer);
    }

    /**
     * Get saved preinstall referrer string from shared preferences.
     *
     * @return referrer Preinstall referrer string
     */
    public synchronized String getPreinstallReferrer() {
        return getString(PREFS_KEY_PREINSTALL_SYSTEM_INSTALLER_REFERRER);
    }

    /**
     * Remove saved preinstall referrer string from shared preferences.
     */
    public synchronized void removePreinstallReferrer() {
        remove(PREFS_KEY_PREINSTALL_SYSTEM_INSTALLER_REFERRER);
    }

    /**
     * Initially called upon ActivityHandler initialisation.
     * Used to check if any of the still existing referrers was unsuccessfully being sent before app got killed.
     * If such found - switch it's isBeingSent flag back to "false".
     */
    public synchronized void setSendingReferrersAsNotSent() {
        try {
            JSONArray rawReferrerArray = getRawReferrerArray();
            boolean hasRawReferrersBeenChanged = false;
            for (int i = 0; i < rawReferrerArray.length(); i++) {
                JSONArray rawReferrer = rawReferrerArray.getJSONArray(i);
                int sendingStatus = rawReferrer.optInt(INDEX_IS_SENDING, -1);
                if (sendingStatus == 1) {
                    rawReferrer.put(INDEX_IS_SENDING, 0);
                    hasRawReferrersBeenChanged = true;
                }
            }
            if (hasRawReferrersBeenChanged) {
                saveRawReferrerArray(rawReferrerArray);
            }
        } catch (JSONException e) {
        }
    }

    /**
     * Get index of saved raw referrer.
     *
     * @param rawReferrer Raw referrer string
     * @param clickTime   Click time
     * @return Index of saved referrer. Defaults to -1 if referrer not found.
     */
    private synchronized int getRawReferrerIndex(final String rawReferrer, final long clickTime) {
        try {
            JSONArray rawReferrers = getRawReferrerArray();

            for (int i = 0; i < rawReferrers.length(); i++) {
                JSONArray savedRawReferrer = rawReferrers.getJSONArray(i);
                // Check if raw referrer is already saved.
                String savedRawReferrerString = savedRawReferrer.optString(INDEX_RAW_REFERRER, null);
                if (savedRawReferrerString == null || !savedRawReferrerString.equals(rawReferrer)) {
                    continue;
                }
                long savedClickTime = savedRawReferrer.optLong(INDEX_CLICK_TIME, -1);
                if (savedClickTime != clickTime) {
                    continue;
                }
                // Install referrer found, skip adding it.
                return i;
            }
        } catch (JSONException e) {
        }

        return -1;
    }

    /**
     * Save push token to shared preferences.
     *
     * @param pushToken Push notifications token
     */
    public synchronized void savePushToken(final String pushToken) {
        saveString(PREFS_KEY_PUSH_TOKEN, pushToken);
    }

    /**
     * Get push token from shared preferences.
     *
     * @return Push token value
     */
    public synchronized String getPushToken() {
        return getString(PREFS_KEY_PUSH_TOKEN);
    }

    /**
     * Remove push token from shared preferences.
     */
    public synchronized void removePushToken() {
        remove(PREFS_KEY_PUSH_TOKEN);
    }

    /**
     * Save external user ID to shared preferences. Empty values are ignored.
     *
     * @param externalUserId External user ID
     */
    public synchronized void setExternalUserId(final String externalUserId) {
        if (TextUtils.isEmpty(externalUserId)) {
            return;
        }

        saveString(PREFS_KEY_EXTERNAL_USER_ID, externalUserId);
    }

    /**
     * Get external user ID from shared preferences.
     *
     * @return External user ID, empty when removed, null when never set or not readable
     */
    public synchronized String getExternalUserId() {
        return getString(PREFS_KEY_EXTERNAL_USER_ID);
    }

    /**
     * @return true when shared preferences can be read and hold no external user ID, which
     * {@link #getExternalUserId()} can't tell from preferences that can't be read
     */
    synchronized boolean isExternalUserIdNeverSet() {
        return sharedPreferences != null && !sharedPreferences.contains(PREFS_KEY_EXTERNAL_USER_ID);
    }

    /**
     * Mark external user ID as removed in shared preferences by storing an empty value.
     *
     * @return true when an external user ID was stored, false when it was never set or
     * shared preferences can't be read
     */
    public synchronized boolean removeExternalUserId() {
        if (sharedPreferences == null || !sharedPreferences.contains(PREFS_KEY_EXTERNAL_USER_ID)) {
            return false;
        }

        saveString(PREFS_KEY_EXTERNAL_USER_ID, "");
        return true;
    }

    /**
     * Save information that install has been tracked to shared preferences.
     */
    public synchronized void setInstallTracked() {
        saveBoolean(PREFS_KEY_INSTALL_TRACKED, true);
    }

    /**
     * Get information if install has been tracked from shared preferences. If no info, default to false.
     *
     * @return boolean indicating whether install has been tracked or not
     */
    public synchronized boolean getInstallTracked() {
        return getBoolean(PREFS_KEY_INSTALL_TRACKED, false);
    }

    public synchronized void setGdprForgetMe() {
        saveBoolean(PREFS_KEY_GDPR_FORGET_ME, true);
    }

    public synchronized boolean getGdprForgetMe() {
        return getBoolean(PREFS_KEY_GDPR_FORGET_ME, false);
    }

    public synchronized void removeGdprForgetMe() {
        remove(PREFS_KEY_GDPR_FORGET_ME);
    }

    public synchronized void saveDeeplink(final AdjustDeeplink deeplink, final long clickTime) {
        if (deeplink == null) {
            return;
        }

        if (deeplink.url == null) {
            return;
        }

        saveString(PREFS_KEY_DEEPLINK_URL, deeplink.url.toString());
        saveLong(PREFS_KEY_DEEPLINK_CLICK_TIME, clickTime);

        if (deeplink.referrer != null) {
            saveString(PREFS_KEY_DEEPLINK_REFERRER, deeplink.referrer.toString());
        }
    }

    public synchronized String getDeeplinkUrl() {
        return getString(PREFS_KEY_DEEPLINK_URL);
    }

    public synchronized String getDeeplinkReferrer() {
        return getString(PREFS_KEY_DEEPLINK_REFERRER);
    }

    public synchronized long getDeeplinkClickTime() {
        return getLong(PREFS_KEY_DEEPLINK_CLICK_TIME, -1);
    }

    public synchronized void removeDeeplink() {
        remove(PREFS_KEY_DEEPLINK_URL);
        remove(PREFS_KEY_DEEPLINK_REFERRER);
        remove(PREFS_KEY_DEEPLINK_CLICK_TIME);
    }

    public synchronized void cacheDeeplink(final Uri deeplink) {
        if (deeplink == null) {
            return;
        }

        saveString(PREFS_KEY_DEEPLINK_URL_CACHED, deeplink.toString());
    }

    public synchronized String getCachedDeeplink() {
        return getString(PREFS_KEY_DEEPLINK_URL_CACHED);
    }

    /**
     * Save information that preinstall tracker has been tracked to shared preferences.
     */
    public synchronized void setPreinstallPayloadReadStatus(long status) {
        saveLong(PREFS_KEY_PREINSTALL_PAYLOAD_READ_STATUS, status);
    }

    /**
     * Get information if preinstall tracker has been tracked from shared preferences. If no info, default to 0.
     *
     * @return long returning current read status of each Preinstall location.
     * Default value in binary is `00.....00000000` indicating none of the locations are yet read.
     */
    public synchronized long getPreinstallPayloadReadStatus() {
        return getLong(PREFS_KEY_PREINSTALL_PAYLOAD_READ_STATUS, 0);
    }

    /**
     * Save control params json to shared preferences.
     *
     * @param controlParams Control params json to be saved
     */
    public synchronized void saveControlParams(final JSONObject controlParams) {
        try {
            saveString(PREFS_KEY_CONTROL_PARAMS, controlParams.toString());
        } catch (Throwable t) {
        }
    }

    /**
     * Get saved control params json object.
     *
     * @return JSONObject containing control params information. Defaults to null if not found.
     */
    public synchronized JSONObject getControlParamsJson() {
        String controlParamsString = getString(PREFS_KEY_CONTROL_PARAMS);

        if (controlParamsString != null) {
            try {
                return new JSONObject(controlParamsString);
            } catch (JSONException e) {
            } catch (Throwable t) {
            }
        }

        return null;
    }


    /**
     * Save information that license verification has been tracked to shared preferences.
     */
    public synchronized void setLicenseVerificationTracked() {
        saveBoolean(PREFS_KEY_LVL_TRACKED, true);
    }

    /**
     * Get information if license verification has been tracked from shared preferences. If no info, default to false.
     *
     * @return boolean indicating whether license verification has been tracked or not
     */
    public synchronized boolean getLicenseVerificationTracked() {
        return getBoolean(PREFS_KEY_LVL_TRACKED, false);
    }

    public synchronized void saveThirdPartySharingResult(final AdjustThirdPartySharingResult thirdPartySharingResult) {
        try {
            saveString(PREFS_KEY_TPS_RESULT_SETTINGS, thirdPartySharingResult.getThirdPartySharingSettingsJson());
        } catch (Throwable t) {
        }
    }

    public synchronized AdjustThirdPartySharingResult getThirdPartySharingResult() {
        String thirdPartySharingSettingsJson = getString(PREFS_KEY_TPS_RESULT_SETTINGS);

        if (TextUtils.isEmpty(thirdPartySharingSettingsJson)) {
            return null;
        }

        return new AdjustThirdPartySharingResult(thirdPartySharingSettingsJson);
    }

    /**
     * Remove all key-value pairs from shared preferences.
     */
    public synchronized void clear() {
        if (sharedPreferencesEditor != null) {
            sharedPreferencesEditor.clear().apply();
        }
    }

    /**
     * Write a string value to shared preferences.
     *
     * @param key   Key to be written to shared preferences
     * @param value Value to be written to shared preferences
     */
    private synchronized void saveString(final String key, final String value) {
        if (sharedPreferencesEditor != null) {
            sharedPreferencesEditor.putString(key, value).apply();
        }
    }

    /**
     * Write a boolean value to shared preferences.
     *
     * @param key   Key to be written to shared preferences
     * @param value Value to be written to shared preferences
     */
    private synchronized void saveBoolean(final String key, final boolean value) {
        if (sharedPreferencesEditor != null) {
            sharedPreferencesEditor.putBoolean(key, value).apply();
        }
    }

    /**
     * Write a long value to shared preferences.
     *
     * @param key   Key to be written to shared preferences
     * @param value Value to be written to shared preferences
     */
    private synchronized void saveLong(final String key, final long value) {
        if (sharedPreferencesEditor != null) {
            sharedPreferencesEditor.putLong(key, value).apply();
        }
    }

    /**
     * Write a integer value to shared preferences.
     *
     * @param key   Key to be written to shared preferences
     * @param value Value to be written to shared preferences
     */
    private synchronized void saveInteger(final String key, final int value) {
        if (sharedPreferencesEditor != null) {
            sharedPreferencesEditor.putInt(key, value).apply();
        }
    }

    /**
     * Get a string value from shared preferences.
     *
     * @param key Key for which string value should be retrieved
     * @return String value for given key saved in shared preferences (null if not found)
     */
    private synchronized String getString(final String key) {
        if (sharedPreferences != null) {
            try {
                return sharedPreferences.getString(key, null);
            } catch (ClassCastException e) {
                return null;
            } catch (Throwable t) {
                if (key.equals(PREFS_KEY_RAW_REFERRERS)) {
                    remove(PREFS_KEY_RAW_REFERRERS);
                }
                return null;
            }
        } else {
            return null;
        }
    }

    /**
     * Get a boolean value from shared preferences.
     *
     * @param key          Key for which boolean value should be retrieved
     * @param defaultValue Default value to be returned if nothing found in shared preferences
     * @return Boolean value for given key saved in shared preferences
     */
    private synchronized boolean getBoolean(final String key, final boolean defaultValue) {
        if (sharedPreferences != null) {
            try {
                return sharedPreferences.getBoolean(key, defaultValue);
            } catch (ClassCastException e) {
                return defaultValue;
            }
        } else {
            return defaultValue;
        }
    }

    /**
     * Get a long value from shared preferences.
     *
     * @param key          Key for which long value should be retrieved
     * @param defaultValue Default value to be returned if nothing found in shared preferences
     * @return Long value for given key saved in shared preferences
     */
    private synchronized long getLong(final String key, final long defaultValue) {
        if (sharedPreferences != null) {
            try {
                return sharedPreferences.getLong(key, defaultValue);
            } catch (ClassCastException e) {
                return defaultValue;
            }
        } else {
            return defaultValue;
        }
    }

    /**
     * Remove a value saved with given key from shared preferences.
     *
     * @param key Key to be removed
     */
    private synchronized void remove(final String key) {
        if (sharedPreferencesEditor != null) {
            sharedPreferencesEditor.remove(key).apply();
        }
    }
}
