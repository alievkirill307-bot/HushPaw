package io.github.romanvht.byedpi.tgproxy;

import kotlinx.coroutines.CoroutineStart;
import kotlin.coroutines.EmptyCoroutineContext;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.NotificationCompat;
import androidx.core.app.ServiceCompat;
import androidx.core.content.ContextCompat;
import io.github.romanvht.byedpi.R;
import io.github.romanvht.byedpi.data.ActionsKt;
import io.github.romanvht.byedpi.utility.NotificationUtilsKt;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.Dispatchers;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.SupervisorKt;

/* JADX INFO: compiled from: TgProxyService.kt */
/* JADX INFO: loaded from: classes8.dex */
public final class TgProxyService extends Service {
    public static final String ACTION_RESTART = "io.github.romanvht.byedpi.tgproxy.RESTART";
    public static final String ACTION_START = "io.github.romanvht.byedpi.tgproxy.START";
    public static final String ACTION_STOP = "io.github.romanvht.byedpi.tgproxy.STOP";
    public static final String CHANNEL_ID = "TgProxy";

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final int NOTIFICATION_ID = 12;
    private static final String TAG = "TgProxyService";
    private static volatile boolean isRunning;
    private boolean foreground;
    private Job restartJob;
    private Job startJob;
    private Job stopJob;
    private final CoroutineScope scope = CoroutineScopeKt.CoroutineScope(SupervisorKt.SupervisorJob((Job) null).plus(Dispatchers.getIO()));
    private final TgProxyBridge.Listener bridgeListener = new TgProxyBridge.Listener() { // from class: io.github.romanvht.byedpi.tgproxy.TgProxyService$bridgeListener$1
        @Override // io.github.romanvht.byedpi.tgproxy.TgProxyBridge.Listener
        public void onLog(String level, String message) {
        }

        /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
        @Override // io.github.romanvht.byedpi.tgproxy.TgProxyBridge.Listener
        public void onStateChanged(String state) {
            Intrinsics.checkNotNullParameter(state, "state");
            switch (state.hashCode()) {
                case -1884319283:
                    if (!state.equals(TgProxyBridge.STATE_STOPPED)) {
                        return;
                    }
                    break;
                case 96784904:
                    if (state.equals("error")) {
                        TgProxyService.Companion companion = TgProxyService.INSTANCE;
                        TgProxyService.isRunning = false;
                        TgProxyService tgProxyService = TgProxyService.this;
                        TgProxyService tgProxyService2 = TgProxyService.this;
                        int i = R.string.tg_proxy_notification_error;
                        String lastError = TgProxyBridge.INSTANCE.getLastError();
                        if (lastError == null) {
                            lastError = TgProxyService.this.getString(R.string.tg_proxy_state_error);
                            Intrinsics.checkNotNullExpressionValue(lastError, "getString(...)");
                        }
                        String string = tgProxyService2.getString(i, new Object[]{lastError});
                        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                        tgProxyService.updateNotification(string);
                        BuildersKt.launch(TgProxyService.this.scope, EmptyCoroutineContext.INSTANCE, CoroutineStart.DEFAULT, new TgProxyService$bridgeListener$1$onStateChanged$1(TgProxyService.this, null));
                        return;
                    }
                    return;
                case 1550783935:
                    if (state.equals(TgProxyBridge.STATE_RUNNING)) {
                        TgProxyService.Companion companion2 = TgProxyService.INSTANCE;
                        TgProxyService.isRunning = true;
                        TgProxyService tgProxyService3 = TgProxyService.this;
                        String string2 = TgProxyService.this.getString(R.string.tg_proxy_notification_running, new Object[]{TgProxyService.this.listenAddress()});
                        Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
                        tgProxyService3.updateNotification(string2);
                        return;
                    }
                    return;
                case 1715648628:
                    if (!state.equals(TgProxyBridge.STATE_STOPPING)) {
                        return;
                    }
                    break;
                default:
                    return;
            }
            TgProxyService.Companion companion3 = TgProxyService.INSTANCE;
            TgProxyService.isRunning = false;
            TgProxyService tgProxyService4 = TgProxyService.this;
            String string3 = TgProxyService.this.getString(R.string.tg_proxy_notification_stopped);
            Intrinsics.checkNotNullExpressionValue(string3, "getString(...)");
            tgProxyService4.updateNotification(string3);
        }
    };

    /* JADX INFO: compiled from: TgProxyService.kt */
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final boolean isRunning() {
            return TgProxyService.isRunning;
        }

        public final void start(Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            Intent intent = new Intent(context, (Class<?>) TgProxyService.class).setAction(TgProxyService.ACTION_START);
            Intrinsics.checkNotNullExpressionValue(intent, "setAction(...)");
            try {
                ContextCompat.startForegroundService(context, intent);
            } catch (Exception exception) {
                Log.e(TgProxyService.TAG, "Unable to start the TG proxy service", exception);
            }
        }

        public final void stop(Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            Intent intent = new Intent(context, (Class<?>) TgProxyService.class).setAction(TgProxyService.ACTION_STOP);
            Intrinsics.checkNotNullExpressionValue(intent, "setAction(...)");
            try {
                ContextCompat.startForegroundService(context, intent);
            } catch (Exception exception) {
                Log.e(TgProxyService.TAG, "Unable to stop the TG proxy service", exception);
            }
        }

        public final void restart(Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            Intent intent = new Intent(context, (Class<?>) TgProxyService.class).setAction(TgProxyService.ACTION_RESTART);
            Intrinsics.checkNotNullExpressionValue(intent, "setAction(...)");
            try {
                ContextCompat.startForegroundService(context, intent);
            } catch (Exception exception) {
                Log.e(TgProxyService.TAG, "Unable to restart the TG proxy service", exception);
            }
        }
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        TgProxyRuntime.INSTANCE.init(this);
        NotificationUtilsKt.registerNotificationChannel(this, CHANNEL_ID, R.string.tg_proxy_channel_name);
        TgProxyBridge.INSTANCE.addListener(this.bridgeListener);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:22:0x0056  */
    /* JADX WARN: Code duplicated, block: B:24:0x006a  */
    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        String string;
        if (Intrinsics.areEqual(TgProxyBridge.INSTANCE.getState(), TgProxyBridge.STATE_RUNNING)) {
            string = getString(R.string.tg_proxy_notification_running, new Object[]{listenAddress()});
        } else {
            string = getString(R.string.tg_proxy_notification_starting);
        }
        Intrinsics.checkNotNull(string);
        startForegroundNow(string);
        String action = intent != null ? intent.getAction() : null;
        if (action != null) {
            switch (action) {
                case "io.github.romanvht.byedpi.tgproxy.STOP":
                    requestStop();
                    break;
                case "io.github.romanvht.byedpi.tgproxy.RESTART":
                    requestRestart();
                    break;
                default:
                    TgProxyPreferences.INSTANCE.setEnabled(this, true);
                    if (!Intrinsics.areEqual(TgProxyBridge.INSTANCE.getState(), TgProxyBridge.STATE_RUNNING)) {
                        TgProxyBridge.onStateChanged(TgProxyBridge.STATE_STARTING);
                    }
                    launchStart();
                    break;
            }
        } else {
            TgProxyPreferences.INSTANCE.setEnabled(this, true);
            if (!Intrinsics.areEqual(TgProxyBridge.INSTANCE.getState(), TgProxyBridge.STATE_RUNNING)) {
                TgProxyBridge.onStateChanged(TgProxyBridge.STATE_STARTING);
            }
            launchStart();
        }
        return 1;
    }

    /* JADX WARN: Code duplicated, block: B:13:0x0031  */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    @Override // android.app.Service
    public void onDestroy() {
        TgProxyBridge.INSTANCE.removeListener(this.bridgeListener);
        String state = TgProxyBridge.INSTANCE.getState();
        switch (state.hashCode()) {
            case 1316806720:
                if (state.equals(TgProxyBridge.STATE_STARTING)) {
                    TgProxyRuntime.INSTANCE.requestStop();
                }
                break;
            case 1550783935:
                if (state.equals(TgProxyBridge.STATE_RUNNING)) {
                    TgProxyRuntime.INSTANCE.requestStop();
                }
                break;
            case 1715648628:
                if (state.equals(TgProxyBridge.STATE_STOPPING)) {
                    TgProxyRuntime.INSTANCE.requestStop();
                }
                break;
        }
        CoroutineScopeKt.cancel(this.scope, null);
        isRunning = false;
        if (this.foreground) {
            ServiceCompat.stopForeground(this, 1);
            this.foreground = false;
        }
        super.onDestroy();
    }

    private final void launchStart() {
        Job job = this.startJob;
        boolean z = false;
        if (job != null && job.isActive()) {
            z = true;
        }
        if (!z && !Intrinsics.areEqual(TgProxyBridge.INSTANCE.getState(), TgProxyBridge.STATE_RUNNING)) {
            this.startJob = BuildersKt.launch(this.scope, EmptyCoroutineContext.INSTANCE, CoroutineStart.DEFAULT, new AnonymousClass1(null));
        }
    }

    /* JADX INFO: renamed from: io.github.romanvht.byedpi.tgproxy.TgProxyService$launchStart$1, reason: invalid class name */
    /* JADX INFO: compiled from: TgProxyService.kt */
    @DebugMetadata(c = "io.github.romanvht.byedpi.tgproxy.TgProxyService$launchStart$1", f = "TgProxyService.kt", i = {}, l = {}, m = "invokeSuspend", n = {}, s = {})
    final class AnonymousClass1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        int label;

        AnonymousClass1(Continuation continuation) {
            super(2, continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation create(Object obj, Continuation<?> continuation) {
            return TgProxyService.this.new AnonymousClass1(continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation continuation) {
            return ((AnonymousClass1) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object $result) {
            IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure($result);
                    TgProxyRuntime tgProxyRuntime = TgProxyRuntime.INSTANCE;
                    Context applicationContext = TgProxyService.this.getApplicationContext();
                    Intrinsics.checkNotNullExpressionValue(applicationContext, "getApplicationContext(...)");
                    TgProxyRuntime.Result result = tgProxyRuntime.start(applicationContext);
                    if (!result.getOk()) {
                        TgProxyPreferences.INSTANCE.setEnabled(TgProxyService.this, false);
                        String error = result.getError();
                        if (error == null) {
                            error = TgProxyService.this.getString(R.string.tg_proxy_state_error);
                            Intrinsics.checkNotNullExpressionValue(error, "getString(...)");
                        }
                        TgProxyBridge.onError(error);
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }
    }

    private final void requestRestart() {
        TgProxyPreferences.INSTANCE.setEnabled(this, true);
        Job job = this.restartJob;
        if (job != null && job.isActive()) {
            return;
        }
        TgProxyBridge.onStateChanged(TgProxyBridge.STATE_STARTING);
        String string = getString(R.string.tg_proxy_notification_starting);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        updateNotification(string);
        this.restartJob = BuildersKt.launch(this.scope, EmptyCoroutineContext.INSTANCE, CoroutineStart.DEFAULT, new C00711(null));
    }

    /* JADX INFO: renamed from: io.github.romanvht.byedpi.tgproxy.TgProxyService$requestRestart$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: TgProxyService.kt */
    @DebugMetadata(c = "io.github.romanvht.byedpi.tgproxy.TgProxyService$requestRestart$1", f = "TgProxyService.kt", i = {}, l = {}, m = "invokeSuspend", n = {}, s = {})
    final class C00711 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        int label;

        C00711(Continuation continuation) {
            super(2, continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation create(Object obj, Continuation<?> continuation) {
            return TgProxyService.this.new C00711(continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation continuation) {
            return ((C00711) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object $result) {
            IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure($result);
                    try {
                        if (TgProxyRuntime.INSTANCE.isStarted()) {
                            TgProxyRuntime.INSTANCE.stop();
                        }
                    } catch (Throwable t) {
                        Log.w(TgProxyService.TAG, "Restart stop failed", t);
                    }
                    TgProxyBridge.onStateChanged(TgProxyBridge.STATE_STARTING);
                    TgProxyRuntime tgProxyRuntime = TgProxyRuntime.INSTANCE;
                    Context applicationContext = TgProxyService.this.getApplicationContext();
                    Intrinsics.checkNotNullExpressionValue(applicationContext, "getApplicationContext(...)");
                    TgProxyRuntime.Result result = tgProxyRuntime.start(applicationContext);
                    if (!result.getOk()) {
                        TgProxyPreferences.INSTANCE.setEnabled(TgProxyService.this, false);
                        String error = result.getError();
                        if (error == null) {
                            error = TgProxyService.this.getString(R.string.tg_proxy_state_error);
                            Intrinsics.checkNotNullExpressionValue(error, "getString(...)");
                        }
                        TgProxyBridge.onError(error);
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0015  */
    private final void requestStop() {
        boolean z = false;
        TgProxyPreferences.INSTANCE.setEnabled(this, false);
        Job job = this.stopJob;
        if (job != null) {
            z = job.isActive();
        }
        if (z) {
            return;
        }
        if (Intrinsics.areEqual(TgProxyBridge.INSTANCE.getState(), TgProxyBridge.STATE_STOPPED)) {
            stopForegroundAndSelf(false);
        } else {
            TgProxyBridge.onStateChanged(TgProxyBridge.STATE_STOPPING);
            this.stopJob = BuildersKt.launch(this.scope, EmptyCoroutineContext.INSTANCE, CoroutineStart.DEFAULT, new C00721(null));
        }
    }

    /* JADX INFO: renamed from: io.github.romanvht.byedpi.tgproxy.TgProxyService$requestStop$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: TgProxyService.kt */
    @DebugMetadata(c = "io.github.romanvht.byedpi.tgproxy.TgProxyService$requestStop$1", f = "TgProxyService.kt", i = {}, l = {}, m = "invokeSuspend", n = {}, s = {})
    final class C00721 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        int label;

        C00721(Continuation continuation) {
            super(2, continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation create(Object obj, Continuation<?> continuation) {
            return TgProxyService.this.new C00721(continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation continuation) {
            return ((C00721) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object $result) {
            IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure($result);
                    TgProxyRuntime.INSTANCE.stop();
                    if (!Intrinsics.areEqual(TgProxyBridge.INSTANCE.getState(), TgProxyBridge.STATE_STOPPED)) {
                        TgProxyBridge.onStateChanged(TgProxyBridge.STATE_STOPPED);
                    }
                    TgProxyService.this.stopForegroundAndSelf(false);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void stopForegroundAndSelf(boolean detach) {
        if (!this.foreground) {
            stopSelf();
            return;
        }
        ServiceCompat.stopForeground(this, detach ? 2 : 1);
        this.foreground = false;
        stopSelf();
    }

    private final void startForegroundNow(String text) {
        int type;
        Notification notification = buildNotification(text);
        if (Build.VERSION.SDK_INT >= 29) {
            type = 1;
        } else {
            type = 0;
        }
        ServiceCompat.startForeground(this, 12, notification, type);
        this.foreground = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void updateNotification(String text) {
        NotificationManager manager;
        if (this.foreground && (manager = (NotificationManager) getSystemService(NotificationManager.class)) != null) {
            manager.notify(12, buildNotification(text));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final String listenAddress() {
        return "127.0.0.1:" + TgProxyPreferences.INSTANCE.port(this);
    }

    private final Notification buildNotification(String text) {
        boolean ongoing;
        PendingIntent contentIntent = PendingIntent.getActivity(this, 0, new Intent(this, (Class<?>) TgProxyActivity.class), 201326592);
        Intent stopIntent = new Intent(this, (Class<?>) TgProxyService.class).setAction(ACTION_STOP);
        Intrinsics.checkNotNullExpressionValue(stopIntent, "setAction(...)");
        PendingIntent stopPending = PendingIntent.getService(this, 1, stopIntent, 201326592);
        Intent restartIntent = new Intent(this, (Class<?>) TgProxyService.class).setAction(ACTION_RESTART);
        Intrinsics.checkNotNullExpressionValue(restartIntent, "setAction(...)");
        PendingIntent restartPending = PendingIntent.getService(this, 2, restartIntent, 201326592);
        if (!Intrinsics.areEqual(TgProxyBridge.INSTANCE.getState(), TgProxyBridge.STATE_RUNNING) && !Intrinsics.areEqual(TgProxyBridge.INSTANCE.getState(), TgProxyBridge.STATE_STARTING)) {
            ongoing = false;
        } else {
            ongoing = true;
        }
        Notification notificationBuild = new NotificationCompat.Builder(this, CHANNEL_ID).setSmallIcon(R.drawable.ic_notification).setSilent(true).setOngoing(ongoing).setContentTitle(getString(R.string.tg_proxy_notification_title)).setContentText(text).setContentIntent(contentIntent).addAction(0, getString(R.string.tg_proxy_restart), restartPending).addAction(0, getString(R.string.tg_proxy_stop), stopPending).build();
        Intrinsics.checkNotNullExpressionValue(notificationBuild, "build(...)");
        return notificationBuild;
    }
}
