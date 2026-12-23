package io.github.romanvht.byedpi.tgproxy;

import android.os.Handler;
import android.os.Looper;
import androidx.constraintlayout.widget.ConstraintLayout;
import io.github.romanvht.byedpi.services.EngineProtocol;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArraySet;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TgProxyBridge.kt */
/* JADX INFO: loaded from: classes8.dex */
public final class TgProxyBridge {
    public static final String STATE_ERROR = "error";
    public static final String STATE_RUNNING = "running";
    public static final String STATE_STARTING = "starting";
    public static final String STATE_STOPPING = "stopping";
    private static volatile String lastError;
    public static final TgProxyBridge INSTANCE = new TgProxyBridge();
    private static final CopyOnWriteArraySet<Listener> listeners = new CopyOnWriteArraySet<>();
    private static final Handler main = new Handler(Looper.getMainLooper());
    public static final String STATE_STOPPED = "stopped";
    private static volatile String state = STATE_STOPPED;

    private TgProxyBridge() {
    }

    /* JADX INFO: compiled from: TgProxyBridge.kt */
    public interface Listener {

        default void onStateChanged(String state) {
            Intrinsics.checkNotNullParameter(state, "state");
        }

        default void onLog(String level, String message) {
            Intrinsics.checkNotNullParameter(level, "level");
            Intrinsics.checkNotNullParameter(message, "message");
        }
    }

    public final String getState() {
        return state;
    }

    public final String getLastError() {
        return lastError;
    }

    public final void addListener(Listener listener) {
        Intrinsics.checkNotNullParameter(listener, "listener");
        listeners.add(listener);
    }

    public final void removeListener(Listener listener) {
        Intrinsics.checkNotNullParameter(listener, "listener");
        listeners.remove(listener);
    }

    @JvmStatic
    public static final void onStarted(int port) {
        INSTANCE.updateState(STATE_RUNNING);
    }

    @JvmStatic
    public static final void onStopped() {
        INSTANCE.updateState(STATE_STOPPED);
    }

    @JvmStatic
    public static final void onError(String message) {
        Intrinsics.checkNotNullParameter(message, "message");
        lastError = message;
        INSTANCE.updateState("error");
    }

    @JvmStatic
    public static final void onStateChanged(String state2) {
        Intrinsics.checkNotNullParameter(state2, "state");
        INSTANCE.updateState(state2);
    }

    @JvmStatic
    public static final void onLog(final String level, final String message) {
        Intrinsics.checkNotNullParameter(level, "level");
        Intrinsics.checkNotNullParameter(message, "message");
        final List snapshot = CollectionsKt.toList(listeners);
        main.post(new Runnable() { // from class: io.github.romanvht.byedpi.tgproxy.TgProxyBridge$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                TgProxyBridge.onLog$lambda$1(snapshot, level, message);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onLog$lambda$1(List $snapshot, String $level, String $message) {
        Iterator it = $snapshot.iterator();
        while (it.hasNext()) {
            ((Listener) it.next()).onLog($level, $message);
        }
    }

    public final void reset() {
        lastError = null;
        updateState(STATE_STOPPED);
    }

    private final void updateState(final String newState) {
        state = newState;
        if (!Intrinsics.areEqual(newState, "error")) {
            lastError = null;
        }
        final List snapshot = CollectionsKt.toList(listeners);
        main.post(new Runnable() { // from class: io.github.romanvht.byedpi.tgproxy.TgProxyBridge$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                TgProxyBridge.updateState$lambda$3(snapshot, newState);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void updateState$lambda$3(List $snapshot, String $newState) {
        Iterator it = $snapshot.iterator();
        while (it.hasNext()) {
            ((Listener) it.next()).onStateChanged($newState);
        }
    }
}
