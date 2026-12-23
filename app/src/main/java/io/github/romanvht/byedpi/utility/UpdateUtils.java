package io.github.romanvht.byedpi.utility;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.FileProvider;
import io.github.romanvht.byedpi.BuildConfig;
import io.github.romanvht.byedpi.R;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.io.ByteStreamsKt;
import kotlin.io.CloseableKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: compiled from: UpdateUtils.kt */
/* JADX INFO: loaded from: classes5.dex */
public final class UpdateUtils {
    private static final String API_URL = "https://api.github.com/repos/alievkirill307-bot/HushPaw/releases/latest";
    private static final String REPO = "alievkirill307-bot/HushPaw";
    public static final UpdateUtils INSTANCE = new UpdateUtils();
    private static final Handler main = new Handler(Looper.getMainLooper());

    private UpdateUtils() {
    }

    /* JADX INFO: compiled from: UpdateUtils.kt */
    public static final /* data */ class Release {
        private final String apkUrl;
        private final String notes;
        private final String tag;

        public static /* synthetic */ Release copy$default(Release release, String str, String str2, String str3, int i, Object obj) {
            if ((i & 1) != 0) {
                str = release.tag;
            }
            if ((i & 2) != 0) {
                str2 = release.apkUrl;
            }
            if ((i & 4) != 0) {
                str3 = release.notes;
            }
            return release.copy(str, str2, str3);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getTag() {
            return this.tag;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String getApkUrl() {
            return this.apkUrl;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final String getNotes() {
            return this.notes;
        }

        public final Release copy(String tag, String apkUrl, String notes) {
            Intrinsics.checkNotNullParameter(tag, "tag");
            Intrinsics.checkNotNullParameter(apkUrl, "apkUrl");
            Intrinsics.checkNotNullParameter(notes, "notes");
            return new Release(tag, apkUrl, notes);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Release)) {
                return false;
            }
            Release release = (Release) other;
            return Intrinsics.areEqual(this.tag, release.tag) && Intrinsics.areEqual(this.apkUrl, release.apkUrl) && Intrinsics.areEqual(this.notes, release.notes);
        }

        public int hashCode() {
            return (((this.tag.hashCode() * 31) + this.apkUrl.hashCode()) * 31) + this.notes.hashCode();
        }

        public String toString() {
            return "Release(tag=" + this.tag + ", apkUrl=" + this.apkUrl + ", notes=" + this.notes + ')';
        }

        public Release(String tag, String apkUrl, String notes) {
            Intrinsics.checkNotNullParameter(tag, "tag");
            Intrinsics.checkNotNullParameter(apkUrl, "apkUrl");
            Intrinsics.checkNotNullParameter(notes, "notes");
            this.tag = tag;
            this.apkUrl = apkUrl;
            this.notes = notes;
        }

    }

    public final void checkForUpdates(Context context, final Function2<? super Release, ? super String, Unit> callback) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(callback, "callback");
        final Context appContext = context.getApplicationContext();
        new Thread(new Runnable() { // from class: io.github.romanvht.byedpi.utility.UpdateUtils$$ExternalSyntheticLambda9
            @Override // java.lang.Runnable
            public final void run() {
                UpdateUtils.checkForUpdates$lambda$4(callback, appContext);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void checkForUpdates$lambda$4(final Function2 $callback, final Context $appContext) {
        try {
            final Release release = INSTANCE.fetchLatestRelease();
            if (release == null) {
                main.post(new Runnable() { // from class: io.github.romanvht.byedpi.utility.UpdateUtils$$ExternalSyntheticLambda3
                    @Override // java.lang.Runnable
                    public final void run() {
                        UpdateUtils.checkForUpdates$lambda$4$lambda$0($callback, $appContext);
                    }
                });
            } else if (!INSTANCE.isNewer(release.getTag(), BuildConfig.VERSION_NAME)) {
                main.post(new Runnable() { // from class: io.github.romanvht.byedpi.utility.UpdateUtils$$ExternalSyntheticLambda4
                    @Override // java.lang.Runnable
                    public final void run() {
                        UpdateUtils.checkForUpdates$lambda$4$lambda$1($callback, $appContext);
                    }
                });
            } else {
                main.post(new Runnable() { // from class: io.github.romanvht.byedpi.utility.UpdateUtils$$ExternalSyntheticLambda5
                    @Override // java.lang.Runnable
                    public final void run() {
                        $callback.invoke(release, null);
                    }
                });
            }
        } catch (Exception e) {
            main.post(new Runnable() { // from class: io.github.romanvht.byedpi.utility.UpdateUtils$$ExternalSyntheticLambda6
                @Override // java.lang.Runnable
                public final void run() {
                    UpdateUtils.checkForUpdates$lambda$4$lambda$3($callback, $appContext);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void checkForUpdates$lambda$4$lambda$0(Function2 $callback, Context $appContext) {
        $callback.invoke(null, $appContext.getString(R.string.update_check_failed));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void checkForUpdates$lambda$4$lambda$1(Function2 $callback, Context $appContext) {
        $callback.invoke(null, $appContext.getString(R.string.update_latest));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void checkForUpdates$lambda$4$lambda$3(Function2 $callback, Context $appContext) {
        $callback.invoke(null, $appContext.getString(R.string.update_check_failed));
    }

    private final Release fetchLatestRelease() {
        HttpURLConnection connection = null;
        try {
            URLConnection uRLConnectionOpenConnection = new URL(API_URL).openConnection();
            Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
            connection = (HttpURLConnection) uRLConnectionOpenConnection;
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);
            connection.setRequestProperty("Accept", "application/vnd.github+json");
            connection.setRequestProperty("User-Agent", "HushPaw-Android");
            int responseCode = connection.getResponseCode();
            if (responseCode < 200 || responseCode >= 300) {
                throw new IOException("HTTP " + connection.getResponseCode());
            }
            InputStream inputStream = connection.getInputStream();
            Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
            Reader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
            BufferedReader bufferedReader2 = inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192);
            String body;
            try {
                body = TextStreamsKt.readText(bufferedReader2);
            } finally {
                CloseableKt.closeFinally(bufferedReader2, null);
            }
            JSONObject json = new JSONObject(body);
            String strOptString = json.optString("tag_name");
            if (StringsKt.isBlank(strOptString)) {
                strOptString = json.optString("name");
            }
            String tag = strOptString;
            String notes = json.optString("body");
            JSONArray assets = json.optJSONArray("assets");
            if (assets == null) {
                return null;
            }
            String apkUrl = null;
            String universalUrl = null;
            int length = assets.length();
            for (int i = 0; i < length; i++) {
                JSONObject asset = assets.optJSONObject(i);
                if (asset == null) {
                    continue;
                }
                String name = asset.optString("name");
                Intrinsics.checkNotNull(name);
                if (StringsKt.endsWith(name, ".apk", false)) {
                    String url = asset.optString("browser_download_url");
                    Intrinsics.checkNotNull(url);
                    if (StringsKt.isBlank(url)) {
                        continue;
                    }
                    if (apkUrl == null) {
                        apkUrl = url;
                    }
                    if (StringsKt.contains((CharSequence) name, (CharSequence) "universal", true)) {
                        universalUrl = url;
                    }
                }
            }
            String chosen;
            if (universalUrl != null) {
                chosen = universalUrl;
            } else {
                if (apkUrl == null) {
                    return null;
                }
                chosen = apkUrl;
            }
            Intrinsics.checkNotNull(tag);
            if (StringsKt.isBlank(tag)) {
                return null;
            }
            Intrinsics.checkNotNull(notes);
            return new Release(tag, chosen, notes);
        } catch (Throwable th) {
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private final boolean isNewer(String latest, String current) {
        List<Integer> version = parseVersion(latest);
        List<Integer> version2 = parseVersion(current);
        if (version.isEmpty() || version2.isEmpty()) {
            return !Intrinsics.areEqual(StringsKt.removePrefix(StringsKt.trim((CharSequence) latest).toString(), (CharSequence) "v"), StringsKt.removePrefix(StringsKt.trim((CharSequence) current).toString(), (CharSequence) "v"));
        }
        int i = 0;
        int iMax = Math.max(version.size(), version2.size());
        while (i < iMax) {
            int l = (i >= 0 && i < version.size()) ? version.get(i) : 0;
            int c = (i >= 0 && i < version2.size()) ? version2.get(i) : 0;
            if (l != c) {
                return l > c;
            }
            i++;
        }
        return false;
    }

    private final List<Integer> parseVersion(String version) {
        String clean = StringsKt.removePrefix(StringsKt.removePrefix(StringsKt.trim((CharSequence) version).toString(), (CharSequence) "v"), (CharSequence) "V");
        MatchResult match = new Regex("(\\d+)(?:\\.(\\d+))?(?:\\.(\\d+))?").find(clean, 0);
        if (match == null) {
            return CollectionsKt.emptyList();
        }
        List nums = new ArrayList();
        for (int i = 1; i < 4; i++) {
            String str = (String) CollectionsKt.getOrNull(match.getGroupValues(), i);
            if (str == null) {
                str = "";
            }
            String str2 = str;
            if (str2.length() == 0) {
                str2 = "0";
            }
            Integer intOrNull = StringsKt.toIntOrNull(str2);
            int value = intOrNull != null ? intOrNull.intValue() : 0;
            nums.add(Integer.valueOf(value));
        }
        return nums;
    }

    public final void downloadAndInstall(Context context, final Release release) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(release, "release");
        final Context appContext = context.getApplicationContext();
        if (Build.VERSION.SDK_INT >= 26 && !appContext.getPackageManager().canRequestPackageInstalls()) {
            main.post(new Runnable() { // from class: io.github.romanvht.byedpi.utility.UpdateUtils$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    UpdateUtils.downloadAndInstall$lambda$11(appContext);
                }
            });
        } else {
            main.post(new Runnable() { // from class: io.github.romanvht.byedpi.utility.UpdateUtils$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    UpdateUtils.downloadAndInstall$lambda$12(appContext);
                }
            });
            new Thread(new Runnable() { // from class: io.github.romanvht.byedpi.utility.UpdateUtils$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    UpdateUtils.downloadAndInstall$lambda$18(appContext, release);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void downloadAndInstall$lambda$11(Context $appContext) {
        Toast.makeText($appContext, R.string.update_install_permission, 1).show();
        Intent intent = new Intent("android.settings.MANAGE_UNKNOWN_APP_SOURCES", Uri.parse("package:" + $appContext.getPackageName())).addFlags(268435456);
        Intrinsics.checkNotNullExpressionValue(intent, "addFlags(...)");
        try {
            $appContext.startActivity(intent);
        } catch (Exception e) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void downloadAndInstall$lambda$12(Context $appContext) {
        Toast.makeText($appContext, R.string.update_downloading, 1).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void downloadAndInstall$lambda$18(final Context $appContext, Release $release) {
        try {
            File dir = new File($appContext.getCacheDir(), "updates");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            final File outFile = new File(dir, "HushPaw-update.apk");
            if (outFile.exists()) {
                outFile.delete();
            }
            URLConnection uRLConnectionOpenConnection = new URL($release.getApkUrl()).openConnection();
            Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
            HttpURLConnection connection = (HttpURLConnection) uRLConnectionOpenConnection;
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(120000);
            boolean z = true;
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("User-Agent", "HushPaw-Android");
            try {
                int responseCode = connection.getResponseCode();
                if (200 > responseCode || responseCode >= 300) {
                    z = false;
                }
                if (!z) {
                    throw new IOException("HTTP " + connection.getResponseCode());
                }
                InputStream inputStream = connection.getInputStream();
                try {
                    InputStream inputStream2 = inputStream;
                    FileOutputStream fileOutputStream = new FileOutputStream(outFile);
                    try {
                        Intrinsics.checkNotNull(inputStream2);
                        ByteStreamsKt.copyTo(inputStream2, fileOutputStream, 8192);
                        CloseableKt.closeFinally(fileOutputStream, null);
                        CloseableKt.closeFinally(inputStream, null);
                        connection.disconnect();
                        main.post(new Runnable() { // from class: io.github.romanvht.byedpi.utility.UpdateUtils$$ExternalSyntheticLambda7
                            @Override // java.lang.Runnable
                            public final void run() {
                                UpdateUtils.downloadAndInstall$lambda$18$lambda$16($appContext, outFile);
                            }
                        });
                    } catch (Throwable th) {
                        try {
                            throw th;
                        } catch (Throwable th2) {
                            CloseableKt.closeFinally(fileOutputStream, th);
                            throw th2;
                        }
                    }
                } catch (Throwable th3) {
                    try {
                        throw th3;
                    } catch (Throwable th4) {
                        CloseableKt.closeFinally(inputStream, th3);
                        throw th4;
                    }
                }
            } catch (Throwable th5) {
                connection.disconnect();
                throw th5;
            }
        } catch (Exception e) {
            main.post(new Runnable() { // from class: io.github.romanvht.byedpi.utility.UpdateUtils$$ExternalSyntheticLambda8
                @Override // java.lang.Runnable
                public final void run() {
                    UpdateUtils.downloadAndInstall$lambda$18$lambda$17($appContext);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void downloadAndInstall$lambda$18$lambda$16(Context $appContext, File $outFile) {
        UpdateUtils updateUtils = INSTANCE;
        Intrinsics.checkNotNull($appContext);
        updateUtils.installApk($appContext, $outFile);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void downloadAndInstall$lambda$18$lambda$17(Context $appContext) {
        Toast.makeText($appContext, R.string.update_download_failed, 1).show();
    }

    private final void installApk(Context context, File file) {
        try {
            Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", file);
            Intent intent = new Intent("android.intent.action.VIEW").setDataAndType(uri, "application/vnd.android.package-archive").addFlags(268435457);
            Intrinsics.checkNotNullExpressionValue(intent, "addFlags(...)");
            context.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(context, R.string.update_download_failed, 1).show();
        }
    }
}
