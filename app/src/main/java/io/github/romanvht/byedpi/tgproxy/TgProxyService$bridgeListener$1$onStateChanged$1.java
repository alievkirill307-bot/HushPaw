package io.github.romanvht.byedpi.tgproxy;

import androidx.constraintlayout.widget.ConstraintLayout;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.DelayKt;

/* JADX INFO: compiled from: TgProxyService.kt */
/* JADX INFO: loaded from: classes8.dex */
@DebugMetadata(c = "io.github.romanvht.byedpi.tgproxy.TgProxyService$bridgeListener$1$onStateChanged$1", f = "TgProxyService.kt", i = {}, l = {62}, m = "invokeSuspend", n = {}, s = {})
final class TgProxyService$bridgeListener$1$onStateChanged$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
    int label;
    final /* synthetic */ TgProxyService this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    TgProxyService$bridgeListener$1$onStateChanged$1(TgProxyService tgProxyService, Continuation continuation) {
        super(2, continuation);
        this.this$0 = tgProxyService;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation create(Object obj, Continuation<?> continuation) {
        return new TgProxyService$bridgeListener$1$onStateChanged$1(this.this$0, continuation);
    }

    @Override // kotlin.jvm.functions.Function2
    public final Object invoke(CoroutineScope coroutineScope, Continuation continuation) {
        return ((TgProxyService$bridgeListener$1$onStateChanged$1) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Object invokeSuspend(Object $result) {
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        switch (this.label) {
            case 0:
                ResultKt.throwOnFailure($result);
                this.label = 1;
                if (DelayKt.delay(4000L, this) == coroutine_suspended) {
                    return coroutine_suspended;
                }
                break;
            case 1:
                ResultKt.throwOnFailure($result);
                break;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
        if (Intrinsics.areEqual(TgProxyBridge.INSTANCE.getState(), "error")) {
            this.this$0.stopForegroundAndSelf(true);
        }
        return Unit.INSTANCE;
    }
}
