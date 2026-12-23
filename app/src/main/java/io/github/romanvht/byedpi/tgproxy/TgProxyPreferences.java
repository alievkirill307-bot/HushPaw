package io.github.romanvht.byedpi.tgproxy;

import android.text.TextUtils;
import android.content.Context;
import android.content.SharedPreferences;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.internal.view.SupportMenu;
import io.github.romanvht.byedpi.services.EngineProtocol;
import io.github.romanvht.byedpi.utility.PreferencesUtilsKt;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.UByte;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: TgProxyPreferences.kt */
/* JADX INFO: loaded from: classes8.dex */
public final class TgProxyPreferences {
    public static final int DEFAULT_BUFFER_KB = 256;
    public static final int DEFAULT_POOL_SIZE = 4;
    public static final int DEFAULT_PORT = 1443;
    public static final TgProxyPreferences INSTANCE = new TgProxyPreferences();
    private static final String KEY_AUTOSTART = "tgproxy_autostart";
    private static final String KEY_BUFFER_KB = "tgproxy_buffer_kb";
    private static final String KEY_CFPROXY = "tgproxy_cfproxy";
    private static final String KEY_CF_DOMAINS = "tgproxy_cf_domains";
    private static final String KEY_ENABLED = "tgproxy_enabled";
    private static final String KEY_FAKE_TLS = "tgproxy_fake_tls";
    private static final String KEY_FORCE_TEST_DC = "tgproxy_force_test_dc";
    private static final String KEY_H2 = "tgproxy_h2";
    private static final String KEY_NO_SECURE = "tgproxy_no_secure";
    private static final String KEY_POOL_SIZE = "tgproxy_pool_size";
    private static final String KEY_PORT = "tgproxy_port";
    private static final String KEY_ROUTE_BYEDPI = "tgproxy_route_byedpi";
    private static final String KEY_SECRET = "tgproxy_secret";
    private static final String KEY_UPSTREAM = "tgproxy_upstream";
    private static final String KEY_VERBOSE = "tgproxy_verbose";
    private static final String KEY_WORKER_DOMAINS = "tgproxy_worker_domains";

    private TgProxyPreferences() {
    }

    public final boolean isEnabled(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        return PreferencesUtilsKt.getPreferences(context).getBoolean(KEY_ENABLED, false);
    }

    public final void setEnabled(Context context, boolean enabled) {
        Intrinsics.checkNotNullParameter(context, "context");
        SharedPreferences.Editor editorEdit = PreferencesUtilsKt.getPreferences(context).edit();
        editorEdit.putBoolean(KEY_ENABLED, enabled);
        editorEdit.apply();
    }

    public final boolean isAutostart(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        return PreferencesUtilsKt.getPreferences(context).getBoolean(KEY_AUTOSTART, true);
    }

    public final void setAutostart(Context context, boolean enabled) {
        Intrinsics.checkNotNullParameter(context, "context");
        SharedPreferences.Editor editorEdit = PreferencesUtilsKt.getPreferences(context).edit();
        editorEdit.putBoolean(KEY_AUTOSTART, enabled);
        editorEdit.apply();
    }

    public final int port(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        return RangesKt.coerceIn(PreferencesUtilsKt.getPreferences(context).getInt(KEY_PORT, DEFAULT_PORT), 1, SupportMenu.USER_MASK);
    }

    public final String secret(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        SharedPreferences prefs = PreferencesUtilsKt.getPreferences(context);
        String existing = prefs.getString(KEY_SECRET, null);
        if (existing != null && isValidSecret(existing)) {
            return existing;
        }
        byte[] bArr = new byte[16];
        new SecureRandom().nextBytes(bArr);
        StringBuilder sbHex = new StringBuilder();
        for (byte b : bArr) {
            sbHex.append(String.format("%02x", Integer.valueOf(b & 255)));
        }
        String generated = sbHex.toString();
        SharedPreferences.Editor editorEdit = prefs.edit();
        editorEdit.putString(KEY_SECRET, generated);
        editorEdit.apply();
        return generated;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final CharSequence secret$lambda$3(byte it) {
        String str = String.format("%02x", Arrays.copyOf(new Object[]{Integer.valueOf(it & UByte.MAX_VALUE)}, 1));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return str;
    }

    public final String fakeTlsDomain(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        String string = PreferencesUtilsKt.getPreferences(context).getString(KEY_FAKE_TLS, "");
        return StringsKt.trim((CharSequence) (string != null ? string : "")).toString();
    }

    public final boolean routeViaByedpi(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        return PreferencesUtilsKt.getPreferences(context).getBoolean(KEY_ROUTE_BYEDPI, true);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:17:0x0050  */
    /* JADX WARN: Code duplicated, block: B:18:0x0053  */
    public final String byedpiSocksAddress(Context context) {
        String host;
        Intrinsics.checkNotNullParameter(context, "context");
        Pair<String, String> proxyIpAndPort = PreferencesUtilsKt.getProxyIpAndPort(PreferencesUtilsKt.getPreferences(context));
        String ip = proxyIpAndPort.component1();
        String port = proxyIpAndPort.component2();
        switch (StringsKt.trim((CharSequence) ip).toString()) {
            case "":
            case "::":
            case "[::]":
            case "0.0.0.0":
                host = "127.0.0.1";
                break;
            default:
                host = StringsKt.trim((CharSequence) ip).toString();
                break;
        }
        return host + ':' + port;
    }

    public final TgProxyConfig load(Context context) {
        String string;
        Intrinsics.checkNotNullParameter(context, "context");
        SharedPreferences prefs = PreferencesUtilsKt.getPreferences(context);
        boolean route = routeViaByedpi(context);
        if (!route) {
            String string2 = prefs.getString(KEY_UPSTREAM, "");
            if (string2 == null) {
                string2 = "";
            }
            string = StringsKt.trim((CharSequence) string2).toString();
        } else {
            string = byedpiSocksAddress(context);
        }
        String upstream = string;
        return new TgProxyConfig("127.0.0.1", port(context), secret(context), RangesKt.coerceIn(prefs.getInt(KEY_BUFFER_KB, 256), 4, 8192), RangesKt.coerceIn(prefs.getInt(KEY_POOL_SIZE, 4), 0, 64), fakeTlsDomain(context), !prefs.getBoolean(KEY_CFPROXY, true), !prefs.getBoolean(KEY_H2, true), prefs.getBoolean(KEY_NO_SECURE, false), prefs.getBoolean(KEY_FORCE_TEST_DC, false), parseDomains(prefs.getString(KEY_CF_DOMAINS, "")), parseDomains(prefs.getString(KEY_WORKER_DOMAINS, "")), upstream, prefs.getBoolean(KEY_VERBOSE, false), false, 16384, null);
    }

    public final void save(Context context, TgProxyConfig config) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(config, "config");
        SharedPreferences.Editor editorEdit = PreferencesUtilsKt.getPreferences(context).edit();
        editorEdit.putInt(KEY_PORT, RangesKt.coerceIn(config.getPort(), 1, SupportMenu.USER_MASK));
        editorEdit.putString(KEY_FAKE_TLS, StringsKt.trim((CharSequence) config.getFakeTlsDomain()).toString());
        editorEdit.putBoolean(KEY_ROUTE_BYEDPI, config.getRouteViaByedpi());
        editorEdit.putBoolean(KEY_CFPROXY, !config.getNoCfproxy());
        editorEdit.putBoolean(KEY_H2, !config.getNoH2());
        editorEdit.putBoolean(KEY_NO_SECURE, config.getNoSecure());
        editorEdit.putBoolean(KEY_FORCE_TEST_DC, config.getForceTestDc());
        editorEdit.putBoolean(KEY_VERBOSE, config.getVerbose());
        editorEdit.putInt(KEY_POOL_SIZE, RangesKt.coerceIn(config.getPoolSize(), 0, 64));
        editorEdit.putInt(KEY_BUFFER_KB, RangesKt.coerceIn(config.getBufferKb(), 4, 8192));
        editorEdit.putString(KEY_CF_DOMAINS, TextUtils.join(", ", config.getCfproxyDomains()));
        editorEdit.putString(KEY_WORKER_DOMAINS, TextUtils.join(", ", config.getCfproxyWorkerDomains()));
        if (!config.getRouteViaByedpi()) {
            editorEdit.putString(KEY_UPSTREAM, StringsKt.trim((CharSequence) config.getUpstreamSocks()).toString());
        }
        editorEdit.apply();
    }

    public final Pair<String, String> buildLinks(Context context) {
        String ee;
        Intrinsics.checkNotNullParameter(context, "context");
        int port = port(context);
        String secret = secret(context);
        String base = "tg://proxy?server=127.0.0.1&port=" + port + "&secret=";
        String dd = base + "dd" + secret;
        String domain = fakeTlsDomain(context);
        if (domain.length() > 0) {
            StringBuilder sbAppend = new StringBuilder().append(base).append("ee").append(secret);
            byte[] bytes = domain.getBytes(Charsets.US_ASCII);
            Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
            ee = sbAppend.append(toHex(bytes)).toString();
        } else {
            ee = "";
        }
        return TuplesKt.to(dd, ee);
    }

    public final List<String> parseDomains(String raw) {
        List<String> iterableSplit$default = java.util.Arrays.asList((raw == null ? "" : raw).split("[,; \\n\\r\\t]+"));
        Collection arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterableSplit$default, 10));
        Iterator it = iterableSplit$default.iterator();
        while (it.hasNext()) {
            arrayList.add(StringsKt.trim((CharSequence) it.next()).toString());
        }
        Collection arrayList2 = new ArrayList();
        for (Object obj : (List) arrayList) {
            if (((String) obj).length() > 0) {
                arrayList2.add(obj);
            }
        }
        return CollectionsKt.distinct((List) arrayList2);
    }

    /* JADX WARN: Code duplicated, block: B:30:0x0045  */
    /* JADX WARN: Code duplicated, block: B:36:0x0050  */
    /* JADX WARN: Code duplicated, block: B:41:? A[RETURN, SYNTHETIC] */
    private final boolean isValidSecret(String value) {
        boolean z;
        char c;
        if (value.length() != 32) {
            return false;
        }
        String str = value;
        for (int i = 0; i < str.length(); i++) {
            char cCharAt = str.charAt(i);
            if ('0' <= cCharAt && cCharAt < ':') {
                c = 1;
            } else if ('a' <= cCharAt && cCharAt < 'g') {
                c = 1;
            } else if ('A' <= cCharAt && cCharAt < 'G') {
                c = 1;
            } else {
                c = 0;
            }
            if (c == 0) {
                z = false;
                if (z) {
                    return true;
                }
                return false;
            }
        }
        z = true;
        if (z) {
            return true;
        }
        return false;
    }

    private final String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", Integer.valueOf(b & 255)));
        }
        return sb.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final CharSequence toHex$lambda$9(byte it) {
        String str = String.format("%02x", Arrays.copyOf(new Object[]{Integer.valueOf(it & UByte.MAX_VALUE)}, 1));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return str;
    }
}
