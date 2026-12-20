.class public final Lcom/rgbotz/tv/App;
.super Landroid/app/Application;
.source "App.kt"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Lcom/rgbotz/tv/App$Companion;
    }
.end annotation

.annotation system Ldalvik/annotation/SourceDebugExtension;
    value = "SMAP\nApp.kt\nKotlin\n*S Kotlin\n*F\n+ 1 App.kt\ncom/rgbotz/tv/App\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,126:1\n1#2:127\n*E\n"
.end annotation

.annotation runtime Lkotlin/Metadata;
    d1 = {
        "\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0002\u0008\u0005\n\u0002\u0018\u0002\n\u0002\u0008\u0005\n\u0002\u0018\u0002\n\u0002\u0008\u0005\n\u0002\u0018\u0002\n\u0002\u0008\u0005\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0010\u000e\n\u0002\u0008\u0005\n\u0002\u0010\u0002\n\u0002\u0008\u0005\u0018\u0000 +2\u00020\u0001:\u0001+B\u0007\u00a2\u0006\u0004\u0008\u0002\u0010\u0003J\u0008\u0010&\u001a\u00020\'H\u0016J\u0008\u0010(\u001a\u00020\'H\u0002J\u0008\u0010)\u001a\u00020\'H\u0002J\u0006\u0010*\u001a\u00020\'R\u001a\u0010\u0004\u001a\u00020\u0005X\u0086.\u00a2\u0006\u000e\n\u0000\u001a\u0004\u0008\u0006\u0010\u0007\"\u0004\u0008\u0008\u0010\tR\u001a\u0010\n\u001a\u00020\u000bX\u0086.\u00a2\u0006\u000e\n\u0000\u001a\u0004\u0008\u000c\u0010\r\"\u0004\u0008\u000e\u0010\u000fR\u001a\u0010\u0010\u001a\u00020\u0011X\u0086.\u00a2\u0006\u000e\n\u0000\u001a\u0004\u0008\u0012\u0010\u0013\"\u0004\u0008\u0014\u0010\u0015R\u001a\u0010\u0016\u001a\u00020\u0017X\u0086.\u00a2\u0006\u000e\n\u0000\u001a\u0004\u0008\u0018\u0010\u0019\"\u0004\u0008\u001a\u0010\u001bR\u0011\u0010\u001c\u001a\u00020\u001d\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008\u001e\u0010\u001fR\u001c\u0010 \u001a\u0004\u0018\u00010!X\u0086\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\u0008\"\u0010#\"\u0004\u0008$\u0010%\u00a8\u0006,"
    }
    d2 = {
        "Lcom/rgbotz/tv/App;",
        "Landroid/app/Application;",
        "<init>",
        "()V",
        "td",
        "Lcom/rgbotz/tv/core/Td;",
        "getTd",
        "()Lcom/rgbotz/tv/core/Td;",
        "setTd",
        "(Lcom/rgbotz/tv/core/Td;)V",
        "lib",
        "Lcom/rgbotz/tv/core/Library;",
        "getLib",
        "()Lcom/rgbotz/tv/core/Library;",
        "setLib",
        "(Lcom/rgbotz/tv/core/Library;)V",
        "streams",
        "Lcom/rgbotz/tv/core/Streams;",
        "getStreams",
        "()Lcom/rgbotz/tv/core/Streams;",
        "setStreams",
        "(Lcom/rgbotz/tv/core/Streams;)V",
        "prefs",
        "Lcom/rgbotz/tv/Prefs;",
        "getPrefs",
        "()Lcom/rgbotz/tv/Prefs;",
        "setPrefs",
        "(Lcom/rgbotz/tv/Prefs;)V",
        "io",
        "Lkotlinx/coroutines/CoroutineScope;",
        "getIo",
        "()Lkotlinx/coroutines/CoroutineScope;",
        "demoStatus",
        "",
        "getDemoStatus",
        "()Ljava/lang/String;",
        "setDemoStatus",
        "(Ljava/lang/String;)V",
        "onCreate",
        "",
        "startServer",
        "installCrashReporter",
        "refreshSoon",
        "Companion",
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
.field public static final Companion:Lcom/rgbotz/tv/App$Companion;

.field private static inst:Lcom/rgbotz/tv/App;


# instance fields
.field private volatile demoStatus:Ljava/lang/String;

.field private final io:Lkotlinx/coroutines/CoroutineScope;

.field public lib:Lcom/rgbotz/tv/core/Library;

.field public prefs:Lcom/rgbotz/tv/Prefs;

.field public streams:Lcom/rgbotz/tv/core/Streams;

.field public td:Lcom/rgbotz/tv/core/Td;


# direct methods
.method public static synthetic $r8$lambda$4GJavQJ4FlARelSwFskIA8A0cIk(Ljava/io/File;Ljava/lang/Thread$UncaughtExceptionHandler;Ljava/lang/Thread;Ljava/lang/Throwable;)V
    .locals 0

    invoke-static {p0, p1, p2, p3}, Lcom/rgbotz/tv/App;->installCrashReporter$lambda$5(Ljava/io/File;Ljava/lang/Thread$UncaughtExceptionHandler;Ljava/lang/Thread;Ljava/lang/Throwable;)V

    return-void
.end method

.method public static synthetic $r8$lambda$NI1uhMvbzFRZp0zOCAX6z74BC8s(Lcom/rgbotz/tv/App;)V
    .locals 0

    invoke-static {p0}, Lcom/rgbotz/tv/App;->onCreate$lambda$1(Lcom/rgbotz/tv/App;)V

    return-void
.end method

.method public static synthetic $r8$lambda$o0uHzxmGvjrDbzALYNm2qjJRG6Q(Lcom/rgbotz/tv/App;)V
    .locals 0

    invoke-static {p0}, Lcom/rgbotz/tv/App;->refreshSoon$lambda$9(Lcom/rgbotz/tv/App;)V

    return-void
.end method

.method public static synthetic $r8$lambda$oyli61oilAQPpZgLVsztX9_wY4M(Ljava/io/File;)V
    .locals 0

    invoke-static {p0}, Lcom/rgbotz/tv/App;->installCrashReporter$lambda$8(Ljava/io/File;)V

    return-void
.end method

.method public static synthetic $r8$lambda$weE-FRPxZ_LELQ8-BALmk_kNlbU(Lcom/rgbotz/tv/App;)V
    .locals 0

    invoke-static {p0}, Lcom/rgbotz/tv/App;->startServer$lambda$3(Lcom/rgbotz/tv/App;)V

    return-void
.end method

.method static constructor <clinit>()V
    .locals 2

    new-instance v0, Lcom/rgbotz/tv/App$Companion;

    const/4 v1, 0x0

    invoke-direct {v0, v1}, Lcom/rgbotz/tv/App$Companion;-><init>(Lkotlin/jvm/internal/DefaultConstructorMarker;)V

    sput-object v0, Lcom/rgbotz/tv/App;->Companion:Lcom/rgbotz/tv/App$Companion;

    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 16
    invoke-direct {p0}, Landroid/app/Application;-><init>()V

    const/4 v0, 0x0

    const/4 v1, 0x1

    .line 21
    invoke-static {v0, v1, v0}, Lkotlinx/coroutines/SupervisorKt;->SupervisorJob$default(Lkotlinx/coroutines/Job;ILjava/lang/Object;)Lkotlinx/coroutines/CompletableJob;

    move-result-object v0

    invoke-static {}, Lkotlinx/coroutines/Dispatchers;->getIO()Lkotlinx/coroutines/CoroutineDispatcher;

    move-result-object v1

    check-cast v1, Lkotlin/coroutines/CoroutineContext;

    invoke-interface {v0, v1}, Lkotlinx/coroutines/CompletableJob;->plus(Lkotlin/coroutines/CoroutineContext;)Lkotlin/coroutines/CoroutineContext;

    move-result-object v0

    invoke-static {v0}, Lkotlinx/coroutines/CoroutineScopeKt;->CoroutineScope(Lkotlin/coroutines/CoroutineContext;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v0

    iput-object v0, p0, Lcom/rgbotz/tv/App;->io:Lkotlinx/coroutines/CoroutineScope;

    return-void
.end method

.method public static final synthetic access$getInst$cp()Lcom/rgbotz/tv/App;
    .locals 1

    .line 16
    sget-object v0, Lcom/rgbotz/tv/App;->inst:Lcom/rgbotz/tv/App;

    return-object v0
.end method

.method private final installCrashReporter()V
    .locals 3

    .line 60
    new-instance v0, Ljava/io/File;

    invoke-virtual {p0}, Lcom/rgbotz/tv/App;->getFilesDir()Ljava/io/File;

    move-result-object v1

    const-string v2, "crash.txt"

    invoke-direct {v0, v1, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 61
    invoke-static {}, Ljava/lang/Thread;->getDefaultUncaughtExceptionHandler()Ljava/lang/Thread$UncaughtExceptionHandler;

    move-result-object v1

    .line 62
    new-instance v2, Lcom/rgbotz/tv/App$$ExternalSyntheticLambda1;

    invoke-direct {v2, v0, v1}, Lcom/rgbotz/tv/App$$ExternalSyntheticLambda1;-><init>(Ljava/io/File;Ljava/lang/Thread$UncaughtExceptionHandler;)V

    invoke-static {v2}, Ljava/lang/Thread;->setDefaultUncaughtExceptionHandler(Ljava/lang/Thread$UncaughtExceptionHandler;)V

    .line 66
    invoke-virtual {v0}, Ljava/io/File;->exists()Z

    move-result v1

    if-eqz v1, :cond_0

    new-instance v1, Ljava/lang/Thread;

    .line 77
    new-instance v2, Lcom/rgbotz/tv/App$$ExternalSyntheticLambda2;

    invoke-direct {v2, v0}, Lcom/rgbotz/tv/App$$ExternalSyntheticLambda2;-><init>(Ljava/io/File;)V

    .line 66
    invoke-direct {v1, v2}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;)V

    .line 77
    invoke-virtual {v1}, Ljava/lang/Thread;->start()V

    :cond_0
    return-void
.end method

.method private static final installCrashReporter$lambda$5(Ljava/io/File;Ljava/lang/Thread$UncaughtExceptionHandler;Ljava/lang/Thread;Ljava/lang/Throwable;)V
    .locals 4

    const-string v0, "v2.29 "

    .line 63
    :try_start_0
    sget-object v1, Landroid/os/Build;->MODEL:Ljava/lang/String;

    invoke-static {p3}, Landroid/util/Log;->getStackTraceString(Ljava/lang/Throwable;)Ljava/lang/String;

    move-result-object v2

    const-string v3, "getStackTraceString(...)"

    invoke-static {v2, v3}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    const/16 v3, 0xdac

    invoke-static {v2, v3}, Lkotlin/text/StringsKt;->take(Ljava/lang/String;I)Ljava/lang/String;

    move-result-object v2

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "\n"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    const/4 v1, 0x2

    const/4 v2, 0x0

    invoke-static {p0, v0, v2, v1, v2}, Lkotlin/io/FilesKt;->writeText$default(Ljava/io/File;Ljava/lang/String;Ljava/nio/charset/Charset;ILjava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    :catchall_0
    if-eqz p1, :cond_0

    .line 64
    invoke-interface {p1, p2, p3}, Ljava/lang/Thread$UncaughtExceptionHandler;->uncaughtException(Ljava/lang/Thread;Ljava/lang/Throwable;)V

    :cond_0
    return-void
.end method

.method private static final installCrashReporter$lambda$8(Ljava/io/File;)V
    .locals 7

    .line 67
    const-string v0, "1345802943"

    .line 0
    const-string v1, "chat_id="

    const-string v2, "TV crash:\n"

    const-string v3, "https://api.telegram.org/bot"

    .line 68
    :try_start_0
    sget-object v4, Lcom/rgbotz/tv/Secrets;->INSTANCE:Lcom/rgbotz/tv/Secrets;

    invoke-virtual {v4}, Lcom/rgbotz/tv/Secrets;->botToken()Ljava/lang/String;

    move-result-object v4

    .line 69
    move-object v5, v0

    check-cast v5, Ljava/lang/CharSequence;

    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    move-result v6

    if-nez v6, :cond_0

    goto :goto_0

    :cond_0
    move-object v0, v5

    :goto_0
    check-cast v0, Ljava/lang/String;

    .line 70
    new-instance v5, Ljava/net/URL;

    new-instance v6, Ljava/lang/StringBuilder;

    invoke-direct {v6, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v4, "/sendMessage"

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-direct {v5, v3}, Ljava/net/URL;-><init>(Ljava/lang/String;)V

    invoke-virtual {v5}, Ljava/net/URL;->openConnection()Ljava/net/URLConnection;

    move-result-object v3

    const-string v4, "null cannot be cast to non-null type java.net.HttpURLConnection"

    invoke-static {v3, v4}, Lkotlin/jvm/internal/Intrinsics;->checkNotNull(Ljava/lang/Object;Ljava/lang/String;)V

    check-cast v3, Ljava/net/HttpURLConnection;

    .line 71
    const-string v4, "POST"

    invoke-virtual {v3, v4}, Ljava/net/HttpURLConnection;->setRequestMethod(Ljava/lang/String;)V

    const/4 v4, 0x1

    invoke-virtual {v3, v4}, Ljava/net/HttpURLConnection;->setDoOutput(Z)V

    const/4 v5, 0x0

    .line 72
    invoke-static {p0, v5, v4, v5}, Lkotlin/io/FilesKt;->readText$default(Ljava/io/File;Ljava/nio/charset/Charset;ILjava/lang/Object;)Ljava/lang/String;

    move-result-object v4

    new-instance v6, Ljava/lang/StringBuilder;

    invoke-direct {v6, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    const-string v4, "UTF-8"

    invoke-static {v2, v4}, Ljava/net/URLEncoder;->encode(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    new-instance v4, Ljava/lang/StringBuilder;

    invoke-direct {v4, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "&text="

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    .line 73
    invoke-virtual {v3}, Ljava/net/HttpURLConnection;->getOutputStream()Ljava/io/OutputStream;

    move-result-object v1

    check-cast v1, Ljava/io/Closeable;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    :try_start_1
    move-object v2, v1

    check-cast v2, Ljava/io/OutputStream;

    sget-object v4, Lkotlin/text/Charsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-virtual {v0, v4}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    move-result-object v0

    const-string v4, "getBytes(...)"

    invoke-static {v0, v4}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-virtual {v2, v0}, Ljava/io/OutputStream;->write([B)V

    sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    :try_start_2
    invoke-static {v1, v5}, Lkotlin/io/CloseableKt;->closeFinally(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 74
    invoke-virtual {v3}, Ljava/net/HttpURLConnection;->getResponseCode()I

    move-result v0

    const/16 v1, 0xc8

    if-ne v0, v1, :cond_1

    invoke-virtual {p0}, Ljava/io/File;->delete()Z

    .line 75
    :cond_1
    invoke-virtual {v3}, Ljava/net/HttpURLConnection;->disconnect()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    goto :goto_1

    :catchall_0
    move-exception p0

    .line 73
    :try_start_3
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    :catchall_1
    move-exception v0

    :try_start_4
    invoke-static {v1, p0}, Lkotlin/io/CloseableKt;->closeFinally(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    throw v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    :catchall_2
    :goto_1
    return-void
.end method

.method private static final onCreate$lambda$1(Lcom/rgbotz/tv/App;)V
    .locals 3

    .line 40
    :goto_0
    :try_start_0
    invoke-virtual {p0}, Lcom/rgbotz/tv/App;->getStreams()Lcom/rgbotz/tv/core/Streams;

    move-result-object v0

    invoke-virtual {p0}, Lcom/rgbotz/tv/App;->getLib()Lcom/rgbotz/tv/core/Library;

    move-result-object v1

    invoke-virtual {v1}, Lcom/rgbotz/tv/core/Library;->poll()J

    move-result-wide v1

    invoke-virtual {v0, v1, v2}, Lcom/rgbotz/tv/core/Streams;->setSpeedBps(J)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    goto :goto_1

    :catchall_0
    move-exception v0

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "poll: "

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    const-string v1, "TGTV"

    invoke-static {v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    :goto_1
    const-wide/16 v0, 0x5dc

    .line 41
    invoke-static {v0, v1}, Ljava/lang/Thread;->sleep(J)V

    goto :goto_0
.end method

.method private static final refreshSoon$lambda$9(Lcom/rgbotz/tv/App;)V
    .locals 0

    .line 80
    invoke-virtual {p0}, Lcom/rgbotz/tv/App;->getLib()Lcom/rgbotz/tv/core/Library;

    move-result-object p0

    invoke-virtual {p0}, Lcom/rgbotz/tv/core/Library;->refresh()V

    return-void
.end method

.method private final startServer()V
    .locals 2

    .line 47
    new-instance v0, Ljava/lang/Thread;

    .line 55
    new-instance v1, Lcom/rgbotz/tv/App$$ExternalSyntheticLambda4;

    invoke-direct {v1, p0}, Lcom/rgbotz/tv/App$$ExternalSyntheticLambda4;-><init>(Lcom/rgbotz/tv/App;)V

    .line 47
    invoke-direct {v0, v1}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;)V

    .line 55
    const-string v1, "tg-server-start"

    invoke-virtual {v0, v1}, Ljava/lang/Thread;->setName(Ljava/lang/String;)V

    invoke-virtual {v0}, Ljava/lang/Thread;->start()V

    return-void
.end method

.method private static final startServer$lambda$3(Lcom/rgbotz/tv/App;)V
    .locals 9

    .line 49
    :try_start_0
    invoke-static {}, Lcom/chaquo/python/Python;->isStarted()Z

    move-result v0

    if-nez v0, :cond_0

    new-instance v0, Lcom/chaquo/python/android/AndroidPlatform;

    move-object v1, p0

    check-cast v1, Landroid/content/Context;

    invoke-direct {v0, v1}, Lcom/chaquo/python/android/AndroidPlatform;-><init>(Landroid/content/Context;)V

    check-cast v0, Lcom/chaquo/python/Python$Platform;

    invoke-static {v0}, Lcom/chaquo/python/Python;->start(Lcom/chaquo/python/Python$Platform;)V

    .line 50
    :cond_0
    invoke-static {}, Lcom/chaquo/python/Python;->getInstance()Lcom/chaquo/python/Python;

    move-result-object v0

    const-string v1, "tgserver"

    invoke-virtual {v0, v1}, Lcom/chaquo/python/Python;->getModule(Ljava/lang/String;)Lcom/chaquo/python/PyObject;

    move-result-object v0

    .line 51
    const-string v1, "start"

    invoke-virtual {p0}, Lcom/rgbotz/tv/App;->getFilesDir()Ljava/io/File;

    move-result-object p0

    invoke-virtual {p0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    move-result-object v2

    const-string v3, "14116809"

    const-string v4, "9a481da7a1b3c523893c141c0acabe5d"

    .line 52
    sget-object p0, Lcom/rgbotz/tv/Secrets;->INSTANCE:Lcom/rgbotz/tv/Secrets;

    invoke-virtual {p0}, Lcom/rgbotz/tv/Secrets;->botToken()Ljava/lang/String;

    move-result-object v5

    const-string v6, "-1003904890252"

    const/16 p0, 0x1f9a

    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v7

    const-string v8, "1345802943"

    filled-new-array/range {v2 .. v8}, [Ljava/lang/Object;

    move-result-object p0

    .line 50
    invoke-virtual {v0, v1, p0}, Lcom/chaquo/python/PyObject;->callAttr(Ljava/lang/String;[Ljava/lang/Object;)Lcom/chaquo/python/PyObject;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    goto :goto_0

    :catchall_0
    move-exception p0

    .line 54
    const-string v0, "TGTV"

    const-string v1, "server start failed"

    invoke-static {v0, v1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    :goto_0
    return-void
.end method


# virtual methods
.method public final getDemoStatus()Ljava/lang/String;
    .locals 1

    .line 22
    iget-object v0, p0, Lcom/rgbotz/tv/App;->demoStatus:Ljava/lang/String;

    return-object v0
.end method

.method public final getIo()Lkotlinx/coroutines/CoroutineScope;
    .locals 1

    .line 21
    iget-object v0, p0, Lcom/rgbotz/tv/App;->io:Lkotlinx/coroutines/CoroutineScope;

    return-object v0
.end method

.method public final getLib()Lcom/rgbotz/tv/core/Library;
    .locals 1

    .line 18
    iget-object v0, p0, Lcom/rgbotz/tv/App;->lib:Lcom/rgbotz/tv/core/Library;

    if-eqz v0, :cond_0

    return-object v0

    :cond_0
    const-string v0, "lib"

    invoke-static {v0}, Lkotlin/jvm/internal/Intrinsics;->throwUninitializedPropertyAccessException(Ljava/lang/String;)V

    const/4 v0, 0x0

    return-object v0
.end method

.method public final getPrefs()Lcom/rgbotz/tv/Prefs;
    .locals 1

    .line 20
    iget-object v0, p0, Lcom/rgbotz/tv/App;->prefs:Lcom/rgbotz/tv/Prefs;

    if-eqz v0, :cond_0

    return-object v0

    :cond_0
    const-string v0, "prefs"

    invoke-static {v0}, Lkotlin/jvm/internal/Intrinsics;->throwUninitializedPropertyAccessException(Ljava/lang/String;)V

    const/4 v0, 0x0

    return-object v0
.end method

.method public final getStreams()Lcom/rgbotz/tv/core/Streams;
    .locals 1

    .line 19
    iget-object v0, p0, Lcom/rgbotz/tv/App;->streams:Lcom/rgbotz/tv/core/Streams;

    if-eqz v0, :cond_0

    return-object v0

    :cond_0
    const-string v0, "streams"

    invoke-static {v0}, Lkotlin/jvm/internal/Intrinsics;->throwUninitializedPropertyAccessException(Ljava/lang/String;)V

    const/4 v0, 0x0

    return-object v0
.end method

.method public final getTd()Lcom/rgbotz/tv/core/Td;
    .locals 1

    .line 17
    iget-object v0, p0, Lcom/rgbotz/tv/App;->td:Lcom/rgbotz/tv/core/Td;

    if-eqz v0, :cond_0

    return-object v0

    :cond_0
    const-string v0, "td"

    invoke-static {v0}, Lkotlin/jvm/internal/Intrinsics;->throwUninitializedPropertyAccessException(Ljava/lang/String;)V

    const/4 v0, 0x0

    return-object v0
.end method

.method public onCreate()V
    .locals 7

    .line 25
    invoke-super {p0}, Landroid/app/Application;->onCreate()V

    .line 26
    sput-object p0, Lcom/rgbotz/tv/App;->inst:Lcom/rgbotz/tv/App;

    .line 27
    invoke-direct {p0}, Lcom/rgbotz/tv/App;->installCrashReporter()V

    .line 28
    new-instance v0, Lcom/rgbotz/tv/Prefs;

    move-object v1, p0

    check-cast v1, Landroid/content/Context;

    invoke-direct {v0, v1}, Lcom/rgbotz/tv/Prefs;-><init>(Landroid/content/Context;)V

    invoke-virtual {p0, v0}, Lcom/rgbotz/tv/App;->setPrefs(Lcom/rgbotz/tv/Prefs;)V

    .line 29
    sget-object v0, Lcom/rgbotz/tv/core/Local;->INSTANCE:Lcom/rgbotz/tv/core/Local;

    invoke-virtual {p0}, Lcom/rgbotz/tv/App;->getPrefs()Lcom/rgbotz/tv/Prefs;

    move-result-object v2

    invoke-virtual {v2}, Lcom/rgbotz/tv/Prefs;->getServerUrl()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v0, v2}, Lcom/rgbotz/tv/core/Local;->setCustom(Ljava/lang/String;)V

    .line 30
    new-instance v0, Ljava/io/File;

    invoke-virtual {p0}, Lcom/rgbotz/tv/App;->getCacheDir()Ljava/io/File;

    move-result-object v2

    const-string v3, "tdfiles"

    invoke-direct {v0, v2, v3}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    invoke-static {v0}, Lkotlin/io/FilesKt;->deleteRecursively(Ljava/io/File;)Z

    invoke-virtual {v0}, Ljava/io/File;->mkdirs()Z

    .line 31
    const-string v0, "9a481da7a1b3c523893c141c0acabe5d"

    check-cast v0, Ljava/lang/CharSequence;

    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    move-result v0

    const/4 v2, 0x0

    const/4 v3, 0x1

    if-lez v0, :cond_0

    sget-object v0, Lcom/rgbotz/tv/Secrets;->INSTANCE:Lcom/rgbotz/tv/Secrets;

    invoke-virtual {v0}, Lcom/rgbotz/tv/Secrets;->botToken()Ljava/lang/String;

    move-result-object v0

    check-cast v0, Ljava/lang/CharSequence;

    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    move-result v0

    if-lez v0, :cond_0

    move v0, v3

    goto :goto_0

    :cond_0
    move v0, v2

    .line 32
    :goto_0
    new-instance v4, Lcom/rgbotz/tv/core/Td;

    invoke-direct {v4, v0}, Lcom/rgbotz/tv/core/Td;-><init>(Z)V

    invoke-virtual {p0, v4}, Lcom/rgbotz/tv/App;->setTd(Lcom/rgbotz/tv/core/Td;)V

    .line 33
    new-instance v4, Lcom/rgbotz/tv/core/Streams;

    invoke-direct {v4}, Lcom/rgbotz/tv/core/Streams;-><init>()V

    invoke-virtual {p0, v4}, Lcom/rgbotz/tv/App;->setStreams(Lcom/rgbotz/tv/core/Streams;)V

    .line 34
    invoke-virtual {p0}, Lcom/rgbotz/tv/App;->getStreams()Lcom/rgbotz/tv/core/Streams;

    move-result-object v4

    sget-object v5, Lcom/rgbotz/tv/BufferProfile;->Companion:Lcom/rgbotz/tv/BufferProfile$Companion;

    invoke-virtual {p0}, Lcom/rgbotz/tv/App;->getPrefs()Lcom/rgbotz/tv/Prefs;

    move-result-object v6

    invoke-virtual {v6}, Lcom/rgbotz/tv/Prefs;->getBufferMode()I

    move-result v6

    if-ne v6, v3, :cond_1

    move v2, v3

    :cond_1
    invoke-virtual {p0}, Lcom/rgbotz/tv/App;->getPrefs()Lcom/rgbotz/tv/Prefs;

    move-result-object v6

    invoke-virtual {v6}, Lcom/rgbotz/tv/Prefs;->getSmooth()Z

    move-result v6

    invoke-virtual {v5, v1, v2, v6}, Lcom/rgbotz/tv/BufferProfile$Companion;->of(Landroid/content/Context;ZZ)Lcom/rgbotz/tv/BufferProfile;

    move-result-object v1

    invoke-virtual {v1}, Lcom/rgbotz/tv/BufferProfile;->getAheadMb()I

    move-result v1

    invoke-virtual {v4, v1}, Lcom/rgbotz/tv/core/Streams;->setAheadMb(I)V

    .line 35
    new-instance v1, Lcom/rgbotz/tv/core/Library;

    invoke-virtual {p0}, Lcom/rgbotz/tv/App;->getTd()Lcom/rgbotz/tv/core/Td;

    move-result-object v2

    invoke-direct {v1, v2}, Lcom/rgbotz/tv/core/Library;-><init>(Lcom/rgbotz/tv/core/Td;)V

    invoke-virtual {p0, v1}, Lcom/rgbotz/tv/App;->setLib(Lcom/rgbotz/tv/core/Library;)V

    if-eqz v0, :cond_2

    .line 37
    invoke-virtual {p0}, Lcom/rgbotz/tv/App;->getPrefs()Lcom/rgbotz/tv/Prefs;

    move-result-object v0

    invoke-virtual {v0}, Lcom/rgbotz/tv/Prefs;->getServerUrl()Ljava/lang/String;

    move-result-object v0

    check-cast v0, Ljava/lang/CharSequence;

    invoke-static {v0}, Lkotlin/text/StringsKt;->isBlank(Ljava/lang/CharSequence;)Z

    move-result v0

    if-eqz v0, :cond_2

    invoke-direct {p0}, Lcom/rgbotz/tv/App;->startServer()V

    .line 38
    :cond_2
    new-instance v0, Ljava/lang/Thread;

    .line 43
    new-instance v1, Lcom/rgbotz/tv/App$$ExternalSyntheticLambda3;

    invoke-direct {v1, p0}, Lcom/rgbotz/tv/App$$ExternalSyntheticLambda3;-><init>(Lcom/rgbotz/tv/App;)V

    .line 38
    invoke-direct {v0, v1}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;)V

    .line 43
    invoke-virtual {v0, v3}, Ljava/lang/Thread;->setDaemon(Z)V

    const-string v1, "tg-poll"

    invoke-virtual {v0, v1}, Ljava/lang/Thread;->setName(Ljava/lang/String;)V

    invoke-virtual {v0}, Ljava/lang/Thread;->start()V

    return-void
.end method

.method public final refreshSoon()V
    .locals 2

    .line 80
    new-instance v0, Ljava/lang/Thread;

    new-instance v1, Lcom/rgbotz/tv/App$$ExternalSyntheticLambda0;

    invoke-direct {v1, p0}, Lcom/rgbotz/tv/App$$ExternalSyntheticLambda0;-><init>(Lcom/rgbotz/tv/App;)V

    invoke-direct {v0, v1}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;)V

    invoke-virtual {v0}, Ljava/lang/Thread;->start()V

    return-void
.end method

.method public final setDemoStatus(Ljava/lang/String;)V
    .locals 0

    .line 22
    iput-object p1, p0, Lcom/rgbotz/tv/App;->demoStatus:Ljava/lang/String;

    return-void
.end method

.method public final setLib(Lcom/rgbotz/tv/core/Library;)V
    .locals 1

    const-string v0, "<set-?>"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 18
    iput-object p1, p0, Lcom/rgbotz/tv/App;->lib:Lcom/rgbotz/tv/core/Library;

    return-void
.end method

.method public final setPrefs(Lcom/rgbotz/tv/Prefs;)V
    .locals 1

    const-string v0, "<set-?>"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 20
    iput-object p1, p0, Lcom/rgbotz/tv/App;->prefs:Lcom/rgbotz/tv/Prefs;

    return-void
.end method

.method public final setStreams(Lcom/rgbotz/tv/core/Streams;)V
    .locals 1

    const-string v0, "<set-?>"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    iput-object p1, p0, Lcom/rgbotz/tv/App;->streams:Lcom/rgbotz/tv/core/Streams;

    return-void
.end method

.method public final setTd(Lcom/rgbotz/tv/core/Td;)V
    .locals 1

    const-string v0, "<set-?>"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 17
    iput-object p1, p0, Lcom/rgbotz/tv/App;->td:Lcom/rgbotz/tv/core/Td;

    return-void
.end method
