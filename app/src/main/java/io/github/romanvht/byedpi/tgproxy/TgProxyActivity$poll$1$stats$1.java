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
import kotlinx.coroutines.CoroutineScope;

/* JADX INFO: compiled from: TgProxyActivity.kt */
/* JADX INFO: loaded from: classes8.dex */
@DebugMetadata(c = "io.github.romanvht.byedpi.tgproxy.TgProxyActivity$poll$1$stats$1", f = "TgProxyActivity.kt", i = {}, l = {}, m = "invokeSuspend", n = {}, s = {})
final class TgProxyActivity$poll$1$stats$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super TgProxyRuntime.Stats>, Object> {
    int label;

    TgProxyActivity$poll$1$stats$1(Continuation continuation) {
        super(2, continuation);
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation create(Object obj, Continuation<?> continuation) {
        return new TgProxyActivity$poll$1$stats$1(continuation);
    }

    @Override // kotlin.jvm.functions.Function2
    public final Object invoke(CoroutineScope coroutineScope, Continuation continuation) {
        return ((TgProxyActivity$poll$1$stats$1) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Object invokeSuspend(Object $result) {
        IntrinsicsKt.getCOROUTINE_SUSPENDED();
        switch (this.label) {
            case 0:
                ResultKt.throwOnFailure($result);
                return TgProxyRuntime.INSTANCE.stats();
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
    }
}
