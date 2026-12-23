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
@DebugMetadata(c = "io.github.romanvht.byedpi.tgproxy.TgProxyActivity$poll$1$batch$1", f = "TgProxyActivity.kt", i = {}, l = {}, m = "invokeSuspend", n = {}, s = {})
final class TgProxyActivity$poll$1$batch$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super TgProxyRuntime.LogBatch>, Object> {
    int label;
    final /* synthetic */ TgProxyActivity this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    TgProxyActivity$poll$1$batch$1(TgProxyActivity tgProxyActivity, Continuation continuation) {
        super(2, continuation);
        this.this$0 = tgProxyActivity;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation create(Object obj, Continuation<?> continuation) {
        return new TgProxyActivity$poll$1$batch$1(this.this$0, continuation);
    }

    @Override // kotlin.jvm.functions.Function2
    public final Object invoke(CoroutineScope coroutineScope, Continuation continuation) {
        return ((TgProxyActivity$poll$1$batch$1) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Object invokeSuspend(Object $result) {
        IntrinsicsKt.getCOROUTINE_SUSPENDED();
        switch (this.label) {
            case 0:
                ResultKt.throwOnFailure($result);
                return TgProxyRuntime.INSTANCE.logs(this.this$0.nextLogId, 100);
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
    }
}
