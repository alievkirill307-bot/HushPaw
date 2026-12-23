package io.github.romanvht.byedpi.tgproxy;

import android.content.Context;
import android.util.Log;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.FrameMetricsAggregator;
import androidx.core.app.NotificationCompat;
import com.chaquo.python.PyObject;
import com.chaquo.python.Python;
import com.chaquo.python.android.AndroidPlatform;
import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import io.github.romanvht.byedpi.activities.FileActivity;
import io.github.romanvht.byedpi.data.ActionsKt;
import io.github.romanvht.byedpi.services.EngineProtocol;
import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TgProxyRuntime.kt */
/* JADX INFO: loaded from: classes8.dex */
public final class TgProxyRuntime {
    private static final String TAG = "TgProxyRuntime";
    private static volatile Context appContext;
    public static final TgProxyRuntime INSTANCE = new TgProxyRuntime();
    private static final Gson gson = new Gson();

    private TgProxyRuntime() {
    }

    public final void init(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        appContext = context.getApplicationContext();
    }

    /* JADX INFO: compiled from: TgProxyRuntime.kt */
    public static final /* data */ class Result {
        private final String error;
        private final boolean ok;

        public static /* synthetic */ Result copy$default(Result result, boolean z, String str, int i, Object obj) {
            if ((i & 1) != 0) {
                z = result.ok;
            }
            if ((i & 2) != 0) {
                str = result.error;
            }
            return result.copy(z, str);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final boolean getOk() {
            return this.ok;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String getError() {
            return this.error;
        }

        public final Result copy(boolean ok, String error) {
            return new Result(ok, error);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Result)) {
                return false;
            }
            Result result = (Result) other;
            return this.ok == result.ok && Intrinsics.areEqual(this.error, result.error);
        }

        public int hashCode() {
            return (Boolean.hashCode(this.ok) * 31) + (this.error == null ? 0 : this.error.hashCode());
        }

        public String toString() {
            return "Result(ok=" + this.ok + ", error=" + this.error + ')';
        }

        public Result(boolean ok, String error) {
            this.ok = ok;
            this.error = error;
        }

        public /* synthetic */ Result(boolean z, String str, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this(z, (i & 2) != 0 ? null : str);
        }

    }

    /* JADX INFO: compiled from: TgProxyRuntime.kt */
    public static final /* data */ class State {

        @SerializedName("dd_link")
        private final String ddLink;

        @SerializedName("ee_link")
        private final String eeLink;
        private final String error;
        private final String host;
        private final int port;
        private final boolean running;
        private final String secret;
        private final String state;
        private final long uptime;

        public State() {
            this(null, false, 0, null, null, null, null, null, 0L, FrameMetricsAggregator.EVERY_DURATION, null);
        }

        public static /* synthetic */ State copy$default(State state, String str, boolean z, int i, String str2, String str3, String str4, String str5, String str6, long j, int i2, Object obj) {
            if ((i2 & 1) != 0) {
                str = state.state;
            }
            if ((i2 & 2) != 0) {
                z = state.running;
            }
            if ((i2 & 4) != 0) {
                i = state.port;
            }
            if ((i2 & 8) != 0) {
                str2 = state.host;
            }
            if ((i2 & 16) != 0) {
                str3 = state.secret;
            }
            if ((i2 & 32) != 0) {
                str4 = state.ddLink;
            }
            if ((i2 & 64) != 0) {
                str5 = state.eeLink;
            }
            if ((i2 & 128) != 0) {
                str6 = state.error;
            }
            if ((i2 & 256) != 0) {
                j = state.uptime;
            }
            long j2 = j;
            String str7 = str5;
            String str8 = str6;
            String str9 = str3;
            String str10 = str4;
            return state.copy(str, z, i, str2, str9, str10, str7, str8, j2);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getState() {
            return this.state;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final boolean getRunning() {
            return this.running;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final int getPort() {
            return this.port;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final String getHost() {
            return this.host;
        }

        /* JADX INFO: renamed from: component5, reason: from getter */
        public final String getSecret() {
            return this.secret;
        }

        /* JADX INFO: renamed from: component6, reason: from getter */
        public final String getDdLink() {
            return this.ddLink;
        }

        /* JADX INFO: renamed from: component7, reason: from getter */
        public final String getEeLink() {
            return this.eeLink;
        }

        /* JADX INFO: renamed from: component8, reason: from getter */
        public final String getError() {
            return this.error;
        }

        /* JADX INFO: renamed from: component9, reason: from getter */
        public final long getUptime() {
            return this.uptime;
        }

        public final State copy(String state, boolean running, int port, String host, String secret, String ddLink, String eeLink, String error, long uptime) {
            Intrinsics.checkNotNullParameter(state, "state");
            Intrinsics.checkNotNullParameter(host, "host");
            Intrinsics.checkNotNullParameter(secret, "secret");
            Intrinsics.checkNotNullParameter(ddLink, "ddLink");
            Intrinsics.checkNotNullParameter(eeLink, "eeLink");
            return new State(state, running, port, host, secret, ddLink, eeLink, error, uptime);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof State)) {
                return false;
            }
            State state = (State) other;
            return Intrinsics.areEqual(this.state, state.state) && this.running == state.running && this.port == state.port && Intrinsics.areEqual(this.host, state.host) && Intrinsics.areEqual(this.secret, state.secret) && Intrinsics.areEqual(this.ddLink, state.ddLink) && Intrinsics.areEqual(this.eeLink, state.eeLink) && Intrinsics.areEqual(this.error, state.error) && this.uptime == state.uptime;
        }

        public int hashCode() {
            return (((((((((((((((this.state.hashCode() * 31) + Boolean.hashCode(this.running)) * 31) + Integer.hashCode(this.port)) * 31) + this.host.hashCode()) * 31) + this.secret.hashCode()) * 31) + this.ddLink.hashCode()) * 31) + this.eeLink.hashCode()) * 31) + (this.error == null ? 0 : this.error.hashCode())) * 31) + Long.hashCode(this.uptime);
        }

        public String toString() {
            return "State(state=" + this.state + ", running=" + this.running + ", port=" + this.port + ", host=" + this.host + ", secret=" + this.secret + ", ddLink=" + this.ddLink + ", eeLink=" + this.eeLink + ", error=" + this.error + ", uptime=" + this.uptime + ')';
        }

        public State(String state, boolean running, int port, String host, String secret, String ddLink, String eeLink, String error, long uptime) {
            Intrinsics.checkNotNullParameter(state, "state");
            Intrinsics.checkNotNullParameter(host, "host");
            Intrinsics.checkNotNullParameter(secret, "secret");
            Intrinsics.checkNotNullParameter(ddLink, "ddLink");
            Intrinsics.checkNotNullParameter(eeLink, "eeLink");
            this.state = state;
            this.running = running;
            this.port = port;
            this.host = host;
            this.secret = secret;
            this.ddLink = ddLink;
            this.eeLink = eeLink;
            this.error = error;
            this.uptime = uptime;
        }

        public /* synthetic */ State(String str, boolean z, int i, String str2, String str3, String str4, String str5, String str6, long j, int i2, DefaultConstructorMarker defaultConstructorMarker) {
            this((i2 & 1) != 0 ? TgProxyBridge.STATE_STOPPED : str, (i2 & 2) != 0 ? false : z, (i2 & 4) != 0 ? TgProxyPreferences.DEFAULT_PORT : i, (i2 & 8) != 0 ? "127.0.0.1" : str2, (i2 & 16) != 0 ? "" : str3, (i2 & 32) != 0 ? "" : str4, (i2 & 64) != 0 ? "" : str5, (i2 & 128) != 0 ? null : str6, (i2 & 256) != 0 ? 0L : j);
        }

    }

    /* JADX INFO: compiled from: TgProxyRuntime.kt */
    public static final /* data */ class Stats {

        @SerializedName("bytes_down")
        private final long bytesDown;

        @SerializedName("bytes_up")
        private final long bytesUp;

        @SerializedName("connections_active")
        private final long connectionsActive;

        @SerializedName("connections_bad")
        private final long connectionsBad;

        @SerializedName("connections_cfproxy")
        private final long connectionsCfproxy;

        @SerializedName("connections_h2")
        private final long connectionsH2;

        @SerializedName("connections_tcp_fallback")
        private final long connectionsTcpFallback;

        @SerializedName("connections_total")
        private final long connectionsTotal;

        @SerializedName("connections_ws")
        private final long connectionsWs;
        private final long uptime;

        public Stats() {
            this(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 1023, null);
        }

        public static /* synthetic */ Stats copy$default(Stats stats, long j, long j2, long j3, long j4, long j5, long j6, long j7, long j8, long j9, long j10, int i, Object obj) {
            long j11;
            long j12;
            long j13 = (i & 1) != 0 ? stats.connectionsTotal : j;
            long j14 = (i & 2) != 0 ? stats.connectionsActive : j2;
            long j15 = (i & 4) != 0 ? stats.connectionsWs : j3;
            long j16 = (i & 8) != 0 ? stats.connectionsH2 : j4;
            long j17 = (i & 16) != 0 ? stats.connectionsTcpFallback : j5;
            long j18 = (i & 32) != 0 ? stats.connectionsCfproxy : j6;
            long j19 = (i & 64) != 0 ? stats.connectionsBad : j7;
            long j20 = j13;
            long j21 = (i & 128) != 0 ? stats.bytesUp : j8;
            long j22 = (i & 256) != 0 ? stats.bytesDown : j9;
            if ((i & 512) != 0) {
                j12 = j22;
                j11 = stats.uptime;
            } else {
                j11 = j10;
                j12 = j22;
            }
            return stats.copy(j20, j14, j15, j16, j17, j18, j19, j21, j12, j11);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final long getConnectionsTotal() {
            return this.connectionsTotal;
        }

        /* JADX INFO: renamed from: component10, reason: from getter */
        public final long getUptime() {
            return this.uptime;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final long getConnectionsActive() {
            return this.connectionsActive;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final long getConnectionsWs() {
            return this.connectionsWs;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final long getConnectionsH2() {
            return this.connectionsH2;
        }

        /* JADX INFO: renamed from: component5, reason: from getter */
        public final long getConnectionsTcpFallback() {
            return this.connectionsTcpFallback;
        }

        /* JADX INFO: renamed from: component6, reason: from getter */
        public final long getConnectionsCfproxy() {
            return this.connectionsCfproxy;
        }

        /* JADX INFO: renamed from: component7, reason: from getter */
        public final long getConnectionsBad() {
            return this.connectionsBad;
        }

        /* JADX INFO: renamed from: component8, reason: from getter */
        public final long getBytesUp() {
            return this.bytesUp;
        }

        /* JADX INFO: renamed from: component9, reason: from getter */
        public final long getBytesDown() {
            return this.bytesDown;
        }

        public final Stats copy(long connectionsTotal, long connectionsActive, long connectionsWs, long connectionsH2, long connectionsTcpFallback, long connectionsCfproxy, long connectionsBad, long bytesUp, long bytesDown, long uptime) {
            return new Stats(connectionsTotal, connectionsActive, connectionsWs, connectionsH2, connectionsTcpFallback, connectionsCfproxy, connectionsBad, bytesUp, bytesDown, uptime);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Stats)) {
                return false;
            }
            Stats stats = (Stats) other;
            return this.connectionsTotal == stats.connectionsTotal && this.connectionsActive == stats.connectionsActive && this.connectionsWs == stats.connectionsWs && this.connectionsH2 == stats.connectionsH2 && this.connectionsTcpFallback == stats.connectionsTcpFallback && this.connectionsCfproxy == stats.connectionsCfproxy && this.connectionsBad == stats.connectionsBad && this.bytesUp == stats.bytesUp && this.bytesDown == stats.bytesDown && this.uptime == stats.uptime;
        }

        public int hashCode() {
            return (((((((((((((((((Long.hashCode(this.connectionsTotal) * 31) + Long.hashCode(this.connectionsActive)) * 31) + Long.hashCode(this.connectionsWs)) * 31) + Long.hashCode(this.connectionsH2)) * 31) + Long.hashCode(this.connectionsTcpFallback)) * 31) + Long.hashCode(this.connectionsCfproxy)) * 31) + Long.hashCode(this.connectionsBad)) * 31) + Long.hashCode(this.bytesUp)) * 31) + Long.hashCode(this.bytesDown)) * 31) + Long.hashCode(this.uptime);
        }

        public String toString() {
            return "Stats(connectionsTotal=" + this.connectionsTotal + ", connectionsActive=" + this.connectionsActive + ", connectionsWs=" + this.connectionsWs + ", connectionsH2=" + this.connectionsH2 + ", connectionsTcpFallback=" + this.connectionsTcpFallback + ", connectionsCfproxy=" + this.connectionsCfproxy + ", connectionsBad=" + this.connectionsBad + ", bytesUp=" + this.bytesUp + ", bytesDown=" + this.bytesDown + ", uptime=" + this.uptime + ')';
        }

        public Stats(long connectionsTotal, long connectionsActive, long connectionsWs, long connectionsH2, long connectionsTcpFallback, long connectionsCfproxy, long connectionsBad, long bytesUp, long bytesDown, long uptime) {
            this.connectionsTotal = connectionsTotal;
            this.connectionsActive = connectionsActive;
            this.connectionsWs = connectionsWs;
            this.connectionsH2 = connectionsH2;
            this.connectionsTcpFallback = connectionsTcpFallback;
            this.connectionsCfproxy = connectionsCfproxy;
            this.connectionsBad = connectionsBad;
            this.bytesUp = bytesUp;
            this.bytesDown = bytesDown;
            this.uptime = uptime;
        }

        public /* synthetic */ Stats(long j, long j2, long j3, long j4, long j5, long j6, long j7, long j8, long j9, long j10, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this((i & 1) != 0 ? 0L : j, (i & 2) != 0 ? 0L : j2, (i & 4) != 0 ? 0L : j3, (i & 8) != 0 ? 0L : j4, (i & 16) != 0 ? 0L : j5, (i & 32) != 0 ? 0L : j6, (i & 64) != 0 ? 0L : j7, (i & 128) != 0 ? 0L : j8, (i & 256) != 0 ? 0L : j9, (i & 512) == 0 ? j10 : 0L);
        }

    }

    /* JADX INFO: compiled from: TgProxyRuntime.kt */
    public static final /* data */ class LogEntry {
        private final long id;
        private final String level;
        private final String msg;
        private final long t;

        public LogEntry() {
            this(0L, 0L, null, null, 15, null);
        }

        public static /* synthetic */ LogEntry copy$default(LogEntry logEntry, long j, long j2, String str, String str2, int i, Object obj) {
            if ((i & 1) != 0) {
                j = logEntry.id;
            }
            long j3 = j;
            if ((i & 2) != 0) {
                j2 = logEntry.t;
            }
            long j4 = j2;
            if ((i & 4) != 0) {
                str = logEntry.level;
            }
            String str3 = str;
            if ((i & 8) != 0) {
                str2 = logEntry.msg;
            }
            return logEntry.copy(j3, j4, str3, str2);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final long getId() {
            return this.id;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final long getT() {
            return this.t;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final String getLevel() {
            return this.level;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final String getMsg() {
            return this.msg;
        }

        public final LogEntry copy(long id, long t, String level, String msg) {
            Intrinsics.checkNotNullParameter(level, "level");
            Intrinsics.checkNotNullParameter(msg, "msg");
            return new LogEntry(id, t, level, msg);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof LogEntry)) {
                return false;
            }
            LogEntry logEntry = (LogEntry) other;
            return this.id == logEntry.id && this.t == logEntry.t && Intrinsics.areEqual(this.level, logEntry.level) && Intrinsics.areEqual(this.msg, logEntry.msg);
        }

        public int hashCode() {
            return (((((Long.hashCode(this.id) * 31) + Long.hashCode(this.t)) * 31) + this.level.hashCode()) * 31) + this.msg.hashCode();
        }

        public String toString() {
            return "LogEntry(id=" + this.id + ", t=" + this.t + ", level=" + this.level + ", msg=" + this.msg + ')';
        }

        public LogEntry(long id, long t, String level, String msg) {
            Intrinsics.checkNotNullParameter(level, "level");
            Intrinsics.checkNotNullParameter(msg, "msg");
            this.id = id;
            this.t = t;
            this.level = level;
            this.msg = msg;
        }

        public /* synthetic */ LogEntry(long j, long j2, String str, String str2, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this((i & 1) != 0 ? 0L : j, (i & 2) != 0 ? 0L : j2, (i & 4) != 0 ? "INFO" : str, (i & 8) != 0 ? "" : str2);
        }

    }

    /* JADX INFO: compiled from: TgProxyRuntime.kt */
    public static final /* data */ class LogBatch {
        private final List<LogEntry> items;
        private final long next;

        public LogBatch() {
            this(0L, null, 3, null);
        }

        /* JADX WARN: Multi-variable type inference failed */
        public static /* synthetic */ LogBatch copy$default(LogBatch logBatch, long j, List list, int i, Object obj) {
            if ((i & 1) != 0) {
                j = logBatch.next;
            }
            if ((i & 2) != 0) {
                list = logBatch.items;
            }
            return logBatch.copy(j, list);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final long getNext() {
            return this.next;
        }

        public final List<LogEntry> component2() {
            return this.items;
        }

        public final LogBatch copy(long next, List<LogEntry> items) {
            Intrinsics.checkNotNullParameter(items, "items");
            return new LogBatch(next, items);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof LogBatch)) {
                return false;
            }
            LogBatch logBatch = (LogBatch) other;
            return this.next == logBatch.next && Intrinsics.areEqual(this.items, logBatch.items);
        }

        public int hashCode() {
            return (Long.hashCode(this.next) * 31) + this.items.hashCode();
        }

        public String toString() {
            return "LogBatch(next=" + this.next + ", items=" + this.items + ')';
        }

        public LogBatch(long next, List<LogEntry> items) {
            Intrinsics.checkNotNullParameter(items, "items");
            this.next = next;
            this.items = items;
        }

        public /* synthetic */ LogBatch(long j, List list, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this((i & 1) != 0 ? 0L : j, (i & 2) != 0 ? CollectionsKt.emptyList() : list);
        }

        public final List<LogEntry> getItems() {
            return this.items;
        }
    }

    public final boolean isStarted() {
        return Python.isStarted();
    }

    private final synchronized PyObject module() {
        PyObject module;
        Context context = appContext;
        if (context == null) {
            throw new IllegalStateException("TgProxyRuntime.init() was not called");
        }
        if (!Python.isStarted()) {
            Python.start(new AndroidPlatform(context));
        }
        module = Python.getInstance().getModule("tgws_android");
        Intrinsics.checkNotNullExpressionValue(module, "getModule(...)");
        return module;
    }

    public final Result start(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        try {
            TgProxyConfig config = TgProxyPreferences.INSTANCE.load(context);
            String json = gson.toJson(config);
            String response = module().callAttr(ActionsKt.START_ACTION, json).toString();
            Intrinsics.checkNotNullExpressionValue(response, "toString(...)");
            Result result = (Result) gson.fromJson(response, Result.class);
            if (result != null) {
                return result;
            }
            return new Result(false, "empty response from Python");
        } catch (Throwable t) {
            Log.e(TAG, "Unable to start the Python proxy", t);
            String message = t.getMessage();
            if (message == null) {
                message = t.getClass().getSimpleName();
            }
            return new Result(false, message);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public final Result stop() {
        try {
            module().callAttr(ActionsKt.STOP_ACTION, new Object[0]).toString();
            return new Result(true, null, 2, (DefaultConstructorMarker) null);
        } catch (Throwable th) {
            Log.e(TAG, "Unable to stop the Python proxy", th);
            String message = th.getMessage();
            if (message == null) {
                message = th.getClass().getSimpleName();
            }
            return new Result(false, message);
        }
    }

    public final void requestStop() {
        try {
            module().callAttr("request_stop", new Object[0]);
        } catch (Throwable t) {
            Log.w(TAG, "requestStop failed", t);
        }
    }

    public final State state() {
        return (State) callJson("get_state", State.class);
    }

    public final Stats stats() {
        return (Stats) callJson("get_stats", Stats.class);
    }

    public static /* synthetic */ LogBatch logs$default(TgProxyRuntime tgProxyRuntime, long j, int i, int i2, Object obj) {
        if ((i2 & 2) != 0) {
            i = 400;
        }
        return tgProxyRuntime.logs(j, i);
    }

    public final LogBatch logs(long since, int limit) {
        try {
            String json = module().callAttr("get_logs", Long.valueOf(since), Integer.valueOf(limit)).toString();
            Intrinsics.checkNotNullExpressionValue(json, "toString(...)");
            return (LogBatch) gson.fromJson(json, LogBatch.class);
        } catch (Throwable t) {
            Log.w(TAG, "Unable to read proxy logs", t);
            return null;
        }
    }

    public final void clearLogs() {
        try {
            module().callAttr("clear_logs", new Object[0]);
        } catch (Throwable t) {
            Log.w(TAG, "Unable to clear proxy logs", t);
        }
    }

    private final <T> T callJson(String attribute, Class<T> type) {
        try {
            String string = module().callAttr(attribute, new Object[0]).toString();
            Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            return (T) gson.fromJson(string, (Class) type);
        } catch (Throwable th) {
            Log.w(TAG, "Unable to call " + attribute, th);
            return null;
        }
    }
}
