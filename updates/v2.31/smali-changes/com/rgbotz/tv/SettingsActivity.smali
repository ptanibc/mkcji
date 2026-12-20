.class public final Lcom/rgbotz/tv/SettingsActivity;
.super Lcom/rgbotz/tv/BaseActivity;
.source "SettingsActivity.kt"


# annotations
.annotation system Ldalvik/annotation/SourceDebugExtension;
    value = "SMAP\nSettingsActivity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SettingsActivity.kt\ncom/rgbotz/tv/SettingsActivity\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,93:1\n1#2:94\n1863#3,2:95\n*S KotlinDebug\n*F\n+ 1 SettingsActivity.kt\ncom/rgbotz/tv/SettingsActivity\n*L\n60#1:95,2\n*E\n"
.end annotation

.annotation runtime Lkotlin/Metadata;
    d1 = {
        "\u0000H\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\u0008\u0002\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\u0008\u0008\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\u0007\u00a2\u0006\u0004\u0008\u0002\u0010\u0003J\u0012\u0010\r\u001a\u00020\u000c2\u0008\u0010\u000e\u001a\u0004\u0018\u00010\u000fH\u0014J\u0008\u0010\u0010\u001a\u00020\u000cH\u0014J\u0008\u0010\u0011\u001a\u00020\u000cH\u0014J(\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u00152\u000e\u0010\u0017\u001a\n\u0012\u0004\u0012\u00020\u000c\u0018\u00010\u000bH\u0002J\u0008\u0010\u0018\u001a\u00020\u000cH\u0002J\u0010\u0010\u0019\u001a\u00020\u00152\u0006\u0010\u001a\u001a\u00020\u0015H\u0002J\u0008\u0010\u001b\u001a\u00020\u000cH\u0002J\u0008\u0010\u001c\u001a\u00020\u000cH\u0002J\u0010\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001f\u001a\u00020 H\u0002R\u0014\u0010\u0004\u001a\u00020\u00058BX\u0082\u0004\u00a2\u0006\u0006\u001a\u0004\u0008\u0006\u0010\u0007R\u000e\u0010\u0008\u001a\u00020\tX\u0082.\u00a2\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\u0008\u0012\u0004\u0012\u00020\u000c0\u000bX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006!"
    }
    d2 = {
        "Lcom/rgbotz/tv/SettingsActivity;",
        "Lcom/rgbotz/tv/BaseActivity;",
        "<init>",
        "()V",
        "app",
        "Lcom/rgbotz/tv/App;",
        "getApp",
        "()Lcom/rgbotz/tv/App;",
        "box",
        "Landroid/widget/LinearLayout;",
        "libListener",
        "Lkotlin/Function0;",
        "",
        "onCreate",
        "savedInstanceState",
        "Landroid/os/Bundle;",
        "onResume",
        "onPause",
        "row",
        "Landroid/view/View;",
        "title",
        "",
        "value",
        "click",
        "render",
        "langLabel",
        "l",
        "askServer",
        "applyServer",
        "dirSize",
        "",
        "f",
        "Ljava/io/File;",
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
.field private box:Landroid/widget/LinearLayout;

.field private final libListener:Lkotlin/jvm/functions/Function0;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlin/jvm/functions/Function0<",
            "Lkotlin/Unit;",
            ">;"
        }
    .end annotation
.end field


# direct methods
.method public static synthetic $r8$lambda$-VvhCYDlGuJrNs6RY6EKyiWW2Zk(Lcom/rgbotz/tv/SettingsActivity;)Lkotlin/Unit;
    .locals 0

    invoke-static {p0}, Lcom/rgbotz/tv/SettingsActivity;->render$lambda$4(Lcom/rgbotz/tv/SettingsActivity;)Lkotlin/Unit;

    move-result-object p0

    return-object p0
.end method

.method public static synthetic $r8$lambda$IkVijqX9-S2dnaM1TfXiv-V9428(Lcom/rgbotz/tv/SettingsActivity;Landroid/content/DialogInterface;I)V
    .locals 0

    invoke-static {p0, p1, p2}, Lcom/rgbotz/tv/SettingsActivity;->askServer$lambda$16(Lcom/rgbotz/tv/SettingsActivity;Landroid/content/DialogInterface;I)V

    return-void
.end method

.method public static synthetic $r8$lambda$ImFQAkWifuWe-g1DcFtco-Y1EeE(Lcom/rgbotz/tv/SettingsActivity;Landroid/widget/EditText;Landroid/content/DialogInterface;I)V
    .locals 0

    invoke-static {p0, p1, p2, p3}, Lcom/rgbotz/tv/SettingsActivity;->askServer$lambda$15(Lcom/rgbotz/tv/SettingsActivity;Landroid/widget/EditText;Landroid/content/DialogInterface;I)V

    return-void
.end method

.method public static synthetic $r8$lambda$Lo7fy3_4MEjh-J4UwS_Q-x9DWrU(Lkotlin/jvm/functions/Function0;Lcom/rgbotz/tv/SettingsActivity;Landroid/view/View;Landroid/view/View;)V
    .locals 0

    invoke-static {p0, p1, p2, p3}, Lcom/rgbotz/tv/SettingsActivity;->row$lambda$2(Lkotlin/jvm/functions/Function0;Lcom/rgbotz/tv/SettingsActivity;Landroid/view/View;Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$MuXd17_CDTAv2xEOvfAs9JF92KI(Lcom/rgbotz/tv/Prefs;)Lkotlin/Unit;
    .locals 0

    invoke-static {p0}, Lcom/rgbotz/tv/SettingsActivity;->render$lambda$12(Lcom/rgbotz/tv/Prefs;)Lkotlin/Unit;

    move-result-object p0

    return-object p0
.end method

.method public static synthetic $r8$lambda$WpVFOSH-wMrAmoL8Un_Lih7HkYc(Lcom/rgbotz/tv/SettingsActivity;)Lkotlin/Unit;
    .locals 0

    invoke-static {p0}, Lcom/rgbotz/tv/SettingsActivity;->render$lambda$3(Lcom/rgbotz/tv/SettingsActivity;)Lkotlin/Unit;

    move-result-object p0

    return-object p0
.end method

.method public static synthetic $r8$lambda$XfPyTHCf0vlNYct_8ogoJfdyrBU(Lcom/rgbotz/tv/SettingsActivity;)Lkotlin/Unit;
    .locals 0

    invoke-static {p0}, Lcom/rgbotz/tv/SettingsActivity;->libListener$lambda$1(Lcom/rgbotz/tv/SettingsActivity;)Lkotlin/Unit;

    move-result-object p0

    return-object p0
.end method

.method public static synthetic $r8$lambda$cTURMqGtI_wQEtWJX-oJOGdPPjA(Lcom/rgbotz/tv/SettingsActivity;)V
    .locals 0

    invoke-static {p0}, Lcom/rgbotz/tv/SettingsActivity;->libListener$lambda$1$lambda$0(Lcom/rgbotz/tv/SettingsActivity;)V

    return-void
.end method

.method public static synthetic $r8$lambda$f7e--nTyouDsR-c8zAj0daMmJpA(Lcom/rgbotz/tv/Prefs;)Lkotlin/Unit;
    .locals 0

    invoke-static {p0}, Lcom/rgbotz/tv/SettingsActivity;->render$lambda$10(Lcom/rgbotz/tv/Prefs;)Lkotlin/Unit;

    move-result-object p0

    return-object p0
.end method

.method public static synthetic $r8$lambda$h8mskaeXrFCiiQBcrz4E8wzc1T8(Lcom/rgbotz/tv/Prefs;)Lkotlin/Unit;
    .locals 0

    invoke-static {p0}, Lcom/rgbotz/tv/SettingsActivity;->render$lambda$7(Lcom/rgbotz/tv/Prefs;)Lkotlin/Unit;

    move-result-object p0

    return-object p0
.end method

.method public static synthetic $r8$lambda$n7NZz5baojp-Nq6_n9IrxUxvRiQ(Lcom/rgbotz/tv/Prefs;)Lkotlin/Unit;
    .locals 0

    invoke-static {p0}, Lcom/rgbotz/tv/SettingsActivity;->render$lambda$9(Lcom/rgbotz/tv/Prefs;)Lkotlin/Unit;

    move-result-object p0

    return-object p0
.end method

.method public static synthetic $r8$lambda$pY5mGmMTMlI-GDGCPtG9jfmIiV4(Lcom/rgbotz/tv/Prefs;Lcom/rgbotz/tv/SettingsActivity;)Lkotlin/Unit;
    .locals 0

    invoke-static {p0, p1}, Lcom/rgbotz/tv/SettingsActivity;->render$lambda$5(Lcom/rgbotz/tv/Prefs;Lcom/rgbotz/tv/SettingsActivity;)Lkotlin/Unit;

    move-result-object p0

    return-object p0
.end method

.method public static synthetic $r8$lambda$rWXLn2Nz2vSFHnrG2vHcQPhx8JE(Lcom/rgbotz/tv/Prefs;)Lkotlin/Unit;
    .locals 0

    invoke-static {p0}, Lcom/rgbotz/tv/SettingsActivity;->render$lambda$8(Lcom/rgbotz/tv/Prefs;)Lkotlin/Unit;

    move-result-object p0

    return-object p0
.end method

.method public static synthetic $r8$lambda$tttPf8c_3t5tFKxVuHeB26myytU(Lcom/rgbotz/tv/Prefs;)Lkotlin/Unit;
    .locals 0

    invoke-static {p0}, Lcom/rgbotz/tv/SettingsActivity;->render$lambda$6(Lcom/rgbotz/tv/Prefs;)Lkotlin/Unit;

    move-result-object p0

    return-object p0
.end method

.method public constructor <init>()V
    .locals 1

    .line 15
    invoke-direct {p0}, Lcom/rgbotz/tv/BaseActivity;-><init>()V

    .line 18
    new-instance v0, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda0;

    invoke-direct {v0, p0}, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda0;-><init>(Lcom/rgbotz/tv/SettingsActivity;)V

    iput-object v0, p0, Lcom/rgbotz/tv/SettingsActivity;->libListener:Lkotlin/jvm/functions/Function0;

    return-void
.end method

.method private final applyServer()V
    .locals 2

    .line 87
    sget-object v0, Lcom/rgbotz/tv/core/Local;->INSTANCE:Lcom/rgbotz/tv/core/Local;

    invoke-direct {p0}, Lcom/rgbotz/tv/SettingsActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object v1

    invoke-virtual {v1}, Lcom/rgbotz/tv/App;->getPrefs()Lcom/rgbotz/tv/Prefs;

    move-result-object v1

    invoke-virtual {v1}, Lcom/rgbotz/tv/Prefs;->getServerUrl()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Lcom/rgbotz/tv/core/Local;->setCustom(Ljava/lang/String;)V

    .line 88
    invoke-direct {p0}, Lcom/rgbotz/tv/SettingsActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/App;->getLib()Lcom/rgbotz/tv/core/Library;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/core/Library;->reset()V

    return-void
.end method

.method private final askServer()V
    .locals 6

    const/16 v0, 0x14

    int-to-float v0, v0

    .line 68
    invoke-virtual {p0}, Lcom/rgbotz/tv/SettingsActivity;->getResources()Landroid/content/res/Resources;

    move-result-object v1

    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v1

    iget v1, v1, Landroid/util/DisplayMetrics;->density:F

    mul-float/2addr v0, v1

    float-to-int v0, v0

    .line 69
    new-instance v1, Landroid/widget/LinearLayout;

    move-object v2, p0

    check-cast v2, Landroid/content/Context;

    invoke-direct {v1, v2}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v3, 0x1

    invoke-virtual {v1, v3}, Landroid/widget/LinearLayout;->setOrientation(I)V

    div-int/lit8 v4, v0, 0x2

    const/4 v5, 0x0

    invoke-virtual {v1, v0, v4, v0, v5}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 70
    new-instance v0, Landroid/widget/EditText;

    invoke-direct {v0, v2}, Landroid/widget/EditText;-><init>(Landroid/content/Context;)V

    .line 71
    const-string v4, "http://1.2.3.4:8080"

    check-cast v4, Ljava/lang/CharSequence;

    invoke-virtual {v0, v4}, Landroid/widget/EditText;->setHint(Ljava/lang/CharSequence;)V

    .line 72
    invoke-virtual {v0, v3}, Landroid/widget/EditText;->setSingleLine(Z)V

    .line 73
    invoke-direct {p0}, Lcom/rgbotz/tv/SettingsActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object v3

    invoke-virtual {v3}, Lcom/rgbotz/tv/App;->getPrefs()Lcom/rgbotz/tv/Prefs;

    move-result-object v3

    invoke-virtual {v3}, Lcom/rgbotz/tv/Prefs;->getServerUrl()Ljava/lang/String;

    move-result-object v3

    check-cast v3, Ljava/lang/CharSequence;

    invoke-virtual {v0, v3}, Landroid/widget/EditText;->setText(Ljava/lang/CharSequence;)V

    .line 75
    move-object v3, v0

    check-cast v3, Landroid/view/View;

    invoke-virtual {v1, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 76
    new-instance v3, Landroid/app/AlertDialog$Builder;

    invoke-direct {v3, v2}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    .line 77
    const-string v2, "Server URL"

    check-cast v2, Ljava/lang/CharSequence;

    invoke-virtual {v3, v2}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v2

    .line 78
    const-string v3, "Khaali chhodo = app ka apna server (isi TV par).\nRemote server (Coolify/PC) ka URL dalo \u2014 phir TV apna Python server nahi chalayega."

    check-cast v3, Ljava/lang/CharSequence;

    invoke-virtual {v2, v3}, Landroid/app/AlertDialog$Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v2

    .line 79
    check-cast v1, Landroid/view/View;

    invoke-virtual {v2, v1}, Landroid/app/AlertDialog$Builder;->setView(Landroid/view/View;)Landroid/app/AlertDialog$Builder;

    move-result-object v1

    .line 80
    const-string v2, "Save"

    check-cast v2, Ljava/lang/CharSequence;

    new-instance v3, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda2;

    invoke-direct {v3, p0, v0}, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda2;-><init>(Lcom/rgbotz/tv/SettingsActivity;Landroid/widget/EditText;)V

    invoke-virtual {v1, v2, v3}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    .line 81
    const-string v1, "Default"

    check-cast v1, Ljava/lang/CharSequence;

    new-instance v2, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda3;

    invoke-direct {v2, p0}, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda3;-><init>(Lcom/rgbotz/tv/SettingsActivity;)V

    invoke-virtual {v0, v1, v2}, Landroid/app/AlertDialog$Builder;->setNeutralButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    .line 82
    const-string v1, "Cancel"

    check-cast v1, Ljava/lang/CharSequence;

    const/4 v2, 0x0

    invoke-virtual {v0, v1, v2}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    .line 83
    invoke-virtual {v0}, Landroid/app/AlertDialog$Builder;->show()Landroid/app/AlertDialog;

    return-void
.end method

.method private static final askServer$lambda$15(Lcom/rgbotz/tv/SettingsActivity;Landroid/widget/EditText;Landroid/content/DialogInterface;I)V
    .locals 0

    .line 80
    invoke-direct {p0}, Lcom/rgbotz/tv/SettingsActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object p2

    invoke-virtual {p2}, Lcom/rgbotz/tv/App;->getPrefs()Lcom/rgbotz/tv/Prefs;

    move-result-object p2

    invoke-virtual {p1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p1

    check-cast p1, Ljava/lang/CharSequence;

    invoke-static {p1}, Lkotlin/text/StringsKt;->trim(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p2, p1}, Lcom/rgbotz/tv/Prefs;->setServerUrl(Ljava/lang/String;)V

    invoke-direct {p0}, Lcom/rgbotz/tv/SettingsActivity;->applyServer()V

    return-void
.end method

.method private static final askServer$lambda$16(Lcom/rgbotz/tv/SettingsActivity;Landroid/content/DialogInterface;I)V
    .locals 0

    .line 81
    invoke-direct {p0}, Lcom/rgbotz/tv/SettingsActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object p1

    invoke-virtual {p1}, Lcom/rgbotz/tv/App;->getPrefs()Lcom/rgbotz/tv/Prefs;

    move-result-object p1

    const-string p2, ""

    invoke-virtual {p1, p2}, Lcom/rgbotz/tv/Prefs;->setServerUrl(Ljava/lang/String;)V

    invoke-direct {p0}, Lcom/rgbotz/tv/SettingsActivity;->applyServer()V

    return-void
.end method

.method private final dirSize(Ljava/io/File;)J
    .locals 6

    .line 91
    invoke-virtual {p1}, Ljava/io/File;->isFile()Z

    move-result v0

    if-eqz v0, :cond_0

    invoke-virtual {p1}, Ljava/io/File;->length()J

    move-result-wide v0

    goto :goto_1

    :cond_0
    invoke-virtual {p1}, Ljava/io/File;->listFiles()[Ljava/io/File;

    move-result-object p1

    const-wide/16 v0, 0x0

    if-eqz p1, :cond_1

    array-length v2, p1

    const/4 v3, 0x0

    :goto_0
    if-ge v3, v2, :cond_1

    aget-object v4, p1, v3

    invoke-static {v4}, Lkotlin/jvm/internal/Intrinsics;->checkNotNull(Ljava/lang/Object;)V

    invoke-direct {p0, v4}, Lcom/rgbotz/tv/SettingsActivity;->dirSize(Ljava/io/File;)J

    move-result-wide v4

    add-long/2addr v0, v4

    add-int/lit8 v3, v3, 0x1

    goto :goto_0

    :cond_1
    :goto_1
    return-wide v0
.end method

.method private final getApp()Lcom/rgbotz/tv/App;
    .locals 1

    .line 16
    sget-object v0, Lcom/rgbotz/tv/App;->Companion:Lcom/rgbotz/tv/App$Companion;

    invoke-virtual {v0}, Lcom/rgbotz/tv/App$Companion;->getInst()Lcom/rgbotz/tv/App;

    move-result-object v0

    return-object v0
.end method

.method private final langLabel(Ljava/lang/String;)Ljava/lang/String;
    .locals 2

    .line 64
    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    move-result v0

    if-eqz v0, :cond_8

    const/16 v1, 0xca9

    if-eq v0, v1, :cond_6

    const/16 v1, 0xd01

    if-eq v0, v1, :cond_4

    const/16 v1, 0xe6d

    if-eq v0, v1, :cond_2

    const/16 v1, 0xe71

    if-eq v0, v1, :cond_0

    goto :goto_0

    :cond_0
    const-string v0, "te"

    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_1

    goto :goto_0

    :cond_1
    const-string p1, "Telugu"

    goto :goto_0

    :cond_2
    const-string v0, "ta"

    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_3

    goto :goto_0

    :cond_3
    const-string p1, "Tamil"

    goto :goto_0

    :cond_4
    const-string v0, "hi"

    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_5

    goto :goto_0

    :cond_5
    const-string p1, "Hindi"

    goto :goto_0

    :cond_6
    const-string v0, "en"

    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_7

    goto :goto_0

    :cond_7
    const-string p1, "English"

    goto :goto_0

    :cond_8
    const-string v0, ""

    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_9

    goto :goto_0

    :cond_9
    const-string p1, "\u2014"

    :goto_0
    return-object p1
.end method

.method private static final libListener$lambda$1(Lcom/rgbotz/tv/SettingsActivity;)Lkotlin/Unit;
    .locals 1

    .line 18
    new-instance v0, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda4;

    invoke-direct {v0, p0}, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda4;-><init>(Lcom/rgbotz/tv/SettingsActivity;)V

    invoke-virtual {p0, v0}, Lcom/rgbotz/tv/SettingsActivity;->runOnUiThread(Ljava/lang/Runnable;)V

    sget-object p0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object p0
.end method

.method private static final libListener$lambda$1$lambda$0(Lcom/rgbotz/tv/SettingsActivity;)V
    .locals 0

    .line 18
    invoke-direct {p0}, Lcom/rgbotz/tv/SettingsActivity;->render()V

    return-void
.end method

.method private final render()V
    .locals 7

    .line 41
    invoke-direct {p0}, Lcom/rgbotz/tv/SettingsActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/App;->getLib()Lcom/rgbotz/tv/core/Library;

    move-result-object v0

    .line 42
    invoke-direct {p0}, Lcom/rgbotz/tv/SettingsActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object v1

    invoke-virtual {v1}, Lcom/rgbotz/tv/App;->getPrefs()Lcom/rgbotz/tv/Prefs;

    move-result-object v1

    .line 43
    iget-object v2, p0, Lcom/rgbotz/tv/SettingsActivity;->box:Landroid/widget/LinearLayout;

    const/4 v3, 0x0

    if-nez v2, :cond_0

    const-string v2, "box"

    invoke-static {v2}, Lkotlin/jvm/internal/Intrinsics;->throwUninitializedPropertyAccessException(Ljava/lang/String;)V

    move-object v2, v3

    :cond_0
    invoke-virtual {v2}, Landroid/widget/LinearLayout;->removeAllViews()V

    .line 44
    invoke-static {}, Lcom/rgbotz/tv/UiKt;->statusLine()Lkotlin/Pair;

    move-result-object v2

    invoke-virtual {v2}, Lkotlin/Pair;->component1()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/lang/String;

    .line 45
    const-string v4, "Status"

    invoke-direct {p0, v4, v2, v3}, Lcom/rgbotz/tv/SettingsActivity;->row(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;)Landroid/view/View;

    .line 46
    invoke-virtual {v0}, Lcom/rgbotz/tv/core/Library;->getScanning()Z

    move-result v2

    if-eqz v2, :cond_1

    invoke-virtual {v0}, Lcom/rgbotz/tv/core/Library;->getScannedUpTo()J

    move-result-wide v4

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v2, "chal raha hai\u2026 "

    invoke-direct {v0, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, v4, v5}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    goto :goto_0

    .line 47
    :cond_1
    sget-object v2, Lcom/rgbotz/tv/Fmt;->INSTANCE:Lcom/rgbotz/tv/Fmt;

    sget-object v4, Lcom/rgbotz/tv/core/Kind;->VIDEO:Lcom/rgbotz/tv/core/Kind;

    invoke-virtual {v0, v4}, Lcom/rgbotz/tv/core/Library;->count(Lcom/rgbotz/tv/core/Kind;)I

    move-result v4

    invoke-virtual {v2, v4}, Lcom/rgbotz/tv/Fmt;->count(I)Ljava/lang/String;

    move-result-object v2

    sget-object v4, Lcom/rgbotz/tv/Fmt;->INSTANCE:Lcom/rgbotz/tv/Fmt;

    sget-object v5, Lcom/rgbotz/tv/core/Kind;->AUDIO:Lcom/rgbotz/tv/core/Kind;

    invoke-virtual {v0, v5}, Lcom/rgbotz/tv/core/Library;->count(Lcom/rgbotz/tv/core/Kind;)I

    move-result v5

    invoke-virtual {v4, v5}, Lcom/rgbotz/tv/Fmt;->count(I)Ljava/lang/String;

    move-result-object v4

    sget-object v5, Lcom/rgbotz/tv/Fmt;->INSTANCE:Lcom/rgbotz/tv/Fmt;

    sget-object v6, Lcom/rgbotz/tv/core/Kind;->PHOTO:Lcom/rgbotz/tv/core/Kind;

    invoke-virtual {v0, v6}, Lcom/rgbotz/tv/core/Library;->count(Lcom/rgbotz/tv/core/Kind;)I

    move-result v0

    invoke-virtual {v5, v0}, Lcom/rgbotz/tv/Fmt;->count(I)Ljava/lang/String;

    move-result-object v0

    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v5, " videos \u00b7 "

    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v4, " gaane \u00b7 "

    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v2, " photos"

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    .line 46
    :goto_0
    new-instance v2, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda6;

    invoke-direct {v2, p0}, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda6;-><init>(Lcom/rgbotz/tv/SettingsActivity;)V

    const-string v4, "Library refresh karo"

    invoke-direct {p0, v4, v0, v2}, Lcom/rgbotz/tv/SettingsActivity;->row(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;)Landroid/view/View;

    new-instance v2, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda14;

    invoke-direct {v2, p0}, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda14;-><init>(Lcom/rgbotz/tv/SettingsActivity;)V

    const-string v4, "Update check karo"

    const-string v0, "Abhi: v2.31 - naya version aaya to dialog khulega"

    invoke-direct {p0, v4, v0, v2}, Lcom/rgbotz/tv/SettingsActivity;->row(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;)Landroid/view/View;

    .line 48
    invoke-virtual {v1}, Lcom/rgbotz/tv/Prefs;->getServerUrl()Ljava/lang/String;

    move-result-object v0

    check-cast v0, Ljava/lang/CharSequence;

    invoke-static {v0}, Lkotlin/text/StringsKt;->isBlank(Ljava/lang/CharSequence;)Z

    move-result v0

    if-eqz v0, :cond_2

    const-string v0, "Isi TV par (app ka apna server)"

    goto :goto_1

    :cond_2
    invoke-virtual {v1}, Lcom/rgbotz/tv/Prefs;->getServerUrl()Ljava/lang/String;

    move-result-object v0

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v4, "Remote: "

    invoke-direct {v2, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    :goto_1
    new-instance v2, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda7;

    invoke-direct {v2, p0}, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda7;-><init>(Lcom/rgbotz/tv/SettingsActivity;)V

    const-string v4, "Server"

    invoke-direct {p0, v4, v0, v2}, Lcom/rgbotz/tv/SettingsActivity;->row(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;)Landroid/view/View;

    .line 49
    invoke-virtual {v1}, Lcom/rgbotz/tv/Prefs;->getBufferMode()I

    move-result v0

    const/4 v2, 0x1

    if-ne v0, v2, :cond_3

    const-string v0, "Zyada (bada buffer, kam atakega) \u2014 recommended"

    goto :goto_2

    :cond_3
    const-string v0, "Normal (kam memory)"

    :goto_2
    new-instance v4, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda8;

    invoke-direct {v4, v1, p0}, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda8;-><init>(Lcom/rgbotz/tv/Prefs;Lcom/rgbotz/tv/SettingsActivity;)V

    const-string v5, "Buffer"

    invoke-direct {p0, v5, v0, v4}, Lcom/rgbotz/tv/SettingsActivity;->row(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;)Landroid/view/View;

    .line 53
    invoke-virtual {v1}, Lcom/rgbotz/tv/Prefs;->getSmooth()Z

    move-result v0

    if-eqz v0, :cond_4

    const-string v0, "On (ruke to bada buffer bharke chalega \u2014 kam atakega)"

    goto :goto_3

    :cond_4
    const-string v0, "Off (jaldi chalega, par atak sakta hai)"

    :goto_3
    new-instance v4, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda9;

    invoke-direct {v4, v1}, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda9;-><init>(Lcom/rgbotz/tv/Prefs;)V

    const-string v5, "Smooth"

    invoke-direct {p0, v5, v0, v4}, Lcom/rgbotz/tv/SettingsActivity;->row(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;)Landroid/view/View;

    .line 54
    invoke-virtual {v1}, Lcom/rgbotz/tv/Prefs;->getSoftAudio()Z

    move-result v0

    if-eqz v0, :cond_5

    const-string v0, "Software (har format chalega: AC3, EAC3, DTS, TrueHD)"

    goto :goto_4

    :cond_5
    const-string v0, "TV ka decoder pehle, software backup"

    :goto_4
    new-instance v4, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda10;

    invoke-direct {v4, v1}, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda10;-><init>(Lcom/rgbotz/tv/Prefs;)V

    const-string v5, "Audio decode"

    invoke-direct {p0, v5, v0, v4}, Lcom/rgbotz/tv/SettingsActivity;->row(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;)Landroid/view/View;

    .line 55
    invoke-virtual {v1}, Lcom/rgbotz/tv/Prefs;->getAudioLang()Ljava/lang/String;

    move-result-object v0

    invoke-direct {p0, v0}, Lcom/rgbotz/tv/SettingsActivity;->langLabel(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    new-instance v4, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda11;

    invoke-direct {v4, v1}, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda11;-><init>(Lcom/rgbotz/tv/Prefs;)V

    const-string v5, "Pasand ki audio bhasha"

    invoke-direct {p0, v5, v0, v4}, Lcom/rgbotz/tv/SettingsActivity;->row(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;)Landroid/view/View;

    .line 58
    invoke-virtual {v1}, Lcom/rgbotz/tv/Prefs;->getSubLang()Ljava/lang/String;

    move-result-object v0

    check-cast v0, Ljava/lang/CharSequence;

    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    move-result v0

    if-nez v0, :cond_6

    const-string v0, "Off"

    goto :goto_5

    :cond_6
    invoke-virtual {v1}, Lcom/rgbotz/tv/Prefs;->getSubLang()Ljava/lang/String;

    move-result-object v0

    invoke-direct {p0, v0}, Lcom/rgbotz/tv/SettingsActivity;->langLabel(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    new-instance v4, Ljava/lang/StringBuilder;

    const-string v5, "On ("

    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v4, ")"

    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    :goto_5
    new-instance v4, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda12;

    invoke-direct {v4, v1}, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda12;-><init>(Lcom/rgbotz/tv/Prefs;)V

    const-string v5, "Subtitles shuru me"

    invoke-direct {p0, v5, v0, v4}, Lcom/rgbotz/tv/SettingsActivity;->row(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;)Landroid/view/View;

    const/4 v0, 0x3

    .line 59
    new-array v0, v0, [Ljava/lang/String;

    const/4 v4, 0x0

    const-string v5, "Chhota"

    aput-object v5, v0, v4

    const-string v4, "Normal"

    aput-object v4, v0, v2

    const/4 v2, 0x2

    const-string v4, "Bada"

    aput-object v4, v0, v2

    invoke-virtual {v1}, Lcom/rgbotz/tv/Prefs;->getSubSize()I

    move-result v2

    aget-object v0, v0, v2

    new-instance v2, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda13;

    invoke-direct {v2, v1}, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda13;-><init>(Lcom/rgbotz/tv/Prefs;)V

    const-string v4, "Subtitle size"

    invoke-direct {p0, v4, v0, v2}, Lcom/rgbotz/tv/SettingsActivity;->row(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;)Landroid/view/View;

    .line 60
    invoke-virtual {v1}, Lcom/rgbotz/tv/Prefs;->resumeIds()Ljava/util/List;

    move-result-object v0

    invoke-interface {v0}, Ljava/util/List;->size()I

    move-result v0

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v2, " adhoore"

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    new-instance v2, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda1;

    invoke-direct {v2, v1}, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda1;-><init>(Lcom/rgbotz/tv/Prefs;)V

    const-string v1, "Resume list saaf karo"

    invoke-direct {p0, v1, v0, v2}, Lcom/rgbotz/tv/SettingsActivity;->row(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;)Landroid/view/View;

    .line 61
    const-string v0, "App"

    const-string v1, "v2.31 \u00b7 bot se, bina login \u00b7 media TV pe save nahi hota"

    invoke-direct {p0, v0, v1, v3}, Lcom/rgbotz/tv/SettingsActivity;->row(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;)Landroid/view/View;

    return-void
.end method

.method private static final render$lambda$10(Lcom/rgbotz/tv/Prefs;)Lkotlin/Unit;
    .locals 1

    .line 59
    invoke-virtual {p0}, Lcom/rgbotz/tv/Prefs;->getSubSize()I

    move-result v0

    add-int/lit8 v0, v0, 0x1

    rem-int/lit8 v0, v0, 0x3

    invoke-virtual {p0, v0}, Lcom/rgbotz/tv/Prefs;->setSubSize(I)V

    sget-object p0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object p0
.end method

.method private static final render$lambda$12(Lcom/rgbotz/tv/Prefs;)Lkotlin/Unit;
    .locals 3

    .line 60
    invoke-virtual {p0}, Lcom/rgbotz/tv/Prefs;->resumeIds()Ljava/util/List;

    move-result-object v0

    check-cast v0, Ljava/lang/Iterable;

    .line 95
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v0

    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-eqz v1, :cond_0

    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Number;

    invoke-virtual {v1}, Ljava/lang/Number;->longValue()J

    move-result-wide v1

    .line 60
    invoke-virtual {p0, v1, v2}, Lcom/rgbotz/tv/Prefs;->clearPos(J)V

    goto :goto_0

    :cond_0
    sget-object p0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object p0
.end method

.method private static final render$lambda$3(Lcom/rgbotz/tv/SettingsActivity;)Lkotlin/Unit;
    .locals 0

    .line 47
    invoke-direct {p0}, Lcom/rgbotz/tv/SettingsActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object p0

    invoke-virtual {p0}, Lcom/rgbotz/tv/App;->refreshSoon()V

    sget-object p0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object p0
.end method

.method private static final render$lambda$4(Lcom/rgbotz/tv/SettingsActivity;)Lkotlin/Unit;
    .locals 0

    .line 48
    invoke-direct {p0}, Lcom/rgbotz/tv/SettingsActivity;->askServer()V

    sget-object p0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object p0
.end method

.method private static final render$lambda$5(Lcom/rgbotz/tv/Prefs;Lcom/rgbotz/tv/SettingsActivity;)Lkotlin/Unit;
    .locals 4

    .line 50
    invoke-virtual {p0}, Lcom/rgbotz/tv/Prefs;->getBufferMode()I

    move-result v0

    const/4 v1, 0x1

    rsub-int/lit8 v0, v0, 0x1

    invoke-virtual {p0, v0}, Lcom/rgbotz/tv/Prefs;->setBufferMode(I)V

    .line 51
    invoke-direct {p1}, Lcom/rgbotz/tv/SettingsActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/App;->getStreams()Lcom/rgbotz/tv/core/Streams;

    move-result-object v0

    sget-object v2, Lcom/rgbotz/tv/BufferProfile;->Companion:Lcom/rgbotz/tv/BufferProfile$Companion;

    check-cast p1, Landroid/content/Context;

    invoke-virtual {p0}, Lcom/rgbotz/tv/Prefs;->getBufferMode()I

    move-result v3

    if-ne v3, v1, :cond_0

    goto :goto_0

    :cond_0
    const/4 v1, 0x0

    :goto_0
    invoke-virtual {p0}, Lcom/rgbotz/tv/Prefs;->getSmooth()Z

    move-result p0

    invoke-virtual {v2, p1, v1, p0}, Lcom/rgbotz/tv/BufferProfile$Companion;->of(Landroid/content/Context;ZZ)Lcom/rgbotz/tv/BufferProfile;

    move-result-object p0

    invoke-virtual {p0}, Lcom/rgbotz/tv/BufferProfile;->getAheadMb()I

    move-result p0

    invoke-virtual {v0, p0}, Lcom/rgbotz/tv/core/Streams;->setAheadMb(I)V

    .line 52
    sget-object p0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object p0
.end method

.method private static final render$lambda$6(Lcom/rgbotz/tv/Prefs;)Lkotlin/Unit;
    .locals 1

    .line 53
    invoke-virtual {p0}, Lcom/rgbotz/tv/Prefs;->getSmooth()Z

    move-result v0

    xor-int/lit8 v0, v0, 0x1

    invoke-virtual {p0, v0}, Lcom/rgbotz/tv/Prefs;->setSmooth(Z)V

    sget-object p0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object p0
.end method

.method private static final render$lambda$7(Lcom/rgbotz/tv/Prefs;)Lkotlin/Unit;
    .locals 1

    .line 54
    invoke-virtual {p0}, Lcom/rgbotz/tv/Prefs;->getSoftAudio()Z

    move-result v0

    xor-int/lit8 v0, v0, 0x1

    invoke-virtual {p0, v0}, Lcom/rgbotz/tv/Prefs;->setSoftAudio(Z)V

    sget-object p0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object p0
.end method

.method private static final render$lambda$8(Lcom/rgbotz/tv/Prefs;)Lkotlin/Unit;
    .locals 6

    .line 56
    invoke-virtual {p0}, Lcom/rgbotz/tv/Prefs;->getAudioLang()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    move-result v1

    const/16 v2, 0xca9

    const-string v3, "ta"

    const-string v4, "en"

    const-string v5, "hi"

    if-eq v1, v2, :cond_4

    const/16 v2, 0xd01

    if-eq v1, v2, :cond_2

    const/16 v2, 0xe6d

    if-eq v1, v2, :cond_0

    goto :goto_0

    :cond_0
    invoke-virtual {v0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_1

    goto :goto_0

    :cond_1
    const-string v3, "te"

    goto :goto_1

    :cond_2
    invoke-virtual {v0, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_3

    goto :goto_0

    :cond_3
    move-object v3, v4

    goto :goto_1

    :cond_4
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_5

    :goto_0
    move-object v3, v5

    :cond_5
    :goto_1
    invoke-virtual {p0, v3}, Lcom/rgbotz/tv/Prefs;->setAudioLang(Ljava/lang/String;)V

    .line 57
    sget-object p0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object p0
.end method

.method private static final render$lambda$9(Lcom/rgbotz/tv/Prefs;)Lkotlin/Unit;
    .locals 1

    .line 58
    invoke-virtual {p0}, Lcom/rgbotz/tv/Prefs;->getSubLang()Ljava/lang/String;

    move-result-object v0

    check-cast v0, Ljava/lang/CharSequence;

    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    move-result v0

    if-nez v0, :cond_0

    const-string v0, "en"

    goto :goto_0

    :cond_0
    const-string v0, ""

    :goto_0
    invoke-virtual {p0, v0}, Lcom/rgbotz/tv/Prefs;->setSubLang(Ljava/lang/String;)V

    sget-object p0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object p0
.end method

.method private final row(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;)Landroid/view/View;
    .locals 6
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            "Lkotlin/jvm/functions/Function0<",
            "Lkotlin/Unit;",
            ">;)",
            "Landroid/view/View;"
        }
    .end annotation

    .line 32
    move-object v0, p0

    check-cast v0, Landroid/content/Context;

    invoke-static {v0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    move-result-object v0

    sget v1, Lcom/rgbotz/tv/R$layout;->row_setting:I

    iget-object v2, p0, Lcom/rgbotz/tv/SettingsActivity;->box:Landroid/widget/LinearLayout;

    const/4 v3, 0x0

    const-string v4, "box"

    if-nez v2, :cond_0

    invoke-static {v4}, Lkotlin/jvm/internal/Intrinsics;->throwUninitializedPropertyAccessException(Ljava/lang/String;)V

    move-object v2, v3

    :cond_0
    check-cast v2, Landroid/view/ViewGroup;

    const/4 v5, 0x0

    invoke-virtual {v0, v1, v2, v5}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    move-result-object v0

    .line 33
    sget v1, Lcom/rgbotz/tv/R$id;->title:I

    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v1

    check-cast v1, Landroid/widget/TextView;

    check-cast p1, Ljava/lang/CharSequence;

    invoke-virtual {v1, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 34
    sget p1, Lcom/rgbotz/tv/R$id;->value:I

    invoke-virtual {v0, p1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object p1

    check-cast p1, Landroid/widget/TextView;

    check-cast p2, Ljava/lang/CharSequence;

    invoke-virtual {p1, p2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    if-nez p3, :cond_1

    .line 35
    invoke-virtual {v0, v5}, Landroid/view/View;->setFocusable(Z)V

    const p1, 0x3f59999a    # 0.85f

    invoke-virtual {v0, p1}, Landroid/view/View;->setAlpha(F)V

    goto :goto_0

    :cond_1
    new-instance p1, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda5;

    invoke-direct {p1, p3, p0, v0}, Lcom/rgbotz/tv/SettingsActivity$$ExternalSyntheticLambda5;-><init>(Lkotlin/jvm/functions/Function0;Lcom/rgbotz/tv/SettingsActivity;Landroid/view/View;)V

    invoke-virtual {v0, p1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 36
    :goto_0
    iget-object p1, p0, Lcom/rgbotz/tv/SettingsActivity;->box:Landroid/widget/LinearLayout;

    if-nez p1, :cond_2

    invoke-static {v4}, Lkotlin/jvm/internal/Intrinsics;->throwUninitializedPropertyAccessException(Ljava/lang/String;)V

    goto :goto_1

    :cond_2
    move-object v3, p1

    :goto_1
    invoke-virtual {v3, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 37
    invoke-static {v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNull(Ljava/lang/Object;)V

    return-object v0
.end method

.method private static final row$lambda$2(Lkotlin/jvm/functions/Function0;Lcom/rgbotz/tv/SettingsActivity;Landroid/view/View;Landroid/view/View;)V
    .locals 1

    .line 35
    invoke-interface {p0}, Lkotlin/jvm/functions/Function0;->invoke()Ljava/lang/Object;

    iget-object p0, p1, Lcom/rgbotz/tv/SettingsActivity;->box:Landroid/widget/LinearLayout;

    const/4 p3, 0x0

    const-string v0, "box"

    if-nez p0, :cond_0

    invoke-static {v0}, Lkotlin/jvm/internal/Intrinsics;->throwUninitializedPropertyAccessException(Ljava/lang/String;)V

    move-object p0, p3

    :cond_0
    invoke-virtual {p0, p2}, Landroid/widget/LinearLayout;->indexOfChild(Landroid/view/View;)I

    move-result p0

    invoke-direct {p1}, Lcom/rgbotz/tv/SettingsActivity;->render()V

    iget-object p1, p1, Lcom/rgbotz/tv/SettingsActivity;->box:Landroid/widget/LinearLayout;

    if-nez p1, :cond_1

    invoke-static {v0}, Lkotlin/jvm/internal/Intrinsics;->throwUninitializedPropertyAccessException(Ljava/lang/String;)V

    goto :goto_0

    :cond_1
    move-object p3, p1

    :goto_0
    invoke-virtual {p3, p0}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    move-result-object p0

    if-eqz p0, :cond_2

    invoke-virtual {p0}, Landroid/view/View;->requestFocus()Z

    :cond_2
    return-void
.end method


# virtual methods
.method protected onCreate(Landroid/os/Bundle;)V
    .locals 1

    .line 21
    invoke-super {p0, p1}, Lcom/rgbotz/tv/BaseActivity;->onCreate(Landroid/os/Bundle;)V

    .line 22
    sget p1, Lcom/rgbotz/tv/R$layout;->activity_settings:I

    invoke-virtual {p0, p1}, Lcom/rgbotz/tv/SettingsActivity;->setContentView(I)V

    .line 23
    sget p1, Lcom/rgbotz/tv/R$id;->rows:I

    invoke-virtual {p0, p1}, Lcom/rgbotz/tv/SettingsActivity;->findViewById(I)Landroid/view/View;

    move-result-object p1

    check-cast p1, Landroid/widget/LinearLayout;

    iput-object p1, p0, Lcom/rgbotz/tv/SettingsActivity;->box:Landroid/widget/LinearLayout;

    .line 24
    invoke-direct {p0}, Lcom/rgbotz/tv/SettingsActivity;->render()V

    .line 25
    iget-object p1, p0, Lcom/rgbotz/tv/SettingsActivity;->box:Landroid/widget/LinearLayout;

    if-nez p1, :cond_0

    const-string p1, "box"

    invoke-static {p1}, Lkotlin/jvm/internal/Intrinsics;->throwUninitializedPropertyAccessException(Ljava/lang/String;)V

    const/4 p1, 0x0

    :cond_0
    const/4 v0, 0x1

    invoke-virtual {p1, v0}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    move-result-object p1

    if-eqz p1, :cond_1

    invoke-virtual {p1}, Landroid/view/View;->requestFocus()Z

    :cond_1
    return-void
.end method

.method protected onPause()V
    .locals 2

    .line 29
    invoke-super {p0}, Lcom/rgbotz/tv/BaseActivity;->onPause()V

    invoke-direct {p0}, Lcom/rgbotz/tv/SettingsActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/App;->getLib()Lcom/rgbotz/tv/core/Library;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/core/Library;->getListeners()Ljava/util/concurrent/CopyOnWriteArrayList;

    move-result-object v0

    iget-object v1, p0, Lcom/rgbotz/tv/SettingsActivity;->libListener:Lkotlin/jvm/functions/Function0;

    invoke-virtual {v0, v1}, Ljava/util/concurrent/CopyOnWriteArrayList;->remove(Ljava/lang/Object;)Z

    return-void
.end method

.method protected onResume()V
    .locals 2

    .line 28
    invoke-super {p0}, Lcom/rgbotz/tv/BaseActivity;->onResume()V

    invoke-direct {p0}, Lcom/rgbotz/tv/SettingsActivity;->getApp()Lcom/rgbotz/tv/App;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/App;->getLib()Lcom/rgbotz/tv/core/Library;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/core/Library;->getListeners()Ljava/util/concurrent/CopyOnWriteArrayList;

    move-result-object v0

    iget-object v1, p0, Lcom/rgbotz/tv/SettingsActivity;->libListener:Lkotlin/jvm/functions/Function0;

    invoke-virtual {v0, v1}, Ljava/util/concurrent/CopyOnWriteArrayList;->add(Ljava/lang/Object;)Z

    return-void
.end method
