package io.github.romanvht.byedpi.tgproxy;

import androidx.constraintlayout.widget.ConstraintLayout;
import io.github.romanvht.byedpi.databinding.ActivityTgProxyBinding;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;

/* JADX INFO: compiled from: TgProxyActivity.kt */
/* JADX INFO: loaded from: classes8.dex */
@DebugMetadata(c = "io.github.romanvht.byedpi.tgproxy.TgProxyActivity$setupListeners$4$1", f = "TgProxyActivity.kt", i = {}, l = {112}, m = "invokeSuspend", n = {}, s = {})
final class TgProxyActivity$setupListeners$4$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
    int label;
    final /* synthetic */ TgProxyActivity this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    TgProxyActivity$setupListeners$4$1(TgProxyActivity tgProxyActivity, Continuation continuation) {
        super(2, continuation);
        this.this$0 = tgProxyActivity;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation create(Object obj, Continuation<?> continuation) {
        return new TgProxyActivity$setupListeners$4$1(this.this$0, continuation);
    }

    @Override // kotlin.jvm.functions.Function2
    public final Object invoke(CoroutineScope coroutineScope, Continuation continuation) {
        return ((TgProxyActivity$setupListeners$4$1) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Object invokeSuspend(Object $result) {
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        ActivityTgProxyBinding activityTgProxyBinding = null;
        switch (this.label) {
            case 0:
                ResultKt.throwOnFailure($result);
                if (TgProxyRuntime.INSTANCE.isStarted()) {
                    this.label = 1;
                    if (BuildersKt.withContext(Dispatchers.getIO(), new AnonymousClass1(null), this) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                }
                break;
            case 1:
                ResultKt.throwOnFailure($result);
                break;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
        this.this$0.logLines.clear();
        this.this$0.nextLogId = 0L;
        ActivityTgProxyBinding activityTgProxyBinding2 = this.this$0.binding;
        if (activityTgProxyBinding2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityTgProxyBinding = activityTgProxyBinding2;
        }
        activityTgProxyBinding.logsText.setText("");
        return Unit.INSTANCE;
    }

    /* JADX INFO: renamed from: io.github.romanvht.byedpi.tgproxy.TgProxyActivity$setupListeners$4$1$1, reason: invalid class name */
    /* JADX INFO: compiled from: TgProxyActivity.kt */
    @DebugMetadata(c = "io.github.romanvht.byedpi.tgproxy.TgProxyActivity$setupListeners$4$1$1", f = "TgProxyActivity.kt", i = {}, l = {}, m = "invokeSuspend", n = {}, s = {})
    static final class AnonymousClass1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        int label;

        AnonymousClass1(Continuation continuation) {
            super(2, continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation create(Object obj, Continuation<?> continuation) {
            return new AnonymousClass1(continuation);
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
                    TgProxyRuntime.INSTANCE.clearLogs();
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }
    }
}
