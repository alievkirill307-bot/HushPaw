package io.github.romanvht.byedpi.tgproxy;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import io.github.romanvht.byedpi.services.EngineProtocol;
import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TgProxyConfig.kt */
/* JADX INFO: loaded from: classes8.dex */
public final /* data */ class TgProxyConfig {

    @SerializedName("buffer_kb")
    private final int bufferKb;

    @SerializedName("cfproxy_domains")
    private final List<String> cfproxyDomains;

    @SerializedName("cfproxy_worker_domains")
    private final List<String> cfproxyWorkerDomains;

    @SerializedName("fake_tls_domain")
    private final String fakeTlsDomain;

    @SerializedName("force_test_dc")
    private final boolean forceTestDc;
    private final String host;

    @SerializedName("no_cfproxy")
    private final boolean noCfproxy;

    @SerializedName("no_h2")
    private final boolean noH2;

    @SerializedName("no_secure")
    private final boolean noSecure;

    @SerializedName("pool_size")
    private final int poolSize;
    private final int port;
    private final transient boolean routeViaByedpi;
    private final String secret;

    @SerializedName("upstream_socks")
    private final String upstreamSocks;
    private final boolean verbose;

    public TgProxyConfig() {
        this(null, 0, null, 0, 0, null, false, false, false, false, null, null, null, false, false, 32767, null);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String getHost() {
        return this.host;
    }

    /* JADX INFO: renamed from: component10, reason: from getter */
    public final boolean getForceTestDc() {
        return this.forceTestDc;
    }

    public final List<String> component11() {
        return this.cfproxyDomains;
    }

    public final List<String> component12() {
        return this.cfproxyWorkerDomains;
    }

    /* JADX INFO: renamed from: component13, reason: from getter */
    public final String getUpstreamSocks() {
        return this.upstreamSocks;
    }

    /* JADX INFO: renamed from: component14, reason: from getter */
    public final boolean getVerbose() {
        return this.verbose;
    }

    /* JADX INFO: renamed from: component15, reason: from getter */
    public final boolean getRouteViaByedpi() {
        return this.routeViaByedpi;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final int getPort() {
        return this.port;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final String getSecret() {
        return this.secret;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final int getBufferKb() {
        return this.bufferKb;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final int getPoolSize() {
        return this.poolSize;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final String getFakeTlsDomain() {
        return this.fakeTlsDomain;
    }

    /* JADX INFO: renamed from: component7, reason: from getter */
    public final boolean getNoCfproxy() {
        return this.noCfproxy;
    }

    /* JADX INFO: renamed from: component8, reason: from getter */
    public final boolean getNoH2() {
        return this.noH2;
    }

    /* JADX INFO: renamed from: component9, reason: from getter */
    public final boolean getNoSecure() {
        return this.noSecure;
    }

    public final TgProxyConfig copy(String host, int port, String secret, int bufferKb, int poolSize, String fakeTlsDomain, boolean noCfproxy, boolean noH2, boolean noSecure, boolean forceTestDc, List<String> cfproxyDomains, List<String> cfproxyWorkerDomains, String upstreamSocks, boolean verbose, boolean routeViaByedpi) {
        Intrinsics.checkNotNullParameter(host, "host");
        Intrinsics.checkNotNullParameter(secret, "secret");
        Intrinsics.checkNotNullParameter(fakeTlsDomain, "fakeTlsDomain");
        Intrinsics.checkNotNullParameter(cfproxyDomains, "cfproxyDomains");
        Intrinsics.checkNotNullParameter(cfproxyWorkerDomains, "cfproxyWorkerDomains");
        Intrinsics.checkNotNullParameter(upstreamSocks, "upstreamSocks");
        return new TgProxyConfig(host, port, secret, bufferKb, poolSize, fakeTlsDomain, noCfproxy, noH2, noSecure, forceTestDc, cfproxyDomains, cfproxyWorkerDomains, upstreamSocks, verbose, routeViaByedpi);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TgProxyConfig)) {
            return false;
        }
        TgProxyConfig tgProxyConfig = (TgProxyConfig) other;
        return Intrinsics.areEqual(this.host, tgProxyConfig.host) && this.port == tgProxyConfig.port && Intrinsics.areEqual(this.secret, tgProxyConfig.secret) && this.bufferKb == tgProxyConfig.bufferKb && this.poolSize == tgProxyConfig.poolSize && Intrinsics.areEqual(this.fakeTlsDomain, tgProxyConfig.fakeTlsDomain) && this.noCfproxy == tgProxyConfig.noCfproxy && this.noH2 == tgProxyConfig.noH2 && this.noSecure == tgProxyConfig.noSecure && this.forceTestDc == tgProxyConfig.forceTestDc && Intrinsics.areEqual(this.cfproxyDomains, tgProxyConfig.cfproxyDomains) && Intrinsics.areEqual(this.cfproxyWorkerDomains, tgProxyConfig.cfproxyWorkerDomains) && Intrinsics.areEqual(this.upstreamSocks, tgProxyConfig.upstreamSocks) && this.verbose == tgProxyConfig.verbose && this.routeViaByedpi == tgProxyConfig.routeViaByedpi;
    }

    public int hashCode() {
        return (((((((((((((((((((((((((((this.host.hashCode() * 31) + Integer.hashCode(this.port)) * 31) + this.secret.hashCode()) * 31) + Integer.hashCode(this.bufferKb)) * 31) + Integer.hashCode(this.poolSize)) * 31) + this.fakeTlsDomain.hashCode()) * 31) + Boolean.hashCode(this.noCfproxy)) * 31) + Boolean.hashCode(this.noH2)) * 31) + Boolean.hashCode(this.noSecure)) * 31) + Boolean.hashCode(this.forceTestDc)) * 31) + this.cfproxyDomains.hashCode()) * 31) + this.cfproxyWorkerDomains.hashCode()) * 31) + this.upstreamSocks.hashCode()) * 31) + Boolean.hashCode(this.verbose)) * 31) + Boolean.hashCode(this.routeViaByedpi);
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("TgProxyConfig(host=").append(this.host).append(", port=").append(this.port).append(", secret=").append(this.secret).append(", bufferKb=").append(this.bufferKb).append(", poolSize=").append(this.poolSize).append(", fakeTlsDomain=").append(this.fakeTlsDomain).append(", noCfproxy=").append(this.noCfproxy).append(", noH2=").append(this.noH2).append(", noSecure=").append(this.noSecure).append(", forceTestDc=").append(this.forceTestDc).append(", cfproxyDomains=").append(this.cfproxyDomains).append(", cfproxyWorkerDomains=");
        sb.append(this.cfproxyWorkerDomains).append(", upstreamSocks=").append(this.upstreamSocks).append(", verbose=").append(this.verbose).append(", routeViaByedpi=").append(this.routeViaByedpi).append(')');
        return sb.toString();
    }

    public TgProxyConfig(String host, int port, String secret, int bufferKb, int poolSize, String fakeTlsDomain, boolean noCfproxy, boolean noH2, boolean noSecure, boolean forceTestDc, List<String> cfproxyDomains, List<String> cfproxyWorkerDomains, String upstreamSocks, boolean verbose, boolean routeViaByedpi) {
        Intrinsics.checkNotNullParameter(host, "host");
        Intrinsics.checkNotNullParameter(secret, "secret");
        Intrinsics.checkNotNullParameter(fakeTlsDomain, "fakeTlsDomain");
        Intrinsics.checkNotNullParameter(cfproxyDomains, "cfproxyDomains");
        Intrinsics.checkNotNullParameter(cfproxyWorkerDomains, "cfproxyWorkerDomains");
        Intrinsics.checkNotNullParameter(upstreamSocks, "upstreamSocks");
        this.host = host;
        this.port = port;
        this.secret = secret;
        this.bufferKb = bufferKb;
        this.poolSize = poolSize;
        this.fakeTlsDomain = fakeTlsDomain;
        this.noCfproxy = noCfproxy;
        this.noH2 = noH2;
        this.noSecure = noSecure;
        this.forceTestDc = forceTestDc;
        this.cfproxyDomains = cfproxyDomains;
        this.cfproxyWorkerDomains = cfproxyWorkerDomains;
        this.upstreamSocks = upstreamSocks;
        this.verbose = verbose;
        this.routeViaByedpi = routeViaByedpi;
    }

    public /* synthetic */ TgProxyConfig(String str, int i, String str2, int i2, int i3, String str3, boolean z, boolean z2, boolean z3, boolean z4, List list, List list2, String str4, boolean z5, boolean z6, int i4, DefaultConstructorMarker defaultConstructorMarker) {
        this((i4 & 1) != 0 ? "127.0.0.1" : str, (i4 & 2) != 0 ? TgProxyPreferences.DEFAULT_PORT : i, (i4 & 4) != 0 ? "" : str2, (i4 & 8) != 0 ? 256 : i2, (i4 & 16) != 0 ? 4 : i3, (i4 & 32) != 0 ? "" : str3, (i4 & 64) != 0 ? false : z, (i4 & 128) != 0 ? false : z2, (i4 & 256) != 0 ? false : z3, (i4 & 512) != 0 ? false : z4, (i4 & 1024) != 0 ? CollectionsKt.emptyList() : list, (i4 & 2048) != 0 ? CollectionsKt.emptyList() : list2, (i4 & 4096) == 0 ? str4 : "", (i4 & 8192) == 0 ? z5 : false, (i4 & 16384) != 0 ? true : z6);
    }

    public final List<String> getCfproxyDomains() {
        return this.cfproxyDomains;
    }

    public final List<String> getCfproxyWorkerDomains() {
        return this.cfproxyWorkerDomains;
    }

}
