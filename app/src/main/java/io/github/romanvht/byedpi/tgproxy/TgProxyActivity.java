package io.github.romanvht.byedpi.tgproxy;

import kotlinx.coroutines.CoroutineStart;
import kotlin.coroutines.EmptyCoroutineContext;
import android.text.TextUtils;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.internal.view.SupportMenu;
import androidx.lifecycle.LifecycleOwnerKt;
import androidx.recyclerview.widget.ItemTouchHelper;
import io.github.romanvht.byedpi.R;
import io.github.romanvht.byedpi.activities.BaseActivity;
import io.github.romanvht.byedpi.databinding.ActivityTgProxyBinding;
import io.github.romanvht.byedpi.utility.ClipboardUtils;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;

/* JADX INFO: compiled from: TgProxyActivity.kt */
/* JADX INFO: loaded from: classes8.dex */
public final class TgProxyActivity extends BaseActivity {
    private static final Regex DOMAIN_REGEX = new Regex("^[A-Za-z0-9]([A-Za-z0-9.-]*[A-Za-z0-9])?$");
    private static final int MAX_LOG_LINES = 400;
    ActivityTgProxyBinding binding;
    long nextLogId;
    boolean pendingRestart;
    boolean polling;
    final Handler handler = new Handler(Looper.getMainLooper());
    final ArrayList<String> logLines = new ArrayList<>();
    String linkValue = "";
    private final TgProxyBridge.Listener bridgeListener = new TgProxyBridge.Listener() { // from class: io.github.romanvht.byedpi.tgproxy.TgProxyActivity$bridgeListener$1
        @Override // io.github.romanvht.byedpi.tgproxy.TgProxyBridge.Listener
        public void onLog(String level, String message) {
        }

        @Override // io.github.romanvht.byedpi.tgproxy.TgProxyBridge.Listener
        public void onStateChanged(String state) {
            Intrinsics.checkNotNullParameter(state, "state");
            TgProxyActivity.this.updateStateUi();
            if (Intrinsics.areEqual(state, TgProxyBridge.STATE_STOPPED) && TgProxyActivity.this.pendingRestart) {
                TgProxyActivity.this.pendingRestart = false;
                TgProxyActivity.this.startProxy();
            }
        }
    };
    private final Runnable pollRunnable = new Runnable() { // from class: io.github.romanvht.byedpi.tgproxy.TgProxyActivity$pollRunnable$1
        @Override // java.lang.Runnable
        public void run() {
            TgProxyActivity.this.poll();
            TgProxyActivity.this.handler.postDelayed(this, 1000L);
        }
    };

    @Override // io.github.romanvht.byedpi.activities.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TgProxyRuntime.INSTANCE.init(this);
        ActivityTgProxyBinding activityTgProxyBindingInflate = ActivityTgProxyBinding.inflate(getLayoutInflater());
        Intrinsics.checkNotNullExpressionValue(activityTgProxyBindingInflate, "inflate(...)");
        this.binding = activityTgProxyBindingInflate;
        ActivityTgProxyBinding activityTgProxyBinding = this.binding;
        if (activityTgProxyBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding = null;
        }
        setContentView(activityTgProxyBinding.getRoot());
        setupToolbar();
        loadSettings();
        updateLink();
        setupListeners();
        updateStateUi();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStart() {
        super.onStart();
        TgProxyBridge.INSTANCE.addListener(this.bridgeListener);
        this.handler.post(this.pollRunnable);
        updateStateUi();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStop() {
        super.onStop();
        TgProxyBridge.INSTANCE.removeListener(this.bridgeListener);
        this.handler.removeCallbacks(this.pollRunnable);
    }

    private final void setupListeners() {
        ActivityTgProxyBinding activityTgProxyBinding = this.binding;
        ActivityTgProxyBinding activityTgProxyBinding2 = null;
        if (activityTgProxyBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding = null;
        }
        activityTgProxyBinding.startStopButton.setOnClickListener(new View.OnClickListener() { // from class: io.github.romanvht.byedpi.tgproxy.TgProxyActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                TgProxyActivity.setupListeners$lambda$0(TgProxyActivity.this, view);
            }
        });
        ActivityTgProxyBinding activityTgProxyBinding3 = this.binding;
        if (activityTgProxyBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding3 = null;
        }
        activityTgProxyBinding3.copyLinkButton.setOnClickListener(new View.OnClickListener() { // from class: io.github.romanvht.byedpi.tgproxy.TgProxyActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                TgProxyActivity.setupListeners$lambda$1(TgProxyActivity.this, view);
            }
        });
        ActivityTgProxyBinding activityTgProxyBinding4 = this.binding;
        if (activityTgProxyBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding4 = null;
        }
        activityTgProxyBinding4.applyButton.setOnClickListener(new View.OnClickListener() { // from class: io.github.romanvht.byedpi.tgproxy.TgProxyActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                TgProxyActivity.setupListeners$lambda$2(TgProxyActivity.this, view);
            }
        });
        ActivityTgProxyBinding activityTgProxyBinding5 = this.binding;
        if (activityTgProxyBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityTgProxyBinding2 = activityTgProxyBinding5;
        }
        activityTgProxyBinding2.clearLogsButton.setOnClickListener(new View.OnClickListener() { // from class: io.github.romanvht.byedpi.tgproxy.TgProxyActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                TgProxyActivity.setupListeners$lambda$3(TgProxyActivity.this, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupListeners$lambda$0(TgProxyActivity this$0, View it) {
        String state = TgProxyBridge.INSTANCE.getState();
        if (Intrinsics.areEqual(state, TgProxyBridge.STATE_RUNNING) || Intrinsics.areEqual(state, TgProxyBridge.STATE_STARTING)) {
            this$0.stopProxy();
        } else {
            this$0.startProxy();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupListeners$lambda$1(TgProxyActivity this$0, View it) {
        if (this$0.linkValue.length() > 0) {
            String str = this$0.linkValue;
            String string = this$0.getString(R.string.tg_proxy_link);
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            ClipboardUtils.INSTANCE.copy(this$0, str, string, false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupListeners$lambda$2(TgProxyActivity this$0, View it) {
        TgProxyConfig config = this$0.readConfig();
        if (config == null) {
            return;
        }
        TgProxyPreferences.INSTANCE.save(this$0, config);
        this$0.updateLink();
        String state = TgProxyBridge.INSTANCE.getState();
        if (Intrinsics.areEqual(state, TgProxyBridge.STATE_RUNNING) || Intrinsics.areEqual(state, TgProxyBridge.STATE_STARTING)) {
            this$0.pendingRestart = true;
            TgProxyService.INSTANCE.stop(this$0);
            this$0.updateStateUi();
            return;
        }
        Toast.makeText(this$0, R.string.tg_proxy_saved, 0).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupListeners$lambda$3(TgProxyActivity this$0, View it) {
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this$0), EmptyCoroutineContext.INSTANCE, CoroutineStart.DEFAULT, new TgProxyActivity$setupListeners$4$1(this$0, null));
    }

    private final void loadSettings() {
        TgProxyConfig config = TgProxyPreferences.INSTANCE.load(this);
        ActivityTgProxyBinding activityTgProxyBinding = this.binding;
        ActivityTgProxyBinding activityTgProxyBinding2 = null;
        if (activityTgProxyBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding = null;
        }
        activityTgProxyBinding.portInput.setText(String.valueOf(config.getPort()));
        ActivityTgProxyBinding activityTgProxyBinding3 = this.binding;
        if (activityTgProxyBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding3 = null;
        }
        activityTgProxyBinding3.fakeTlsInput.setText(config.getFakeTlsDomain());
        ActivityTgProxyBinding activityTgProxyBinding4 = this.binding;
        if (activityTgProxyBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding4 = null;
        }
        activityTgProxyBinding4.cfDomainsInput.setText(TextUtils.join(", ", config.getCfproxyDomains()));
        ActivityTgProxyBinding activityTgProxyBinding5 = this.binding;
        if (activityTgProxyBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding5 = null;
        }
        activityTgProxyBinding5.workerDomainsInput.setText(TextUtils.join(", ", config.getCfproxyWorkerDomains()));
        ActivityTgProxyBinding activityTgProxyBinding6 = this.binding;
        if (activityTgProxyBinding6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding6 = null;
        }
        activityTgProxyBinding6.poolInput.setText(String.valueOf(config.getPoolSize()));
        ActivityTgProxyBinding activityTgProxyBinding7 = this.binding;
        if (activityTgProxyBinding7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding7 = null;
        }
        activityTgProxyBinding7.bufferInput.setText(String.valueOf(config.getBufferKb()));
        ActivityTgProxyBinding activityTgProxyBinding8 = this.binding;
        if (activityTgProxyBinding8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding8 = null;
        }
        activityTgProxyBinding8.routeSwitch.setChecked(config.getRouteViaByedpi());
        ActivityTgProxyBinding activityTgProxyBinding9 = this.binding;
        if (activityTgProxyBinding9 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding9 = null;
        }
        activityTgProxyBinding9.cfproxySwitch.setChecked(!config.getNoCfproxy());
        ActivityTgProxyBinding activityTgProxyBinding10 = this.binding;
        if (activityTgProxyBinding10 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding10 = null;
        }
        activityTgProxyBinding10.h2Switch.setChecked(!config.getNoH2());
        ActivityTgProxyBinding activityTgProxyBinding11 = this.binding;
        if (activityTgProxyBinding11 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding11 = null;
        }
        activityTgProxyBinding11.secureSwitch.setChecked(config.getNoSecure());
        ActivityTgProxyBinding activityTgProxyBinding12 = this.binding;
        if (activityTgProxyBinding12 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding12 = null;
        }
        activityTgProxyBinding12.testDcSwitch.setChecked(config.getForceTestDc());
        ActivityTgProxyBinding activityTgProxyBinding13 = this.binding;
        if (activityTgProxyBinding13 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityTgProxyBinding2 = activityTgProxyBinding13;
        }
        activityTgProxyBinding2.verboseSwitch.setChecked(config.getVerbose());
    }

    private final TgProxyConfig readConfig() {
        String strByedpiSocksAddress;
        String string;
        String string2;
        Integer intOrNull;
        String string3;
        String string4;
        Integer intOrNull2;
        String string5;
        String string6;
        String string7;
        ActivityTgProxyBinding activityTgProxyBinding = this.binding;
        ActivityTgProxyBinding activityTgProxyBinding2 = null;
        if (activityTgProxyBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding = null;
        }
        Editable text = activityTgProxyBinding.portInput.getText();
        Integer port = (text == null || (string6 = text.toString()) == null || (string7 = StringsKt.trim((CharSequence) string6).toString()) == null) ? null : StringsKt.toIntOrNull(string7);
        if (port == null || !new IntRange(1, SupportMenu.USER_MASK).contains(port.intValue())) {
            Toast.makeText(this, R.string.tg_proxy_invalid_port, 0).show();
            return null;
        }
        ActivityTgProxyBinding activityTgProxyBinding3 = this.binding;
        if (activityTgProxyBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding3 = null;
        }
        Editable text2 = activityTgProxyBinding3.fakeTlsInput.getText();
        String string8 = (text2 == null || (string5 = text2.toString()) == null) ? null : StringsKt.trim((CharSequence) string5).toString();
        if (string8 == null) {
            string8 = "";
        }
        String fakeTls = string8;
        if ((fakeTls.length() > 0) && !DOMAIN_REGEX.matches(fakeTls)) {
            Toast.makeText(this, R.string.tg_proxy_invalid_domain, 0).show();
            return null;
        }
        ActivityTgProxyBinding activityTgProxyBinding4 = this.binding;
        if (activityTgProxyBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding4 = null;
        }
        Editable text3 = activityTgProxyBinding4.poolInput.getText();
        int pool = (text3 == null || (string3 = text3.toString()) == null || (string4 = StringsKt.trim((CharSequence) string3).toString()) == null || (intOrNull2 = StringsKt.toIntOrNull(string4)) == null) ? 4 : intOrNull2.intValue();
        ActivityTgProxyBinding activityTgProxyBinding5 = this.binding;
        if (activityTgProxyBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding5 = null;
        }
        Editable text4 = activityTgProxyBinding5.bufferInput.getText();
        int buffer = (text4 == null || (string = text4.toString()) == null || (string2 = StringsKt.trim((CharSequence) string).toString()) == null || (intOrNull = StringsKt.toIntOrNull(string2)) == null) ? 256 : intOrNull.intValue();
        ActivityTgProxyBinding activityTgProxyBinding6 = this.binding;
        if (activityTgProxyBinding6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding6 = null;
        }
        boolean route = activityTgProxyBinding6.routeSwitch.isChecked();
        int iIntValue = port.intValue();
        String strSecret = TgProxyPreferences.INSTANCE.secret(this);
        int iCoerceIn = RangesKt.coerceIn(buffer, 4, 8192);
        int iCoerceIn2 = RangesKt.coerceIn(pool, 0, 64);
        ActivityTgProxyBinding activityTgProxyBinding7 = this.binding;
        if (activityTgProxyBinding7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding7 = null;
        }
        boolean z = !activityTgProxyBinding7.cfproxySwitch.isChecked();
        ActivityTgProxyBinding activityTgProxyBinding8 = this.binding;
        if (activityTgProxyBinding8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding8 = null;
        }
        boolean z2 = !activityTgProxyBinding8.h2Switch.isChecked();
        ActivityTgProxyBinding activityTgProxyBinding9 = this.binding;
        if (activityTgProxyBinding9 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding9 = null;
        }
        boolean zIsChecked = activityTgProxyBinding9.secureSwitch.isChecked();
        ActivityTgProxyBinding activityTgProxyBinding10 = this.binding;
        if (activityTgProxyBinding10 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding10 = null;
        }
        boolean zIsChecked2 = activityTgProxyBinding10.testDcSwitch.isChecked();
        TgProxyPreferences tgProxyPreferences = TgProxyPreferences.INSTANCE;
        ActivityTgProxyBinding activityTgProxyBinding11 = this.binding;
        if (activityTgProxyBinding11 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding11 = null;
        }
        Editable text5 = activityTgProxyBinding11.cfDomainsInput.getText();
        List<String> domains = tgProxyPreferences.parseDomains(text5 != null ? text5.toString() : null);
        TgProxyPreferences tgProxyPreferences2 = TgProxyPreferences.INSTANCE;
        ActivityTgProxyBinding activityTgProxyBinding12 = this.binding;
        if (activityTgProxyBinding12 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding12 = null;
        }
        Editable text6 = activityTgProxyBinding12.workerDomainsInput.getText();
        List<String> domains2 = tgProxyPreferences2.parseDomains(text6 != null ? text6.toString() : null);
        if (route) {
            strByedpiSocksAddress = TgProxyPreferences.INSTANCE.byedpiSocksAddress(this);
        } else {
            strByedpiSocksAddress = "";
        }
        ActivityTgProxyBinding activityTgProxyBinding13 = this.binding;
        if (activityTgProxyBinding13 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityTgProxyBinding2 = activityTgProxyBinding13;
        }
        return new TgProxyConfig("127.0.0.1", iIntValue, strSecret, iCoerceIn, iCoerceIn2, fakeTls, z, z2, zIsChecked, zIsChecked2, domains, domains2, strByedpiSocksAddress, activityTgProxyBinding2.verboseSwitch.isChecked(), route);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void startProxy() {
        TgProxyConfig config = readConfig();
        if (config == null) {
            return;
        }
        TgProxyPreferences.INSTANCE.save(this, config);
        TgProxyPreferences.INSTANCE.setEnabled(this, true);
        updateLink();
        TgProxyService.INSTANCE.start(this);
        updateStateUi();
    }

    private final void stopProxy() {
        this.pendingRestart = false;
        TgProxyPreferences.INSTANCE.setEnabled(this, false);
        TgProxyService.INSTANCE.stop(this);
        updateStateUi();
    }

    private final void updateLink() {
        Pair<String, String> pairBuildLinks = TgProxyPreferences.INSTANCE.buildLinks(this);
        String dd = pairBuildLinks.component1();
        String ee = pairBuildLinks.component2();
        this.linkValue = ee.length() > 0 ? ee : dd;
        ActivityTgProxyBinding activityTgProxyBinding = this.binding;
        if (activityTgProxyBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding = null;
        }
        activityTgProxyBinding.linkText.setText(this.linkValue);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:24:0x0067  */
    /* JADX WARN: Code duplicated, block: B:26:0x0072  */
    /* JADX WARN: Code duplicated, block: B:27:0x0075  */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    public final void updateStateUi() {
        int i;
        String lastError;
        String state = TgProxyBridge.INSTANCE.getState();
        int port = TgProxyPreferences.INSTANCE.port(this);
        String address = "127.0.0.1:" + port;
        ActivityTgProxyBinding activityTgProxyBinding = this.binding;
        ActivityTgProxyBinding activityTgProxyBinding2 = null;
        if (activityTgProxyBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding = null;
        }
        TextView textView = activityTgProxyBinding.statusText;
        switch (state.hashCode()) {
            case 96784904:
                if (state.equals("error")) {
                    i = R.string.tg_proxy_state_error;
                } else if (!TgProxyPreferences.INSTANCE.isEnabled(this)) {
                    i = R.string.tg_proxy_state_disabled;
                } else {
                    i = R.string.tg_proxy_state_stopped;
                }
                break;
            case 1316806720:
                if (state.equals(TgProxyBridge.STATE_STARTING)) {
                    i = R.string.tg_proxy_state_starting;
                } else if (!TgProxyPreferences.INSTANCE.isEnabled(this)) {
                    i = R.string.tg_proxy_state_disabled;
                } else {
                    i = R.string.tg_proxy_state_stopped;
                }
                break;
            case 1550783935:
                if (state.equals(TgProxyBridge.STATE_RUNNING)) {
                    i = R.string.tg_proxy_state_running;
                } else if (!TgProxyPreferences.INSTANCE.isEnabled(this)) {
                    i = R.string.tg_proxy_state_disabled;
                } else {
                    i = R.string.tg_proxy_state_stopped;
                }
                break;
            case 1715648628:
                if (state.equals(TgProxyBridge.STATE_STOPPING)) {
                    i = R.string.tg_proxy_state_stopping;
                } else if (!TgProxyPreferences.INSTANCE.isEnabled(this)) {
                    i = R.string.tg_proxy_state_disabled;
                } else {
                    i = R.string.tg_proxy_state_stopped;
                }
                break;
            default:
                if (!TgProxyPreferences.INSTANCE.isEnabled(this)) {
                    i = R.string.tg_proxy_state_disabled;
                } else {
                    i = R.string.tg_proxy_state_stopped;
                }
                break;
        }
        textView.setText(i);
        ActivityTgProxyBinding activityTgProxyBinding3 = this.binding;
        if (activityTgProxyBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding3 = null;
        }
        TextView textView2 = activityTgProxyBinding3.statusDetail;
        if (Intrinsics.areEqual(state, TgProxyBridge.STATE_RUNNING)) {
            lastError = getString(R.string.tg_proxy_running_detail, new Object[]{address});
        } else if (Intrinsics.areEqual(state, "error")) {
            lastError = TgProxyBridge.INSTANCE.getLastError();
            if (lastError == null) {
                lastError = "";
            }
        } else {
            lastError = address;
        }
        textView2.setText(lastError);
        boolean running = Intrinsics.areEqual(state, TgProxyBridge.STATE_RUNNING) || Intrinsics.areEqual(state, TgProxyBridge.STATE_STARTING);
        ActivityTgProxyBinding activityTgProxyBinding4 = this.binding;
        if (activityTgProxyBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityTgProxyBinding2 = activityTgProxyBinding4;
        }
        activityTgProxyBinding2.startStopButton.setText(running ? R.string.tg_proxy_stop : R.string.tg_proxy_start);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void poll() {
        if (!this.polling && TgProxyRuntime.INSTANCE.isStarted()) {
            this.polling = true;
            boolean running = Intrinsics.areEqual(TgProxyBridge.INSTANCE.getState(), TgProxyBridge.STATE_RUNNING);
            BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), EmptyCoroutineContext.INSTANCE, CoroutineStart.DEFAULT, new AnonymousClass1(running, this, null));
        }
    }

    /* JADX INFO: renamed from: io.github.romanvht.byedpi.tgproxy.TgProxyActivity$poll$1, reason: invalid class name */
    /* JADX INFO: compiled from: TgProxyActivity.kt */
    @DebugMetadata(c = "io.github.romanvht.byedpi.tgproxy.TgProxyActivity$poll$1", f = "TgProxyActivity.kt", i = {1}, l = {ItemTouchHelper.Callback.DEFAULT_SWIPE_ANIMATION_DURATION, 254}, m = "invokeSuspend", n = {"batch"}, s = {"L$0"})
    static final class AnonymousClass1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        final /* synthetic */ boolean $running;
        Object L$0;
        int label;
        final /* synthetic */ TgProxyActivity this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        AnonymousClass1(boolean z, TgProxyActivity tgProxyActivity, Continuation continuation) {
            super(2, continuation);
            this.$running = z;
            this.this$0 = tgProxyActivity;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation create(Object obj, Continuation<?> continuation) {
            return new AnonymousClass1(this.$running, this.this$0, continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation continuation) {
            return ((AnonymousClass1) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:20:0x004b A[Catch: all -> 0x0021, Exception -> 0x0023, TryCatch #2 {Exception -> 0x0023, all -> 0x0021, blocks: (B:7:0x0017, B:24:0x0068, B:26:0x006d, B:28:0x0075, B:8:0x001c, B:18:0x0045, B:20:0x004b, B:15:0x0029), top: B:34:0x0008 }] */
        /* JADX WARN: Code duplicated, block: B:22:0x0066 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:23:0x0067  */
        /* JADX WARN: Code duplicated, block: B:26:0x006d A[Catch: all -> 0x0021, Exception -> 0x0023, PHI: r1 r2
  0x006d: PHI (r1v8 'batch' io.github.romanvht.byedpi.tgproxy.TgProxyRuntime$LogBatch) = 
  (r1v6 'batch' io.github.romanvht.byedpi.tgproxy.TgProxyRuntime$LogBatch)
  (r1v9 'batch' io.github.romanvht.byedpi.tgproxy.TgProxyRuntime$LogBatch)
 binds: [B:19:0x0049, B:24:0x0068] A[DONT_GENERATE, DONT_INLINE]
  0x006d: PHI (r2v4 'stats' io.github.romanvht.byedpi.tgproxy.TgProxyRuntime$Stats) = 
  (r2v0 'stats' io.github.romanvht.byedpi.tgproxy.TgProxyRuntime$Stats)
  (r2v6 'stats' io.github.romanvht.byedpi.tgproxy.TgProxyRuntime$Stats)
 binds: [B:19:0x0049, B:24:0x0068] A[DONT_GENERATE, DONT_INLINE], TryCatch #2 {Exception -> 0x0023, all -> 0x0021, blocks: (B:7:0x0017, B:24:0x0068, B:26:0x006d, B:28:0x0075, B:8:0x001c, B:18:0x0045, B:20:0x004b, B:15:0x0029), top: B:34:0x0008 }] */
        /* JADX WARN: Code duplicated, block: B:28:0x0075 A[Catch: all -> 0x0021, Exception -> 0x0023, TRY_LEAVE, TryCatch #2 {Exception -> 0x0023, all -> 0x0021, blocks: (B:7:0x0017, B:24:0x0068, B:26:0x006d, B:28:0x0075, B:8:0x001c, B:18:0x0045, B:20:0x004b, B:15:0x0029), top: B:34:0x0008 }] */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object $result) {
            Object objWithContext;
            TgProxyRuntime.LogBatch batch;
            Object objWithContext2;
            TgProxyRuntime.LogBatch batch2;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            TgProxyRuntime.Stats stats = null;
            try {
                switch (this.label) {
                    case 0:
                        ResultKt.throwOnFailure($result);
                        this.label = 1;
                        objWithContext = BuildersKt.withContext(Dispatchers.getIO(), new TgProxyActivity$poll$1$batch$1(this.this$0, null), this);
                        if (objWithContext == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        batch = (TgProxyRuntime.LogBatch) objWithContext;
                        if (this.$running) {
                            this.L$0 = batch;
                            this.label = 2;
                            objWithContext2 = BuildersKt.withContext(Dispatchers.getIO(), new TgProxyActivity$poll$1$stats$1(null), this);
                            if (objWithContext2 == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                            batch2 = batch;
                            stats = (TgProxyRuntime.Stats) objWithContext2;
                            batch = batch2;
                            this.this$0.appendLogs(batch);
                            if (stats != null) {
                                this.this$0.updateStats(stats);
                            }
                            break;
                        } else {
                            this.this$0.appendLogs(batch);
                            if (stats != null) {
                                this.this$0.updateStats(stats);
                            }
                            break;
                        }
                    case 1:
                        ResultKt.throwOnFailure($result);
                        objWithContext = $result;
                        batch = (TgProxyRuntime.LogBatch) objWithContext;
                        if (this.$running) {
                            this.L$0 = batch;
                            this.label = 2;
                            objWithContext2 = BuildersKt.withContext(Dispatchers.getIO(), new TgProxyActivity$poll$1$stats$1(null), this);
                            if (objWithContext2 == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                            batch2 = batch;
                            stats = (TgProxyRuntime.Stats) objWithContext2;
                            batch = batch2;
                            this.this$0.appendLogs(batch);
                            if (stats != null) {
                                this.this$0.updateStats(stats);
                            }
                            break;
                        } else {
                            this.this$0.appendLogs(batch);
                            if (stats != null) {
                                this.this$0.updateStats(stats);
                            }
                            break;
                        }
                    case 2:
                        batch2 = (TgProxyRuntime.LogBatch) this.L$0;
                        ResultKt.throwOnFailure($result);
                        objWithContext2 = $result;
                        stats = (TgProxyRuntime.Stats) objWithContext2;
                        batch = batch2;
                        this.this$0.appendLogs(batch);
                        if (stats != null) {
                            this.this$0.updateStats(stats);
                            break;
                        }
                        return Unit.INSTANCE;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
            } catch (Exception e) {
            } finally {
                this.this$0.polling = false;
            }
            return Unit.INSTANCE;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void appendLogs(TgProxyRuntime.LogBatch batch) {
        ActivityTgProxyBinding activityTgProxyBinding;
        if (batch == null) {
            return;
        }
        this.nextLogId = Math.max(this.nextLogId, batch.getNext());
        if (batch.getItems().isEmpty()) {
            return;
        }
        SimpleDateFormat formatter = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
        Iterator<TgProxyRuntime.LogEntry> it = batch.getItems().iterator();
        while (true) {
            activityTgProxyBinding = null;
            if (!it.hasNext()) {
                break;
            }
            TgProxyRuntime.LogEntry entry = it.next();
            String prefix = formatter.format(new Date(entry.getT())) + ' ' + StringsKt.padEnd(StringsKt.take(entry.getLevel(), 5), 5, ' ') + ' ';
            Iterator it2 = java.util.Arrays.asList(entry.getMsg().split("\n")).iterator();
            while (it2.hasNext()) {
                this.logLines.add(StringsKt.take(prefix + ((String) it2.next()), 600));
            }
        }
        while (this.logLines.size() > MAX_LOG_LINES) {
            this.logLines.remove(0);
        }
        ActivityTgProxyBinding activityTgProxyBinding2 = this.binding;
        if (activityTgProxyBinding2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityTgProxyBinding = activityTgProxyBinding2;
        }
        activityTgProxyBinding.logsText.setText(TextUtils.join("\n", this.logLines));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void updateStats(TgProxyRuntime.Stats stats) {
        ActivityTgProxyBinding activityTgProxyBinding = this.binding;
        if (activityTgProxyBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityTgProxyBinding = null;
        }
        activityTgProxyBinding.statsText.setText(getString(R.string.tg_proxy_stats_format, new Object[]{Long.valueOf(stats.getConnectionsTotal()), Long.valueOf(stats.getConnectionsActive()), Long.valueOf(stats.getConnectionsWs()), formatBytes(stats.getBytesUp()), formatBytes(stats.getBytesDown()), formatDuration(stats.getUptime())}));
    }

    private final String formatBytes(long value) {
        double result = value;
        String[] units = {"B", "KB", "MB", "GB", "TB"};
        int index = 0;
        while (result >= 1024.0d && index < ArraysKt.getLastIndex(units)) {
            result /= (double) 1024;
            index++;
        }
        if (index == 0) {
            return value + ' ' + units[0];
        }
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format(Locale.US, "%.1f %s", Arrays.copyOf(new Object[]{Double.valueOf(result), units[index]}, 2));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return str;
    }

    private final String formatDuration(long seconds) {
        long j = 3600;
        long hours = seconds / j;
        long j2 = 60;
        long minutes = (seconds % j) / j2;
        long secs = seconds % j2;
        if (hours > 0) {
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            String str = String.format(Locale.US, "%d:%02d:%02d", Arrays.copyOf(new Object[]{Long.valueOf(hours), Long.valueOf(minutes), Long.valueOf(secs)}, 3));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            return str;
        }
        StringCompanionObject stringCompanionObject2 = StringCompanionObject.INSTANCE;
        String str2 = String.format(Locale.US, "%d:%02d", Arrays.copyOf(new Object[]{Long.valueOf(minutes), Long.valueOf(secs)}, 2));
        Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
        return str2;
    }
}
