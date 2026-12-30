package org.ibsoft.updates;

import org.json.JSONObject;
import org.json.JSONException;
import java.util.Set;

/** Public store metadata, never a remotely supplied URL or executable content. */
public final class Release {
    public final String id, packageId, versionName, fingerprint;
    public final long versionCode;
    public final int minAndroid;
    public Release(JSONObject data) throws JSONException {
        id = data.getString("id");
        packageId = data.getString("package_id");
        versionName = data.getString("version_name");
        fingerprint = data.getString("signing_fingerprint");
        versionCode = data.getLong("version_code");
        minAndroid = data.getInt("min_android");
        if (!id.matches("[0-9a-f]{64}") || !fingerprint.matches("[0-9a-f]{64}")
                || versionCode < 1 || minAndroid < 1 || versionName.length() > 128
                || !packageId.matches("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")) {
            throw new JSONException("Invalid release metadata");
        }
    }
    public String status(String installedPackage, long installedVersion, int sdk, Set<String> signers) {
        if (!packageId.equals(installedPackage)) return "invalid";
        if (versionCode <= installedVersion) return "current";
        if (minAndroid > sdk) return "android";
        if (!signers.contains(fingerprint)) return "signature";
        return "available";
    }
}
