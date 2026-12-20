.class public final Lcom/rgbotz/tv/MainActivity;
.super Lcom/rgbotz/tv/BaseActivity;
.source "MainActivity.kt"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Lcom/rgbotz/tv/MainActivity$WhenMappings;
    }
.end annotation

.annotation system Ldalvik/annotation/SourceDebugExtension;
    value = "SMAP\nMainActivity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MainActivity.kt\ncom/rgbotz/tv/MainActivity\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,119:1\n1863#2,2:120\n1863#2,2:122\n774#2:125\n865#2,2:126\n1#3:124\n*S KotlinDebug\n*F\n+ 1 MainActivity.kt\ncom/rgbotz/tv/MainActivity\n*L\n37#1:120,2\n49#1:122,2\n83#1:125\n83#1:126,2\n*E\n"
.end annotation

.annotation runtime Lkotlin/Metadata;
    d1 = {
        "\u0000J\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0008\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\u0008\u0002\n\u0002\u0018\u0002\n\u0002\u0008\u0005\u0018\u00002\u00020\u0001B\u0007\u00a2\u0006\u0004\u0008\u0002\u0010\u0003J\u0012\u0010\u0016\u001a\u00020\u00112\u0008\u0010\u0017\u001a\u0004\u0018\u00010\u0018H\u0014J\u0008\u0010\u0019\u001a\u00020\u0011H\u0014J\u0008\u0010\u001a\u001a\u00020\u0011H\u0014J\u0008\u0010\u001b\u001a\u00020\u0011H\u0014J\u0008\u0010\u001c\u001a\u00020\u0011H\u0002R\u0014\u0010\u0004\u001a\u00020\u00058BX\u0082\u0004\u00a2\u0006\u0006\u001a\u0004\u0008\u0006\u0010\u0007R\u000e\u0010\u0008\u001a\u00020\tX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000c\u001a\u00020\u000bX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0010X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\"\u0010\u0012\u001a\u0016\u0012\u0004\u0012\u00020\u0014\u0012\u0006\u0012\u0004\u0018\u00010\u0015\u0012\u0004\u0012\u00020\u00110\u0013X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001d"
    }
    d2 = {
        "Lcom/rgbotz/tv/MainActivity;",
        "Lcom/rgbotz/tv/BaseActivity;",
        "<init>",
        "()V",
        "app",
        "Lcom/rgbotz/tv/App;",
        "getApp",
        "()Lcom/rgbotz/tv/App;",
        "recent",
        "Landroidx/recyclerview/widget/RecyclerView;",
        "status",
        "Landroid/widget/TextView;",
        "empty",
        "adapter",
        "Lcom/rgbotz/tv/RowAdapter;",
        "libListener",
        "Lkotlin/Function0;",
        "",
        "stListener",
        "Lkotlin/Function2;",
        "Lcom/rgbotz/tv/core/TdStatus;",
        "",
        "onCreate",
        "savedInstanceState",
        "Landroid/os/Bundle;",
        "onResume",
        "onPause",
        "onDestroy",
        "render",
        "app_release"
    }
    k = 0x1
    mv = {
        0x2,
        0x0,
        0x0
    }
    xi = 0x30
.end annotation


# instance fields
.field private final adapter:Lcom/rgbotz/tv/RowAdapter;

.field private empty:Landroid/widget/TextView;

.field private final libListener:Lkotlin/jvm/functions/Function0;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlin/jvm/functions/Function0<",
            "Lkotlin/Unit;",
            ">;"
        }
    .end annotation
.end field

.field private recent:Landroidx/recyclerview/widget/RecyclerView;

.field private final stListener:Lkotlin/jvm/functions/Function2;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlin/jvm/functions/Function2<",
            "Lcom/rgbotz/tv/core/TdStatus;",
            "Ljava/lang/String;",
            "Lkotlin/Unit;",
            ">;"
        }
    .end annotation
.end field

.field private status:Landroid/widget/TextView;


# direct methods
.method public static synthetic $r8$lambda$1tbXE7POSWxmnECmS5x8nZib6NY(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V
    .locals 0

    invoke-static {p0, p1}, Lcom/rgbotz/tv/MainActivity;->onCreate$lambda$12(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$AVWbrFWXZYkDPSSwIxugARqvy5k(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V
    .locals 0

    invoke-static {p0, p1}, Lcom/rgbotz/tv/MainActivity;->onCreate$lambda$7(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$DzrkXXEfcAJo_VADBU9rxRpCh_A(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V
    .locals 0

    invoke-static {p0, p1}, Lcom/rgbotz/tv/MainActivity;->onCreate$lambda$11(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$HNTGFcYuiJwp0UocKHljGPafYHs(Lcom/rgbotz/tv/MainActivity;Lcom/rgbotz/tv/core/Item;)Lkotlin/Unit;
    .locals 0

    invoke-static {p0, p1}, Lcom/rgbotz/tv/MainActivity;->adapter$lambda$0(Lcom/rgbotz/tv/MainActivity;Lcom/rgbotz/tv/core/Item;)Lkotlin/Unit;

    move-result-object p0

    return-object p0
.end method

.method public static synthetic $r8$lambda$KvbvLVwYSrWyrs82lYysHjjQLWs(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V
    .locals 0

    invoke-static {p0, p1}, Lcom/rgbotz/tv/MainActivity;->onCreate$lambda$6(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$Nd5Cea28ZNn4YWgcj2bIbZ8BkTk(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V
    .locals 0

    invoke-static {p0, p1}, Lcom/rgbotz/tv/MainActivity;->onCreate$lambda$8(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$asdUO4qJwm7wrM4jwRpn6XEiT30(Lcom/rgbotz/tv/MainActivity;)V
    .locals 0

    invoke-static {p0}, Lcom/rgbotz/tv/MainActivity;->stListener$lambda$4$lambda$3(Lcom/rgbotz/tv/MainActivity;)V

    return-void
.end method

.method public static synthetic $r8$lambda$hT28Ow6ho-BKIxREF0BY-FwaUaU(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V
    .locals 0

    invoke-static {p0, p1}, Lcom/rgbotz/tv/MainActivity;->onCreate$lambda$9(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$i2RFtr0WQjT0tuFzAUS-rHpgY1Q(Lcom/rgbotz/tv/MainActivity;)Lkotlin/Unit;
    .locals 0

    invoke-static {p0}, Lcom/rgbotz/tv/MainActivity;->libListener$lambda$2(Lcom/rgbotz/tv/MainActivity;)Lkotlin/Unit;

    move-result-object p0

    return-object p0
.end method

.method public static synthetic $r8$lambda$id6BAWVFgLadF5abB55bmkKxgMc(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V
    .locals 0

    invoke-static {p0, p1}, Lcom/rgbotz/tv/MainActivity;->onCreate$lambda$13(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$nnKEIPaJykZ1kATw2a-XmUrMgEk(Lcom/rgbotz/tv/MainActivity;)V
    .locals 0

    invoke-static {p0}, Lcom/rgbotz/tv/MainActivity;->libListener$lambda$2$lambda$1(Lcom/rgbotz/tv/MainActivity;)V

    return-void
.end method

.method public static synthetic $r8$lambda$sZbKOPmhOk-3M3L1gkQO3MBCwiY(Lcom/rgbotz/tv/MainActivity;Lcom/rgbotz/tv/core/TdStatus;Ljava/lang/String;)Lkotlin/Unit;
    .locals 0

    invoke-static {p0, p1, p2}, Lcom/rgbotz/tv/MainActivity;->stListener$lambda$4(Lcom/rgbotz/tv/MainActivity;Lcom/rgbotz/tv/core/TdStatus;Ljava/lang/String;)Lkotlin/Unit;

    move-result-object p0

    return-object p0
.end method

.method public static synthetic $r8$lambda$tf8-tNpX6SuxQpyvQ1lrn271P-w(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V
    .locals 0

    invoke-static {p0, p1}, Lcom/rgbotz/tv/MainActivity;->onCreate$lambda$10(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V

    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 17
    invoke-direct {p0}, Lcom/rgbotz/tv/BaseActivity;-><init>()V

    .line 22
    new-instance v0, Lcom/rgbotz/tv/RowAdapter;

    new-instance v1, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda4;

    invoke-direct {v1, p0}, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda4;-><init>(Lcom/rgbotz/tv/MainActivity;)V

    invoke-direct {v0, v1}, Lcom/rgbotz/tv/RowAdapter;-><init>(Lkotlin/jvm/functions/Function1;)V

    iput-object v0, p0, Lcom/rgbotz/tv/MainActivity;->adapter:Lcom/rgbotz/tv/RowAdapter;

    .line 23
    new-instance v0, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda5;

    invoke-direct {v0, p0}, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda5;-><init>(Lcom/rgbotz/tv/MainActivity;)V

    iput-object v0, p0, Lcom/rgbotz/tv/MainActivity;->libListener:Lkotlin/jvm/functions/Function0;

    .line 24
    new-instance v0, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda6;

    invoke-direct {v0, p0}, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda6;-><init>(Lcom/rgbotz/tv/MainActivity;)V

    iput-object v0, p0, Lcom/rgbotz/tv/MainActivity;->stListener:Lkotlin/jvm/functions/Function2;

    return-void
.end method

.method private static final adapter$lambda$0(Lcom/rgbotz/tv/MainActivity;Lcom/rgbotz/tv/core/Item;)Lkotlin/Unit;
    .locals 7

    const-string v0, "it"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 22
    sget-object v1, Lcom/rgbotz/tv/Nav;->INSTANCE:Lcom/rgbotz/tv/Nav;

    move-object v2, p0

    check-cast v2, Landroid/app/Activity;

    const/4 v5, 0x4

    const/4 v6, 0x0

    const/4 v4, 0x0

    move-object v3, p1

    invoke-static/range {v1 .. v6}, Lcom/rgbotz/tv/Nav;->open$default(Lcom/rgbotz/tv/Nav;Landroid/app/Activity;Lcom/rgbotz/tv/core/Item;Ljava/util/List;ILjava/lang/Object;)V

    sget-object p0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object p0
.end method

.method private final getApp()Lcom/rgbotz/tv/App;
    .locals 1

    .line 18
    sget-object v0, Lcom/rgbotz/tv/App;->Companion:Lcom/rgbotz/tv/App$Companion;

    invoke-virtual {v0}, Lcom/rgbotz/tv/App$Companion;->getInst()Lcom/rgbotz/tv/App;

    move-result-object v0

    return-object v0
.end method

.method private static final libListener$lambda$2(Lcom/rgbotz/tv/MainActivity;)Lkotlin/Unit;
    .locals 1

    .line 23
    new-instance v0, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda0;

    invoke-direct {v0, p0}, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda0;-><init>(Lcom/rgbotz/tv/MainActivity;)V

    invoke-virtual {p0, v0}, Lcom/rgbotz/tv/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V

    sget-object p0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object p0
.end method

.method private static final libListener$lambda$2$lambda$1(Lcom/rgbotz/tv/MainActivity;)V
    .locals 0

    .line 23
    invoke-direct {p0}, Lcom/rgbotz/tv/MainActivity;->render()V

    return-void
.end method

.method private static final onCreate$lambda$10(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V
    .locals 2

    .line 43
    move-object p1, p0

    check-cast p1, Landroid/content/Context;

    const-string v0, "\u27f3 Storage refresh ho raha hai\u2026"

    check-cast v0, Ljava/lang/CharSequence;

    const/4 v1, 0x0

    invoke-static {p1, v0, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p1

    invoke-virtual {p1}, Landroid/widget/Toast;->show()V

    .line 44
    invoke-direct {p0}, Lcom/rgbotz/tv/MainActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object p0

    invoke-virtual {p0}, Lcom/rgbotz/tv/App;->refreshSoon()V

    return-void
.end method

.method private static final onCreate$lambda$11(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V
    .locals 6

    .line 46
    sget-object v0, Lcom/rgbotz/tv/Nav;->INSTANCE:Lcom/rgbotz/tv/Nav;

    move-object v1, p0

    check-cast v1, Landroid/content/Context;

    const/4 v4, 0x4

    const/4 v5, 0x0

    const-string v2, "search"

    const/4 v3, 0x0

    invoke-static/range {v0 .. v5}, Lcom/rgbotz/tv/Nav;->browse$default(Lcom/rgbotz/tv/Nav;Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;ILjava/lang/Object;)V

    return-void
.end method

.method private static final onCreate$lambda$12(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V
    .locals 6

    .line 47
    sget-object v0, Lcom/rgbotz/tv/Nav;->INSTANCE:Lcom/rgbotz/tv/Nav;

    move-object v1, p0

    check-cast v1, Landroid/content/Context;

    const/4 v4, 0x4

    const/4 v5, 0x0

    const-string v2, "folders"

    const/4 v3, 0x0

    invoke-static/range {v0 .. v5}, Lcom/rgbotz/tv/Nav;->browse$default(Lcom/rgbotz/tv/Nav;Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;ILjava/lang/Object;)V

    return-void
.end method

.method private static final onCreate$lambda$13(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V
    .locals 2

    .line 48
    new-instance p1, Landroid/content/Intent;

    move-object v0, p0

    check-cast v0, Landroid/content/Context;

    const-class v1, Lcom/rgbotz/tv/SettingsActivity;

    invoke-direct {p1, v0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    invoke-virtual {p0, p1}, Lcom/rgbotz/tv/MainActivity;->startActivity(Landroid/content/Intent;)V

    return-void
.end method

.method private static final onCreate$lambda$6(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V
    .locals 6

    .line 38
    sget-object v0, Lcom/rgbotz/tv/Nav;->INSTANCE:Lcom/rgbotz/tv/Nav;

    move-object v1, p0

    check-cast v1, Landroid/content/Context;

    const/4 v4, 0x4

    const/4 v5, 0x0

    const-string v2, "videos"

    const/4 v3, 0x0

    invoke-static/range {v0 .. v5}, Lcom/rgbotz/tv/Nav;->browse$default(Lcom/rgbotz/tv/Nav;Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;ILjava/lang/Object;)V

    return-void
.end method

.method private static final onCreate$lambda$7(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V
    .locals 2

    .line 39
    new-instance p1, Landroid/content/Intent;

    move-object v0, p0

    check-cast v0, Landroid/content/Context;

    const-class v1, Lcom/rgbotz/tv/MusicActivity;

    invoke-direct {p1, v0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    invoke-virtual {p0, p1}, Lcom/rgbotz/tv/MainActivity;->startActivity(Landroid/content/Intent;)V

    return-void
.end method

.method private static final onCreate$lambda$8(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V
    .locals 6

    .line 40
    sget-object v0, Lcom/rgbotz/tv/Nav;->INSTANCE:Lcom/rgbotz/tv/Nav;

    move-object v1, p0

    check-cast v1, Landroid/content/Context;

    const/4 v4, 0x4

    const/4 v5, 0x0

    const-string v2, "photos"

    const/4 v3, 0x0

    invoke-static/range {v0 .. v5}, Lcom/rgbotz/tv/Nav;->browse$default(Lcom/rgbotz/tv/Nav;Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;ILjava/lang/Object;)V

    return-void
.end method

.method private static final onCreate$lambda$9(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V
    .locals 2

    .line 41
    new-instance p1, Landroid/content/Intent;

    move-object v0, p0

    check-cast v0, Landroid/content/Context;

    const-class v1, Lcom/rgbotz/tv/LiveTvActivity;

    invoke-direct {p1, v0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    invoke-virtual {p0, p1}, Lcom/rgbotz/tv/MainActivity;->startActivity(Landroid/content/Intent;)V

    return-void
.end method

.method public static onIptvClick(Lcom/rgbotz/tv/MainActivity;Landroid/view/View;)V
    .locals 3

    new-instance v0, Landroid/content/Intent;

    move-object v1, p0

    check-cast v1, Landroid/content/Context;

    const-class v2, Lcom/rgbotz/tv/LiveTvActivity;

    invoke-direct {v0, v1, v2}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    const-string v1, "server"

    const/4 v2, 0x4

    invoke-virtual {v0, v1, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    invoke-virtual {p0, v0}, Lcom/rgbotz/tv/MainActivity;->startActivity(Landroid/content/Intent;)V

    return-void
.end method

.method private final render()V
    .locals 10

    .line 73
    invoke-direct {p0}, Lcom/rgbotz/tv/MainActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/App;->getLib()Lcom/rgbotz/tv/core/Library;

    move-result-object v0

    .line 74
    invoke-static {}, Lcom/rgbotz/tv/UiKt;->statusLine()Lkotlin/Pair;

    move-result-object v1

    invoke-virtual {v1}, Lkotlin/Pair;->component1()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/lang/String;

    invoke-virtual {v1}, Lkotlin/Pair;->component2()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Number;

    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    move-result v1

    .line 75
    iget-object v3, p0, Lcom/rgbotz/tv/MainActivity;->status:Landroid/widget/TextView;

    const/4 v4, 0x0

    if-nez v3, :cond_0

    const-string v3, "status"

    invoke-static {v3}, Lkotlin/jvm/internal/Intrinsics;->throwUninitializedPropertyAccessException(Ljava/lang/String;)V

    move-object v3, v4

    :cond_0
    check-cast v2, Ljava/lang/CharSequence;

    invoke-virtual {v3, v2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 76
    sget v2, Lcom/rgbotz/tv/R$id;->statusDot:I

    invoke-virtual {p0, v2}, Lcom/rgbotz/tv/MainActivity;->findViewById(I)Landroid/view/View;

    move-result-object v2

    check-cast v2, Landroid/widget/TextView;

    invoke-virtual {v2, v1}, Landroid/widget/TextView;->setTextColor(I)V

    .line 77
    sget-object v1, Lcom/rgbotz/tv/core/Kind;->VIDEO:Lcom/rgbotz/tv/core/Kind;

    invoke-virtual {v0, v1}, Lcom/rgbotz/tv/core/Library;->count(Lcom/rgbotz/tv/core/Kind;)I

    move-result v1

    sget-object v2, Lcom/rgbotz/tv/core/Kind;->AUDIO:Lcom/rgbotz/tv/core/Kind;

    invoke-virtual {v0, v2}, Lcom/rgbotz/tv/core/Library;->count(Lcom/rgbotz/tv/core/Kind;)I

    move-result v2

    sget-object v3, Lcom/rgbotz/tv/core/Kind;->PHOTO:Lcom/rgbotz/tv/core/Kind;

    invoke-virtual {v0, v3}, Lcom/rgbotz/tv/core/Library;->count(Lcom/rgbotz/tv/core/Kind;)I

    move-result v3

    .line 78
    sget v5, Lcom/rgbotz/tv/R$id;->nVideos:I

    invoke-virtual {p0, v5}, Lcom/rgbotz/tv/MainActivity;->findViewById(I)Landroid/view/View;

    move-result-object v5

    check-cast v5, Landroid/widget/TextView;

    sget-object v6, Lcom/rgbotz/tv/Fmt;->INSTANCE:Lcom/rgbotz/tv/Fmt;

    invoke-virtual {v6, v1}, Lcom/rgbotz/tv/Fmt;->count(I)Ljava/lang/String;

    move-result-object v1

    sget-object v6, Lcom/rgbotz/tv/core/Kind;->VIDEO:Lcom/rgbotz/tv/core/Kind;

    invoke-virtual {v0, v6}, Lcom/rgbotz/tv/core/Library;->totalSize(Lcom/rgbotz/tv/core/Kind;)J

    move-result-wide v6

    const-wide/16 v8, 0x0

    cmp-long v8, v6, v8

    const-string v9, ""

    if-lez v8, :cond_1

    sget-object v8, Lcom/rgbotz/tv/Fmt;->INSTANCE:Lcom/rgbotz/tv/Fmt;

    invoke-virtual {v8, v6, v7}, Lcom/rgbotz/tv/Fmt;->size(J)Ljava/lang/String;

    move-result-object v6

    new-instance v7, Ljava/lang/StringBuilder;

    const-string v8, " \u00b7 "

    invoke-direct {v7, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v7, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v6

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v6

    goto :goto_0

    :cond_1
    move-object v6, v9

    :goto_0
    new-instance v7, Ljava/lang/StringBuilder;

    invoke-direct {v7}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v7, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v7, " files"

    invoke-virtual {v1, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    check-cast v1, Ljava/lang/CharSequence;

    invoke-virtual {v5, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 79
    sget v1, Lcom/rgbotz/tv/R$id;->nMusic:I

    invoke-virtual {p0, v1}, Lcom/rgbotz/tv/MainActivity;->findViewById(I)Landroid/view/View;

    move-result-object v1

    check-cast v1, Landroid/widget/TextView;

    sget-object v5, Lcom/rgbotz/tv/Fmt;->INSTANCE:Lcom/rgbotz/tv/Fmt;

    invoke-virtual {v5, v2}, Lcom/rgbotz/tv/Fmt;->count(I)Ljava/lang/String;

    move-result-object v2

    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v5, " gaane"

    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    check-cast v2, Ljava/lang/CharSequence;

    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 80
    sget v1, Lcom/rgbotz/tv/R$id;->nPhotos:I

    invoke-virtual {p0, v1}, Lcom/rgbotz/tv/MainActivity;->findViewById(I)Landroid/view/View;

    move-result-object v1

    check-cast v1, Landroid/widget/TextView;

    sget-object v2, Lcom/rgbotz/tv/Fmt;->INSTANCE:Lcom/rgbotz/tv/Fmt;

    invoke-virtual {v2, v3}, Lcom/rgbotz/tv/Fmt;->count(I)Ljava/lang/String;

    move-result-object v2

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, " photos"

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    check-cast v2, Ljava/lang/CharSequence;

    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 81
    invoke-direct {p0}, Lcom/rgbotz/tv/MainActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object v1

    invoke-virtual {v1}, Lcom/rgbotz/tv/App;->getPrefs()Lcom/rgbotz/tv/Prefs;

    move-result-object v1

    invoke-virtual {v1}, Lcom/rgbotz/tv/Prefs;->getTvCount()I

    move-result v1

    .line 82
    sget v2, Lcom/rgbotz/tv/R$id;->nTV:I

    invoke-virtual {p0, v2}, Lcom/rgbotz/tv/MainActivity;->findViewById(I)Landroid/view/View;

    move-result-object v2

    check-cast v2, Landroid/widget/TextView;

    if-lez v1, :cond_2

    sget-object v3, Lcom/rgbotz/tv/Fmt;->INSTANCE:Lcom/rgbotz/tv/Fmt;

    invoke-virtual {v3, v1}, Lcom/rgbotz/tv/Fmt;->count(I)Ljava/lang/String;

    move-result-object v1

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v3, " channels live"

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    goto :goto_1

    :cond_2
    const-string v1, "Live darshan"

    :goto_1
    check-cast v1, Ljava/lang/CharSequence;

    invoke-virtual {v2, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 83
    invoke-virtual {v0}, Lcom/rgbotz/tv/core/Library;->items()Ljava/util/List;

    move-result-object v1

    check-cast v1, Ljava/lang/Iterable;

    .line 125
    new-instance v2, Ljava/util/ArrayList;

    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    check-cast v2, Ljava/util/Collection;

    .line 126
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :cond_3
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-eqz v3, :cond_4

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    move-object v5, v3

    check-cast v5, Lcom/rgbotz/tv/core/Item;

    .line 83
    invoke-virtual {v5}, Lcom/rgbotz/tv/core/Item;->getKind()Lcom/rgbotz/tv/core/Kind;

    move-result-object v5

    sget-object v6, Lcom/rgbotz/tv/core/Kind;->SUB:Lcom/rgbotz/tv/core/Kind;

    if-eq v5, v6, :cond_3

    .line 126
    invoke-interface {v2, v3}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_2

    .line 127
    :cond_4
    check-cast v2, Ljava/util/List;

    .line 125
    check-cast v2, Ljava/lang/Iterable;

    const/16 v1, 0x8

    .line 83
    invoke-static {v2, v1}, Lkotlin/collections/CollectionsKt;->take(Ljava/lang/Iterable;I)Ljava/util/List;

    move-result-object v2

    .line 84
    iget-object v3, p0, Lcom/rgbotz/tv/MainActivity;->adapter:Lcom/rgbotz/tv/RowAdapter;

    invoke-virtual {v3, v2}, Lcom/rgbotz/tv/RowAdapter;->set(Ljava/util/List;)V

    .line 85
    iget-object v3, p0, Lcom/rgbotz/tv/MainActivity;->empty:Landroid/widget/TextView;

    const-string v5, "empty"

    if-nez v3, :cond_5

    invoke-static {v5}, Lkotlin/jvm/internal/Intrinsics;->throwUninitializedPropertyAccessException(Ljava/lang/String;)V

    move-object v3, v4

    :cond_5
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    move-result v2

    if-eqz v2, :cond_6

    const/4 v1, 0x0

    :cond_6
    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setVisibility(I)V

    .line 86
    iget-object v1, p0, Lcom/rgbotz/tv/MainActivity;->empty:Landroid/widget/TextView;

    if-nez v1, :cond_7

    invoke-static {v5}, Lkotlin/jvm/internal/Intrinsics;->throwUninitializedPropertyAccessException(Ljava/lang/String;)V

    goto :goto_3

    :cond_7
    move-object v4, v1

    :goto_3
    invoke-direct {p0}, Lcom/rgbotz/tv/MainActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object v1

    invoke-virtual {v1}, Lcom/rgbotz/tv/App;->getTd()Lcom/rgbotz/tv/core/Td;

    move-result-object v1

    invoke-virtual {v1}, Lcom/rgbotz/tv/core/Td;->getStatus()Lcom/rgbotz/tv/core/TdStatus;

    move-result-object v1

    sget-object v2, Lcom/rgbotz/tv/MainActivity$WhenMappings;->$EnumSwitchMapping$0:[I

    invoke-virtual {v1}, Lcom/rgbotz/tv/core/TdStatus;->ordinal()I

    move-result v1

    aget v1, v2, v1

    const/4 v2, 0x1

    if-eq v1, v2, :cond_c

    const/4 v2, 0x2

    if-eq v1, v2, :cond_a

    const/4 v2, 0x3

    if-eq v1, v2, :cond_8

    .line 90
    const-string v0, "Telegram se connect ho raha hai\u2026"

    goto :goto_5

    .line 89
    :cond_8
    invoke-virtual {v0}, Lcom/rgbotz/tv/core/Library;->getScanning()Z

    move-result v0

    if-eqz v0, :cond_9

    const-string v0, "Channel padh raha hoon\u2026"

    goto :goto_5

    :cond_9
    const-string v0, "Channel me abhi koi video / gaana / photo nahi mila"

    goto :goto_5

    .line 88
    :cond_a
    invoke-direct {p0}, Lcom/rgbotz/tv/MainActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/App;->getTd()Lcom/rgbotz/tv/core/Td;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/core/Td;->getStatusMsg()Ljava/lang/String;

    move-result-object v0

    if-nez v0, :cond_b

    goto :goto_4

    :cond_b
    move-object v9, v0

    :goto_4
    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "Bot login nahi hua: "

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    goto :goto_5

    .line 87
    :cond_c
    const-string v0, "Telegram API ID abhi app me nahi hai. Wo milte hi library yahan dikhegi."

    .line 90
    :goto_5
    check-cast v0, Ljava/lang/CharSequence;

    .line 86
    invoke-virtual {v4, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    return-void
.end method

.method private static final stListener$lambda$4(Lcom/rgbotz/tv/MainActivity;Lcom/rgbotz/tv/core/TdStatus;Ljava/lang/String;)Lkotlin/Unit;
    .locals 0

    const-string p2, "<unused var>"

    invoke-static {p1, p2}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    new-instance p1, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda3;

    invoke-direct {p1, p0}, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda3;-><init>(Lcom/rgbotz/tv/MainActivity;)V

    invoke-virtual {p0, p1}, Lcom/rgbotz/tv/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V

    sget-object p0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object p0
.end method

.method private static final stListener$lambda$4$lambda$3(Lcom/rgbotz/tv/MainActivity;)V
    .locals 0

    .line 24
    invoke-direct {p0}, Lcom/rgbotz/tv/MainActivity;->render()V

    return-void
.end method


# virtual methods
.method protected onCreate(Landroid/os/Bundle;)V
    .locals 12

    .line 27
    invoke-super {p0, p1}, Lcom/rgbotz/tv/BaseActivity;->onCreate(Landroid/os/Bundle;)V

    .line 28
    sget p1, Lcom/rgbotz/tv/R$layout;->activity_main:I

    invoke-virtual {p0, p1}, Lcom/rgbotz/tv/MainActivity;->setContentView(I)V

    .line 29
    sget p1, Lcom/rgbotz/tv/R$id;->status:I

    invoke-virtual {p0, p1}, Lcom/rgbotz/tv/MainActivity;->findViewById(I)Landroid/view/View;

    move-result-object p1

    check-cast p1, Landroid/widget/TextView;

    iput-object p1, p0, Lcom/rgbotz/tv/MainActivity;->status:Landroid/widget/TextView;

    .line 30
    sget p1, Lcom/rgbotz/tv/R$id;->empty:I

    invoke-virtual {p0, p1}, Lcom/rgbotz/tv/MainActivity;->findViewById(I)Landroid/view/View;

    move-result-object p1

    check-cast p1, Landroid/widget/TextView;

    iput-object p1, p0, Lcom/rgbotz/tv/MainActivity;->empty:Landroid/widget/TextView;

    .line 31
    sget p1, Lcom/rgbotz/tv/R$id;->recent:I

    invoke-virtual {p0, p1}, Lcom/rgbotz/tv/MainActivity;->findViewById(I)Landroid/view/View;

    move-result-object p1

    check-cast p1, Landroidx/recyclerview/widget/RecyclerView;

    iput-object p1, p0, Lcom/rgbotz/tv/MainActivity;->recent:Landroidx/recyclerview/widget/RecyclerView;

    .line 32
    const-string v0, "recent"

    const/4 v1, 0x0

    if-nez p1, :cond_0

    invoke-static {v0}, Lkotlin/jvm/internal/Intrinsics;->throwUninitializedPropertyAccessException(Ljava/lang/String;)V

    move-object p1, v1

    :cond_0
    new-instance v2, Landroidx/recyclerview/widget/LinearLayoutManager;

    move-object v3, p0

    check-cast v3, Landroid/content/Context;

    invoke-direct {v2, v3}, Landroidx/recyclerview/widget/LinearLayoutManager;-><init>(Landroid/content/Context;)V

    check-cast v2, Landroidx/recyclerview/widget/RecyclerView$LayoutManager;

    invoke-virtual {p1, v2}, Landroidx/recyclerview/widget/RecyclerView;->setLayoutManager(Landroidx/recyclerview/widget/RecyclerView$LayoutManager;)V

    .line 33
    iget-object p1, p0, Lcom/rgbotz/tv/MainActivity;->recent:Landroidx/recyclerview/widget/RecyclerView;

    if-nez p1, :cond_1

    invoke-static {v0}, Lkotlin/jvm/internal/Intrinsics;->throwUninitializedPropertyAccessException(Ljava/lang/String;)V

    move-object p1, v1

    :cond_1
    iget-object v2, p0, Lcom/rgbotz/tv/MainActivity;->adapter:Lcom/rgbotz/tv/RowAdapter;

    check-cast v2, Landroidx/recyclerview/widget/RecyclerView$Adapter;

    invoke-virtual {p1, v2}, Landroidx/recyclerview/widget/RecyclerView;->setAdapter(Landroidx/recyclerview/widget/RecyclerView$Adapter;)V

    .line 34
    iget-object p1, p0, Lcom/rgbotz/tv/MainActivity;->recent:Landroidx/recyclerview/widget/RecyclerView;

    if-nez p1, :cond_2

    invoke-static {v0}, Lkotlin/jvm/internal/Intrinsics;->throwUninitializedPropertyAccessException(Ljava/lang/String;)V

    move-object p1, v1

    :cond_2
    invoke-virtual {p1, v1}, Landroidx/recyclerview/widget/RecyclerView;->setItemAnimator(Landroidx/recyclerview/widget/RecyclerView$ItemAnimator;)V

    const/4 p1, 0x4

    .line 36
    new-array v0, p1, [Ljava/lang/Integer;

    sget v1, Lcom/rgbotz/tv/R$id;->tileVideos:I

    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    const/4 v2, 0x0

    aput-object v1, v0, v2

    sget v1, Lcom/rgbotz/tv/R$id;->tileMusic:I

    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    const/4 v3, 0x1

    aput-object v1, v0, v3

    sget v1, Lcom/rgbotz/tv/R$id;->tilePhotos:I

    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    const/4 v4, 0x2

    aput-object v1, v0, v4

    sget v1, Lcom/rgbotz/tv/R$id;->tileTV:I

    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    const/4 v5, 0x3

    aput-object v1, v0, v5

    invoke-static {v0}, Lkotlin/collections/CollectionsKt;->listOf([Ljava/lang/Object;)Ljava/util/List;

    move-result-object v0

    .line 37
    check-cast v0, Ljava/lang/Iterable;

    .line 120
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v0

    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-eqz v1, :cond_3

    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Number;

    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    move-result v1

    .line 37
    invoke-virtual {p0, v1}, Lcom/rgbotz/tv/MainActivity;->findViewById(I)Landroid/view/View;

    move-result-object v7

    const-string v1, "clip"

    invoke-virtual {v7, v1}, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;

    move-result-object v1

    invoke-virtual {v1, v3}, Landroid/view/View;->setClipToOutline(Z)V

    sget-object v6, Lcom/rgbotz/tv/Focus;->INSTANCE:Lcom/rgbotz/tv/Focus;

    invoke-static {v7}, Lkotlin/jvm/internal/Intrinsics;->checkNotNull(Ljava/lang/Object;)V

    const/4 v10, 0x4

    const/4 v11, 0x0

    const v8, 0x3f866666    # 1.05f

    const/4 v9, 0x0

    invoke-static/range {v6 .. v11}, Lcom/rgbotz/tv/Focus;->grow$default(Lcom/rgbotz/tv/Focus;Landroid/view/View;FLkotlin/jvm/functions/Function1;ILjava/lang/Object;)V

    goto :goto_0

    .line 38
    :cond_3
    sget v0, Lcom/rgbotz/tv/R$id;->tileVideos:I

    invoke-virtual {p0, v0}, Lcom/rgbotz/tv/MainActivity;->findViewById(I)Landroid/view/View;

    move-result-object v0

    new-instance v1, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda7;

    invoke-direct {v1, p0}, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda7;-><init>(Lcom/rgbotz/tv/MainActivity;)V

    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 39
    sget v0, Lcom/rgbotz/tv/R$id;->tileMusic:I

    invoke-virtual {p0, v0}, Lcom/rgbotz/tv/MainActivity;->findViewById(I)Landroid/view/View;

    move-result-object v0

    new-instance v1, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda8;

    invoke-direct {v1, p0}, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda8;-><init>(Lcom/rgbotz/tv/MainActivity;)V

    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 40
    sget v0, Lcom/rgbotz/tv/R$id;->tilePhotos:I

    invoke-virtual {p0, v0}, Lcom/rgbotz/tv/MainActivity;->findViewById(I)Landroid/view/View;

    move-result-object v0

    new-instance v1, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda9;

    invoke-direct {v1, p0}, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda9;-><init>(Lcom/rgbotz/tv/MainActivity;)V

    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 41
    sget v0, Lcom/rgbotz/tv/R$id;->tileTV:I

    invoke-virtual {p0, v0}, Lcom/rgbotz/tv/MainActivity;->findViewById(I)Landroid/view/View;

    move-result-object v0

    new-instance v1, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda10;

    invoke-direct {v1, p0}, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda10;-><init>(Lcom/rgbotz/tv/MainActivity;)V

    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    sget v0, Lcom/rgbotz/tv/R$id;->iptvTile:I

    invoke-virtual {p0, v0}, Lcom/rgbotz/tv/MainActivity;->findViewById(I)Landroid/view/View;

    move-result-object v0

    new-instance v1, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda13;

    invoke-direct {v1, p0}, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda13;-><init>(Lcom/rgbotz/tv/MainActivity;)V

    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 42
    sget v0, Lcom/rgbotz/tv/R$id;->chipRefresh:I

    invoke-virtual {p0, v0}, Lcom/rgbotz/tv/MainActivity;->findViewById(I)Landroid/view/View;

    move-result-object v0

    new-instance v1, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda11;

    invoke-direct {v1, p0}, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda11;-><init>(Lcom/rgbotz/tv/MainActivity;)V

    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 46
    sget v0, Lcom/rgbotz/tv/R$id;->chipSearch:I

    invoke-virtual {p0, v0}, Lcom/rgbotz/tv/MainActivity;->findViewById(I)Landroid/view/View;

    move-result-object v0

    new-instance v1, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda12;

    invoke-direct {v1, p0}, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda12;-><init>(Lcom/rgbotz/tv/MainActivity;)V

    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 47
    sget v0, Lcom/rgbotz/tv/R$id;->chipFolders:I

    invoke-virtual {p0, v0}, Lcom/rgbotz/tv/MainActivity;->findViewById(I)Landroid/view/View;

    move-result-object v0

    new-instance v1, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda1;

    invoke-direct {v1, p0}, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda1;-><init>(Lcom/rgbotz/tv/MainActivity;)V

    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 48
    sget v0, Lcom/rgbotz/tv/R$id;->chipSettings:I

    invoke-virtual {p0, v0}, Lcom/rgbotz/tv/MainActivity;->findViewById(I)Landroid/view/View;

    move-result-object v0

    new-instance v1, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda2;

    invoke-direct {v1, p0}, Lcom/rgbotz/tv/MainActivity$$ExternalSyntheticLambda2;-><init>(Lcom/rgbotz/tv/MainActivity;)V

    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 49
    new-array p1, p1, [Ljava/lang/Integer;

    sget v0, Lcom/rgbotz/tv/R$id;->chipRefresh:I

    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    aput-object v0, p1, v2

    sget v0, Lcom/rgbotz/tv/R$id;->chipSearch:I

    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    aput-object v0, p1, v3

    sget v0, Lcom/rgbotz/tv/R$id;->chipFolders:I

    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    aput-object v0, p1, v4

    sget v0, Lcom/rgbotz/tv/R$id;->chipSettings:I

    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    aput-object v0, p1, v5

    invoke-static {p1}, Lkotlin/collections/CollectionsKt;->listOf([Ljava/lang/Object;)Ljava/util/List;

    move-result-object p1

    check-cast p1, Ljava/lang/Iterable;

    .line 122
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object p1

    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-eqz v0, :cond_4

    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Number;

    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    move-result v0

    .line 49
    sget-object v1, Lcom/rgbotz/tv/Focus;->INSTANCE:Lcom/rgbotz/tv/Focus;

    invoke-virtual {p0, v0}, Lcom/rgbotz/tv/MainActivity;->findViewById(I)Landroid/view/View;

    move-result-object v2

    const-string v0, "findViewById(...)"

    invoke-static {v2, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    const/4 v5, 0x4

    const/4 v6, 0x0

    const v3, 0x3f87ae14    # 1.06f

    const/4 v4, 0x0

    invoke-static/range {v1 .. v6}, Lcom/rgbotz/tv/Focus;->grow$default(Lcom/rgbotz/tv/Focus;Landroid/view/View;FLkotlin/jvm/functions/Function1;ILjava/lang/Object;)V

    goto :goto_1

    .line 50
    :cond_4
    sget p1, Lcom/rgbotz/tv/R$id;->tileVideos:I

    invoke-virtual {p0, p1}, Lcom/rgbotz/tv/MainActivity;->findViewById(I)Landroid/view/View;

    move-result-object p1

    invoke-virtual {p1}, Landroid/view/View;->requestFocus()Z

    return-void
.end method

.method protected onDestroy()V
    .locals 1

    .line 68
    invoke-super {p0}, Lcom/rgbotz/tv/BaseActivity;->onDestroy()V

    .line 69
    invoke-virtual {p0}, Lcom/rgbotz/tv/MainActivity;->isFinishing()Z

    move-result v0

    if-eqz v0, :cond_0

    invoke-direct {p0}, Lcom/rgbotz/tv/MainActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/App;->getStreams()Lcom/rgbotz/tv/core/Streams;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/core/Streams;->releaseAll()V

    sget-object v0, Lcom/rgbotz/tv/Thumbs;->INSTANCE:Lcom/rgbotz/tv/Thumbs;

    invoke-virtual {v0}, Lcom/rgbotz/tv/Thumbs;->clear()V

    :cond_0
    return-void
.end method

.method protected onPause()V
    .locals 2

    .line 62
    invoke-super {p0}, Lcom/rgbotz/tv/BaseActivity;->onPause()V

    .line 63
    invoke-direct {p0}, Lcom/rgbotz/tv/MainActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/App;->getLib()Lcom/rgbotz/tv/core/Library;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/core/Library;->getListeners()Ljava/util/concurrent/CopyOnWriteArrayList;

    move-result-object v0

    iget-object v1, p0, Lcom/rgbotz/tv/MainActivity;->libListener:Lkotlin/jvm/functions/Function0;

    invoke-virtual {v0, v1}, Ljava/util/concurrent/CopyOnWriteArrayList;->remove(Ljava/lang/Object;)Z

    .line 64
    invoke-direct {p0}, Lcom/rgbotz/tv/MainActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/App;->getTd()Lcom/rgbotz/tv/core/Td;

    move-result-object v0

    iget-object v1, p0, Lcom/rgbotz/tv/MainActivity;->stListener:Lkotlin/jvm/functions/Function2;

    invoke-virtual {v0, v1}, Lcom/rgbotz/tv/core/Td;->removeStatusListener(Lkotlin/jvm/functions/Function2;)V

    return-void
.end method

.method protected onResume()V
    .locals 2

    .line 55
    invoke-super {p0}, Lcom/rgbotz/tv/BaseActivity;->onResume()V

    .line 56
    invoke-direct {p0}, Lcom/rgbotz/tv/MainActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/App;->getLib()Lcom/rgbotz/tv/core/Library;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/core/Library;->getListeners()Ljava/util/concurrent/CopyOnWriteArrayList;

    move-result-object v0

    iget-object v1, p0, Lcom/rgbotz/tv/MainActivity;->libListener:Lkotlin/jvm/functions/Function0;

    invoke-virtual {v0, v1}, Ljava/util/concurrent/CopyOnWriteArrayList;->add(Ljava/lang/Object;)Z

    .line 57
    invoke-direct {p0}, Lcom/rgbotz/tv/MainActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/App;->getTd()Lcom/rgbotz/tv/core/Td;

    move-result-object v0

    iget-object v1, p0, Lcom/rgbotz/tv/MainActivity;->stListener:Lkotlin/jvm/functions/Function2;

    invoke-virtual {v0, v1}, Lcom/rgbotz/tv/core/Td;->addStatusListener(Lkotlin/jvm/functions/Function2;)V

    .line 58
    invoke-direct {p0}, Lcom/rgbotz/tv/MainActivity;->render()V

    return-void
.end method
