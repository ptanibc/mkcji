.class public final Lcom/rgbotz/tv/Updater;
.super Ljava/lang/Object;
.source "Updater.kt"


# annotations
.annotation runtime Lkotlin/Metadata;
    d1 = {
        "\u0000T\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0008\n\u0002\u0008\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0008\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0008\u0002\n\u0002\u0018\u0002\n\u0002\u0008\u0002\n\u0002\u0018\u0002\n\u0002\u0008\u0004\u0008\u00c6\u0002\u0018\u00002\u00020\u0001B\t\u0008\u0002\u00a2\u0006\u0004\u0008\u0002\u0010\u0003J\u000e\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001aJ\u0018\u0010\u001b\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001c\u001a\u00020\u001dH\u0002J(\u0010\u001e\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010!\u001a\u00020 H\u0002J \u0010\"\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010#\u001a\u00020\u00152\u0006\u0010!\u001a\u00020 H\u0002R\u0014\u0010\u0004\u001a\u00020\u00058BX\u0082\u0004\u00a2\u0006\u0006\u001a\u0004\u0008\u0006\u0010\u0007R\u000e\u0010\u0008\u001a\u00020\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\n\u001a\u00020\u000bX\u0086\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\u0008\u000c\u0010\r\"\u0004\u0008\u000e\u0010\u000fR\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u0011X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0014\u001a\u0004\u0018\u00010\u0015X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u000bX\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006$"
    }
    d2 = {
        "Lcom/rgbotz/tv/Updater;",
        "",
        "<init>",
        "()V",
        "app",
        "Lcom/rgbotz/tv/App;",
        "getApp",
        "()Lcom/rgbotz/tv/App;",
        "h",
        "Landroid/os/Handler;",
        "dismissed",
        "",
        "getDismissed",
        "()I",
        "setDismissed",
        "(I)V",
        "dialog",
        "Landroid/app/Dialog;",
        "downloading",
        "",
        "pendingFile",
        "Ljava/io/File;",
        "pendingVersion",
        "check",
        "",
        "a",
        "Landroid/app/Activity;",
        "show",
        "u",
        "Lcom/rgbotz/tv/core/UpdateInfo;",
        "download",
        "bUpd",
        "Landroid/widget/TextView;",
        "info",
        "install",
        "apk",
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


# static fields
.field public static final INSTANCE:Lcom/rgbotz/tv/Updater;

.field private static dialog:Landroid/app/Dialog;

.field private static volatile dismissed:I

.field private static downloading:Z

.field private static final h:Landroid/os/Handler;

.field private static pendingFile:Ljava/io/File;

.field private static pendingVersion:I


# direct methods
.method public static synthetic $r8$lambda$-Og06Cok4OfrSaozPPfclwYYkYo(Lcom/rgbotz/tv/core/UpdateInfo;Landroid/content/DialogInterface;)V
    .locals 0

    invoke-static {p0, p1}, Lcom/rgbotz/tv/Updater;->show$lambda$1(Lcom/rgbotz/tv/core/UpdateInfo;Landroid/content/DialogInterface;)V

    return-void
.end method

.method public static synthetic $r8$lambda$0PNunDM8PvLtZ8KiaytSbqs9pYE(Landroid/widget/TextView;Landroid/widget/TextView;Ljava/lang/Throwable;)V
    .locals 0

    invoke-static {p0, p1, p2}, Lcom/rgbotz/tv/Updater;->download$lambda$7$lambda$6(Landroid/widget/TextView;Landroid/widget/TextView;Ljava/lang/Throwable;)V

    return-void
.end method

.method public static synthetic $r8$lambda$Bs2kS7ncVR4iCCFMX4ibwsFp3qY(Lkotlin/jvm/internal/Ref$IntRef;Landroid/widget/TextView;JJ)Lkotlin/Unit;
    .locals 0

    invoke-static/range {p0 .. p5}, Lcom/rgbotz/tv/Updater;->download$lambda$7$lambda$4(Lkotlin/jvm/internal/Ref$IntRef;Landroid/widget/TextView;JJ)Lkotlin/Unit;

    move-result-object p0

    return-object p0
.end method

.method public static synthetic $r8$lambda$Ffw2qY6tQ87elYgpU3WpyMSEHXg(Landroid/app/Activity;Landroid/widget/TextView;Lcom/rgbotz/tv/core/UpdateInfo;Landroid/widget/TextView;Landroid/view/View;)V
    .locals 0

    invoke-static {p0, p1, p2, p3, p4}, Lcom/rgbotz/tv/Updater;->show$lambda$2(Landroid/app/Activity;Landroid/widget/TextView;Lcom/rgbotz/tv/core/UpdateInfo;Landroid/widget/TextView;Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$G395EQVVt6Omuhr4CmdblmBVBX4(Ljava/io/File;Lcom/rgbotz/tv/core/UpdateInfo;Landroid/widget/TextView;Landroid/app/Activity;Landroid/widget/TextView;)V
    .locals 0

    invoke-static {p0, p1, p2, p3, p4}, Lcom/rgbotz/tv/Updater;->download$lambda$7$lambda$5(Ljava/io/File;Lcom/rgbotz/tv/core/UpdateInfo;Landroid/widget/TextView;Landroid/app/Activity;Landroid/widget/TextView;)V

    return-void
.end method

.method public static synthetic $r8$lambda$WRoobIUhPcA1aUz-k656Ptts92k(Landroid/widget/TextView;I)V
    .locals 0

    invoke-static {p0, p1}, Lcom/rgbotz/tv/Updater;->download$lambda$7$lambda$4$lambda$3(Landroid/widget/TextView;I)V

    return-void
.end method

.method public static synthetic $r8$lambda$cas378nsqYs7jplXnNxmluMtUJY(Landroid/app/Activity;Lcom/rgbotz/tv/core/UpdateInfo;Landroid/widget/TextView;Landroid/widget/TextView;)V
    .locals 0

    invoke-static {p0, p1, p2, p3}, Lcom/rgbotz/tv/Updater;->download$lambda$7(Landroid/app/Activity;Lcom/rgbotz/tv/core/UpdateInfo;Landroid/widget/TextView;Landroid/widget/TextView;)V

    return-void
.end method

.method public static synthetic $r8$lambda$rjbvqu8km71rI5dda4Iq8C-LChQ(Lcom/rgbotz/tv/core/UpdateInfo;Landroid/app/Dialog;Landroid/view/View;)V
    .locals 0

    invoke-static {p0, p1, p2}, Lcom/rgbotz/tv/Updater;->show$lambda$0(Lcom/rgbotz/tv/core/UpdateInfo;Landroid/app/Dialog;Landroid/view/View;)V

    return-void
.end method

.method static constructor <clinit>()V
    .locals 2

    new-instance v0, Lcom/rgbotz/tv/Updater;

    invoke-direct {v0}, Lcom/rgbotz/tv/Updater;-><init>()V

    sput-object v0, Lcom/rgbotz/tv/Updater;->INSTANCE:Lcom/rgbotz/tv/Updater;

    .line 29
    new-instance v0, Landroid/os/Handler;

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v1

    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    sput-object v0, Lcom/rgbotz/tv/Updater;->h:Landroid/os/Handler;

    const/4 v0, -0x1

    .line 30
    sput v0, Lcom/rgbotz/tv/Updater;->dismissed:I

    .line 34
    sput v0, Lcom/rgbotz/tv/Updater;->pendingVersion:I

    return-void
.end method

.method private constructor <init>()V
    .locals 0

    .line 27
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method private final download(Landroid/app/Activity;Lcom/rgbotz/tv/core/UpdateInfo;Landroid/widget/TextView;Landroid/widget/TextView;)V
    .locals 2

    const/4 v0, 0x1

    .line 68
    sput-boolean v0, Lcom/rgbotz/tv/Updater;->downloading:Z

    .line 69
    const-string v0, "Download ho raha hai\u2026 0%"

    check-cast v0, Ljava/lang/CharSequence;

    invoke-virtual {p3, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 70
    new-instance v0, Ljava/lang/Thread;

    .line 82
    new-instance v1, Lcom/rgbotz/tv/Updater$$ExternalSyntheticLambda3;

    invoke-direct {v1, p1, p2, p3, p4}, Lcom/rgbotz/tv/Updater$$ExternalSyntheticLambda3;-><init>(Landroid/app/Activity;Lcom/rgbotz/tv/core/UpdateInfo;Landroid/widget/TextView;Landroid/widget/TextView;)V

    .line 70
    invoke-direct {v0, v1}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;)V

    .line 82
    invoke-virtual {v0}, Ljava/lang/Thread;->start()V

    return-void
.end method

.method private static final download$lambda$7(Landroid/app/Activity;Lcom/rgbotz/tv/core/UpdateInfo;Landroid/widget/TextView;Landroid/widget/TextView;)V
    .locals 8

    const-string v0, "/f/"

    const-string v1, "update-"

    .line 72
    :try_start_0
    new-instance v3, Ljava/io/File;

    new-instance v2, Ljava/io/File;

    invoke-virtual {p0}, Landroid/app/Activity;->getCacheDir()Ljava/io/File;

    move-result-object v4

    const-string v5, "tdfiles"

    invoke-direct {v2, v4, v5}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    invoke-virtual {p1}, Lcom/rgbotz/tv/core/UpdateInfo;->getVersionCode()I

    move-result v4

    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v4, ".apk"

    invoke-virtual {v1, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-direct {v3, v2, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 73
    new-instance v1, Lkotlin/jvm/internal/Ref$IntRef;

    invoke-direct {v1}, Lkotlin/jvm/internal/Ref$IntRef;-><init>()V

    const/4 v2, -0x1

    iput v2, v1, Lkotlin/jvm/internal/Ref$IntRef;->element:I

    .line 74
    sget-object v2, Lcom/rgbotz/tv/core/Local;->INSTANCE:Lcom/rgbotz/tv/core/Local;

    invoke-virtual {p1}, Lcom/rgbotz/tv/core/UpdateInfo;->getMsgId()J

    move-result-wide v4

    new-instance v6, Ljava/lang/StringBuilder;

    invoke-direct {v6, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v6, v4, v5}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    new-instance v4, Lcom/rgbotz/tv/Updater$$ExternalSyntheticLambda0;

    invoke-direct {v4, v1, p2}, Lcom/rgbotz/tv/Updater$$ExternalSyntheticLambda0;-><init>(Lkotlin/jvm/internal/Ref$IntRef;Landroid/widget/TextView;)V

    invoke-virtual {v2, v0, v3, v4}, Lcom/rgbotz/tv/core/Local;->toFile(Ljava/lang/String;Ljava/io/File;Lkotlin/jvm/functions/Function2;)Z

    move-result v0

    if-eqz v0, :cond_0

    .line 78
    sget-object v0, Lcom/rgbotz/tv/Updater;->h:Landroid/os/Handler;

    new-instance v1, Lcom/rgbotz/tv/Updater$$ExternalSyntheticLambda1;

    move-object v2, v1

    move-object v4, p1

    move-object v5, p2

    move-object v6, p0

    move-object v7, p3

    invoke-direct/range {v2 .. v7}, Lcom/rgbotz/tv/Updater$$ExternalSyntheticLambda1;-><init>(Ljava/io/File;Lcom/rgbotz/tv/core/UpdateInfo;Landroid/widget/TextView;Landroid/app/Activity;Landroid/widget/TextView;)V

    invoke-virtual {v0, v1}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    goto :goto_0

    .line 77
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    const-string p1, "download adhoora"

    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    :catchall_0
    move-exception p0

    .line 80
    sget-object p1, Lcom/rgbotz/tv/Updater;->h:Landroid/os/Handler;

    new-instance v0, Lcom/rgbotz/tv/Updater$$ExternalSyntheticLambda2;

    invoke-direct {v0, p2, p3, p0}, Lcom/rgbotz/tv/Updater$$ExternalSyntheticLambda2;-><init>(Landroid/widget/TextView;Landroid/widget/TextView;Ljava/lang/Throwable;)V

    invoke-virtual {p1, v0}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    :goto_0
    return-void
.end method

.method private static final download$lambda$7$lambda$4(Lkotlin/jvm/internal/Ref$IntRef;Landroid/widget/TextView;JJ)Lkotlin/Unit;
    .locals 2

    const-wide/16 v0, 0x0

    cmp-long v0, p4, v0

    if-lez v0, :cond_0

    const/16 v0, 0x64

    int-to-long v0, v0

    mul-long/2addr p2, v0

    .line 75
    div-long/2addr p2, p4

    long-to-int p2, p2

    iget p3, p0, Lkotlin/jvm/internal/Ref$IntRef;->element:I

    if-eq p2, p3, :cond_0

    iput p2, p0, Lkotlin/jvm/internal/Ref$IntRef;->element:I

    sget-object p0, Lcom/rgbotz/tv/Updater;->h:Landroid/os/Handler;

    new-instance p3, Lcom/rgbotz/tv/Updater$$ExternalSyntheticLambda7;

    invoke-direct {p3, p1, p2}, Lcom/rgbotz/tv/Updater$$ExternalSyntheticLambda7;-><init>(Landroid/widget/TextView;I)V

    invoke-virtual {p0, p3}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    .line 76
    :cond_0
    sget-object p0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object p0
.end method

.method private static final download$lambda$7$lambda$4$lambda$3(Landroid/widget/TextView;I)V
    .locals 2

    .line 75
    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "Download ho raha hai\u2026 "

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v0, "%"

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    check-cast p1, Ljava/lang/CharSequence;

    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    return-void
.end method

.method private static final download$lambda$7$lambda$5(Ljava/io/File;Lcom/rgbotz/tv/core/UpdateInfo;Landroid/widget/TextView;Landroid/app/Activity;Landroid/widget/TextView;)V
    .locals 2

    .line 78
    sget-object v0, Lcom/rgbotz/tv/Updater;->INSTANCE:Lcom/rgbotz/tv/Updater;

    const/4 v1, 0x0

    sput-boolean v1, Lcom/rgbotz/tv/Updater;->downloading:Z

    sput-object p0, Lcom/rgbotz/tv/Updater;->pendingFile:Ljava/io/File;

    invoke-virtual {p1}, Lcom/rgbotz/tv/core/UpdateInfo;->getVersionCode()I

    move-result p1

    sput p1, Lcom/rgbotz/tv/Updater;->pendingVersion:I

    const-string p1, "Install karo"

    check-cast p1, Ljava/lang/CharSequence;

    invoke-virtual {p2, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    invoke-direct {v0, p3, p0, p4}, Lcom/rgbotz/tv/Updater;->install(Landroid/app/Activity;Ljava/io/File;Landroid/widget/TextView;)V

    return-void
.end method

.method private static final download$lambda$7$lambda$6(Landroid/widget/TextView;Landroid/widget/TextView;Ljava/lang/Throwable;)V
    .locals 1

    const/4 v0, 0x0

    .line 80
    sput-boolean v0, Lcom/rgbotz/tv/Updater;->downloading:Z

    const-string v0, "Dobara try karo"

    check-cast v0, Ljava/lang/CharSequence;

    invoke-virtual {p0, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    invoke-virtual {p2}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    move-result-object p0

    new-instance p2, Ljava/lang/StringBuilder;

    const-string v0, "Download nahi hua: "

    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    check-cast p0, Ljava/lang/CharSequence;

    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    return-void
.end method

.method private final getApp()Lcom/rgbotz/tv/App;
    .locals 1

    .line 28
    sget-object v0, Lcom/rgbotz/tv/App;->Companion:Lcom/rgbotz/tv/App$Companion;

    invoke-virtual {v0}, Lcom/rgbotz/tv/App$Companion;->getInst()Lcom/rgbotz/tv/App;

    move-result-object v0

    return-object v0
.end method

.method private final install(Landroid/app/Activity;Ljava/io/File;Landroid/widget/TextView;)V
    .locals 4

    const-string v0, "package:"

    .line 86
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v2, 0x1a

    if-lt v1, v2, :cond_0

    invoke-virtual {p1}, Landroid/app/Activity;->getPackageManager()Landroid/content/pm/PackageManager;

    move-result-object v1

    invoke-virtual {v1}, Landroid/content/pm/PackageManager;->canRequestPackageInstalls()Z

    move-result v1

    if-nez v1, :cond_0

    .line 87
    const-string p2, "Settings me is app ko Allow karo, phir Back dabao aur \"Install karo\" dabao"

    check-cast p2, Ljava/lang/CharSequence;

    invoke-virtual {p3, p2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 88
    :try_start_0
    new-instance p2, Landroid/content/Intent;

    const-string p3, "android.settings.MANAGE_UNKNOWN_APP_SOURCES"

    invoke-virtual {p1}, Landroid/app/Activity;->getPackageName()Ljava/lang/String;

    move-result-object v1

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v0

    invoke-direct {p2, p3, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    invoke-virtual {p1, p2}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    goto :goto_0

    .line 89
    :catchall_0
    :try_start_1
    new-instance p2, Landroid/content/Intent;

    const-string p3, "android.settings.SECURITY_SETTINGS"

    invoke-direct {p2, p3}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    invoke-virtual {p1, p2}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    :catchall_1
    :goto_0
    return-void

    .line 93
    :cond_0
    :try_start_2
    new-instance v0, Landroid/content/Intent;

    const-string v1, "android.intent.action.VIEW"

    invoke-direct {v0, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 95
    move-object v1, p1

    check-cast v1, Landroid/content/Context;

    invoke-virtual {p1}, Landroid/app/Activity;->getPackageName()Ljava/lang/String;

    move-result-object v2

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, ".files"

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-static {v1, v2, p2}, Landroidx/core/content/FileProvider;->getUriForFile(Landroid/content/Context;Ljava/lang/String;Ljava/io/File;)Landroid/net/Uri;

    move-result-object p2

    .line 96
    const-string v1, "application/vnd.android.package-archive"

    invoke-virtual {v0, p2, v1}, Landroid/content/Intent;->setDataAndType(Landroid/net/Uri;Ljava/lang/String;)Landroid/content/Intent;

    const/4 p2, 0x1

    .line 97
    invoke-virtual {v0, p2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    const/high16 p2, 0x10000000

    .line 105
    invoke-virtual {v0, p2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 106
    invoke-virtual {p1, v0}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    goto :goto_1

    :catchall_2
    move-exception p1

    .line 108
    invoke-virtual {p1}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    move-result-object p1

    new-instance p2, Ljava/lang/StringBuilder;

    const-string v0, "Install nahi khula: "

    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    check-cast p1, Ljava/lang/CharSequence;

    invoke-virtual {p3, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    :goto_1
    return-void
.end method

.method private final show(Landroid/app/Activity;Lcom/rgbotz/tv/core/UpdateInfo;)V
    .locals 19

    move-object/from16 v0, p1

    move-object/from16 v1, p2

    .line 45
    new-instance v2, Landroid/app/Dialog;

    move-object v3, v0

    check-cast v3, Landroid/content/Context;

    invoke-direct {v2, v3}, Landroid/app/Dialog;-><init>(Landroid/content/Context;)V

    const/4 v3, 0x1

    .line 46
    invoke-virtual {v2, v3}, Landroid/app/Dialog;->requestWindowFeature(I)Z

    .line 47
    sget-object v3, Lcom/rgbotz/tv/Fonts;->INSTANCE:Lcom/rgbotz/tv/Fonts;

    sget v4, Lcom/rgbotz/tv/R$layout;->dialog_update:I

    invoke-virtual {v3, v0, v4}, Lcom/rgbotz/tv/Fonts;->inflate(Landroid/app/Activity;I)Landroid/view/View;

    move-result-object v3

    invoke-virtual {v2, v3}, Landroid/app/Dialog;->setContentView(Landroid/view/View;)V

    .line 48
    invoke-virtual {v2}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    move-result-object v3

    if-eqz v3, :cond_0

    new-instance v4, Landroid/graphics/drawable/ColorDrawable;

    const/4 v5, 0x0

    invoke-direct {v4, v5}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    check-cast v4, Landroid/graphics/drawable/Drawable;

    invoke-virtual {v3, v4}, Landroid/view/Window;->setBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 49
    :cond_0
    invoke-virtual {v2}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    move-result-object v3

    if-eqz v3, :cond_1

    const v4, 0x3f266666    # 0.65f

    invoke-virtual {v3, v4}, Landroid/view/Window;->setDimAmount(F)V

    .line 50
    :cond_1
    sget v3, Lcom/rgbotz/tv/R$id;->updTitle:I

    invoke-virtual {v2, v3}, Landroid/app/Dialog;->findViewById(I)Landroid/view/View;

    move-result-object v3

    check-cast v3, Landroid/widget/TextView;

    .line 51
    sget v4, Lcom/rgbotz/tv/R$id;->updInfo:I

    invoke-virtual {v2, v4}, Landroid/app/Dialog;->findViewById(I)Landroid/view/View;

    move-result-object v4

    check-cast v4, Landroid/widget/TextView;

    .line 52
    sget v5, Lcom/rgbotz/tv/R$id;->btnUpdate:I

    invoke-virtual {v2, v5}, Landroid/app/Dialog;->findViewById(I)Landroid/view/View;

    move-result-object v5

    check-cast v5, Landroid/widget/TextView;

    .line 53
    sget v6, Lcom/rgbotz/tv/R$id;->btnLater:I

    invoke-virtual {v2, v6}, Landroid/app/Dialog;->findViewById(I)Landroid/view/View;

    move-result-object v6

    check-cast v6, Landroid/widget/TextView;

    .line 54
    invoke-virtual/range {p2 .. p2}, Lcom/rgbotz/tv/core/UpdateInfo;->getVersionName()Ljava/lang/String;

    move-result-object v7

    new-instance v8, Ljava/lang/StringBuilder;

    const-string v9, "Naya update aaya v"

    invoke-direct {v8, v9}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v7

    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v7

    check-cast v7, Ljava/lang/CharSequence;

    invoke-virtual {v3, v7}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 55
    sget-object v3, Lcom/rgbotz/tv/Fmt;->INSTANCE:Lcom/rgbotz/tv/Fmt;

    invoke-virtual/range {p2 .. p2}, Lcom/rgbotz/tv/core/UpdateInfo;->getSize()J

    move-result-wide v7

    invoke-virtual {v3, v7, v8}, Lcom/rgbotz/tv/Fmt;->size(J)Ljava/lang/String;

    move-result-object v3

    new-instance v7, Ljava/lang/StringBuilder;

    const-string v8, "Abhi: v2.34  \u00b7  Download: "

    invoke-direct {v7, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v7, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    check-cast v3, Ljava/lang/CharSequence;

    invoke-virtual {v4, v3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 56
    sget v3, Lcom/rgbotz/tv/Updater;->pendingVersion:I

    invoke-virtual/range {p2 .. p2}, Lcom/rgbotz/tv/core/UpdateInfo;->getVersionCode()I

    move-result v7

    if-eq v3, v7, :cond_2

    const/4 v3, 0x0

    sput-object v3, Lcom/rgbotz/tv/Updater;->pendingFile:Ljava/io/File;

    .line 57
    :cond_2
    sget-object v3, Lcom/rgbotz/tv/Updater;->pendingFile:Ljava/io/File;

    if-eqz v3, :cond_3

    const-string v3, "Install karo"

    goto :goto_0

    :cond_3
    const-string v3, "Update"

    :goto_0
    check-cast v3, Ljava/lang/CharSequence;

    invoke-virtual {v5, v3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 58
    sget-object v7, Lcom/rgbotz/tv/Focus;->INSTANCE:Lcom/rgbotz/tv/Focus;

    invoke-static {v5}, Lkotlin/jvm/internal/Intrinsics;->checkNotNull(Ljava/lang/Object;)V

    move-object v8, v5

    check-cast v8, Landroid/view/View;

    const/4 v11, 0x4

    const/4 v12, 0x0

    const v9, 0x3f866666    # 1.05f

    const/4 v10, 0x0

    invoke-static/range {v7 .. v12}, Lcom/rgbotz/tv/Focus;->grow$default(Lcom/rgbotz/tv/Focus;Landroid/view/View;FLkotlin/jvm/functions/Function1;ILjava/lang/Object;)V

    sget-object v13, Lcom/rgbotz/tv/Focus;->INSTANCE:Lcom/rgbotz/tv/Focus;

    invoke-static {v6}, Lkotlin/jvm/internal/Intrinsics;->checkNotNull(Ljava/lang/Object;)V

    move-object v14, v6

    check-cast v14, Landroid/view/View;

    const/16 v17, 0x4

    const/16 v18, 0x0

    const v15, 0x3f866666    # 1.05f

    const/16 v16, 0x0

    invoke-static/range {v13 .. v18}, Lcom/rgbotz/tv/Focus;->grow$default(Lcom/rgbotz/tv/Focus;Landroid/view/View;FLkotlin/jvm/functions/Function1;ILjava/lang/Object;)V

    .line 59
    new-instance v3, Lcom/rgbotz/tv/Updater$$ExternalSyntheticLambda4;

    invoke-direct {v3, v1, v2}, Lcom/rgbotz/tv/Updater$$ExternalSyntheticLambda4;-><init>(Lcom/rgbotz/tv/core/UpdateInfo;Landroid/app/Dialog;)V

    invoke-virtual {v6, v3}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 60
    new-instance v3, Lcom/rgbotz/tv/Updater$$ExternalSyntheticLambda5;

    invoke-direct {v3, v1}, Lcom/rgbotz/tv/Updater$$ExternalSyntheticLambda5;-><init>(Lcom/rgbotz/tv/core/UpdateInfo;)V

    invoke-virtual {v2, v3}, Landroid/app/Dialog;->setOnCancelListener(Landroid/content/DialogInterface$OnCancelListener;)V

    .line 61
    new-instance v3, Lcom/rgbotz/tv/Updater$$ExternalSyntheticLambda6;

    invoke-direct {v3, v0, v4, v1, v5}, Lcom/rgbotz/tv/Updater$$ExternalSyntheticLambda6;-><init>(Landroid/app/Activity;Landroid/widget/TextView;Lcom/rgbotz/tv/core/UpdateInfo;Landroid/widget/TextView;)V

    invoke-virtual {v5, v3}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 62
    sput-object v2, Lcom/rgbotz/tv/Updater;->dialog:Landroid/app/Dialog;

    .line 63
    invoke-virtual {v2}, Landroid/app/Dialog;->show()V

    .line 64
    invoke-virtual {v5}, Landroid/widget/TextView;->requestFocus()Z

    return-void
.end method

.method private static final show$lambda$0(Lcom/rgbotz/tv/core/UpdateInfo;Landroid/app/Dialog;Landroid/view/View;)V
    .locals 4

    .line 59
    invoke-virtual {p0}, Lcom/rgbotz/tv/core/UpdateInfo;->getVersionCode()I

    move-result p0

    sput p0, Lcom/rgbotz/tv/Updater;->dismissed:I

    sget-object v0, Lcom/rgbotz/tv/App;->Companion:Lcom/rgbotz/tv/App$Companion;

    invoke-virtual {v0}, Lcom/rgbotz/tv/App$Companion;->getInst()Lcom/rgbotz/tv/App;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/App;->getPrefs()Lcom/rgbotz/tv/Prefs;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/Prefs;->getSp()Landroid/content/SharedPreferences;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "updDis"

    invoke-interface {v0, v1, p0}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    invoke-virtual {p1}, Landroid/app/Dialog;->dismiss()V

    return-void
.end method

.method private static final show$lambda$1(Lcom/rgbotz/tv/core/UpdateInfo;Landroid/content/DialogInterface;)V
    .locals 4

    .line 60
    invoke-virtual {p0}, Lcom/rgbotz/tv/core/UpdateInfo;->getVersionCode()I

    move-result p0

    sput p0, Lcom/rgbotz/tv/Updater;->dismissed:I

    sget-object v0, Lcom/rgbotz/tv/App;->Companion:Lcom/rgbotz/tv/App$Companion;

    invoke-virtual {v0}, Lcom/rgbotz/tv/App$Companion;->getInst()Lcom/rgbotz/tv/App;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/App;->getPrefs()Lcom/rgbotz/tv/Prefs;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/Prefs;->getSp()Landroid/content/SharedPreferences;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "updDis"

    invoke-interface {v0, v1, p0}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method private static final show$lambda$2(Landroid/app/Activity;Landroid/widget/TextView;Lcom/rgbotz/tv/core/UpdateInfo;Landroid/widget/TextView;Landroid/view/View;)V
    .locals 0

    .line 61
    sget-object p4, Lcom/rgbotz/tv/Updater;->pendingFile:Ljava/io/File;

    if-eqz p4, :cond_0

    sget-object p2, Lcom/rgbotz/tv/Updater;->INSTANCE:Lcom/rgbotz/tv/Updater;

    invoke-static {p1}, Lkotlin/jvm/internal/Intrinsics;->checkNotNull(Ljava/lang/Object;)V

    invoke-direct {p2, p0, p4, p1}, Lcom/rgbotz/tv/Updater;->install(Landroid/app/Activity;Ljava/io/File;Landroid/widget/TextView;)V

    goto :goto_0

    :cond_0
    sget-boolean p4, Lcom/rgbotz/tv/Updater;->downloading:Z

    if-nez p4, :cond_1

    sget-object p4, Lcom/rgbotz/tv/Updater;->INSTANCE:Lcom/rgbotz/tv/Updater;

    invoke-static {p3}, Lkotlin/jvm/internal/Intrinsics;->checkNotNull(Ljava/lang/Object;)V

    invoke-static {p1}, Lkotlin/jvm/internal/Intrinsics;->checkNotNull(Ljava/lang/Object;)V

    invoke-direct {p4, p0, p2, p3, p1}, Lcom/rgbotz/tv/Updater;->download(Landroid/app/Activity;Lcom/rgbotz/tv/core/UpdateInfo;Landroid/widget/TextView;Landroid/widget/TextView;)V

    :cond_1
    :goto_0
    return-void
.end method


# virtual methods
.method public final check(Landroid/app/Activity;)V
    .locals 4

    const-string v0, "a"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 37
    invoke-direct {p0}, Lcom/rgbotz/tv/Updater;->getApp()Lcom/rgbotz/tv/App;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/App;->getLib()Lcom/rgbotz/tv/core/Library;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/core/Library;->getLatestUpdate()Lcom/rgbotz/tv/core/UpdateInfo;

    move-result-object v0

    if-nez v0, :cond_0

    return-void

    .line 38
    :cond_0
    invoke-virtual {v0}, Lcom/rgbotz/tv/core/UpdateInfo;->getVersionCode()I

    move-result v1

    const/16 v2, 0x15

    if-gt v1, v2, :cond_1

    return-void

    .line 39
    :cond_1
    sget v1, Lcom/rgbotz/tv/BuildConfig;->VERSION_CODE:I

    invoke-virtual {v0}, Lcom/rgbotz/tv/core/UpdateInfo;->getVersionCode()I

    move-result v2

    if-le v2, v1, :cond_4

    sget v1, Lcom/rgbotz/tv/Updater;->dismissed:I

    invoke-virtual {v0}, Lcom/rgbotz/tv/core/UpdateInfo;->getVersionCode()I

    move-result v2

    if-eq v1, v2, :cond_4

    invoke-direct {p0}, Lcom/rgbotz/tv/Updater;->getApp()Lcom/rgbotz/tv/App;

    move-result-object v1

    invoke-virtual {v1}, Lcom/rgbotz/tv/App;->getPrefs()Lcom/rgbotz/tv/Prefs;

    move-result-object v1

    invoke-virtual {v1}, Lcom/rgbotz/tv/Prefs;->getSp()Landroid/content/SharedPreferences;

    move-result-object v1

    const-string v2, "updDis"

    const/4 v3, 0x0

    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v1

    invoke-virtual {v0}, Lcom/rgbotz/tv/core/UpdateInfo;->getVersionCode()I

    move-result v2

    if-eq v1, v2, :cond_4

    invoke-virtual {p1}, Landroid/app/Activity;->isFinishing()Z

    move-result v1

    if-eqz v1, :cond_2

    goto :goto_0

    .line 40
    :cond_2
    sget-object v1, Lcom/rgbotz/tv/Updater;->dialog:Landroid/app/Dialog;

    if-eqz v1, :cond_3

    invoke-virtual {v1}, Landroid/app/Dialog;->isShowing()Z

    move-result v1

    const/4 v2, 0x1

    if-ne v1, v2, :cond_3

    return-void

    .line 41
    :cond_3
    invoke-direct {p0, p1, v0}, Lcom/rgbotz/tv/Updater;->show(Landroid/app/Activity;Lcom/rgbotz/tv/core/UpdateInfo;)V

    :cond_4
    :goto_0
    return-void
.end method

.method public final checkManual(Landroid/app/Activity;)V
    .locals 3

    const/4 v0, 0x0

    sput v0, Lcom/rgbotz/tv/Updater;->dismissed:I

    invoke-direct {p0}, Lcom/rgbotz/tv/Updater;->getApp()Lcom/rgbotz/tv/App;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/App;->getPrefs()Lcom/rgbotz/tv/Prefs;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/Prefs;->getSp()Landroid/content/SharedPreferences;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "updDis"

    const/4 v2, 0x0

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    invoke-virtual {p0, p1}, Lcom/rgbotz/tv/Updater;->check(Landroid/app/Activity;)V

    return-void
.end method

.method public final getDismissed()I
    .locals 1

    .line 30
    sget v0, Lcom/rgbotz/tv/Updater;->dismissed:I

    return v0
.end method

.method public final setDismissed(I)V
    .locals 0

    .line 30
    sput p1, Lcom/rgbotz/tv/Updater;->dismissed:I

    return-void
.end method
