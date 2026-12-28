package com.rctv.iptv

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.media3.ui.PlayerView
import com.rgbotz.tv.R
import java.util.concurrent.Executors

/**
 * IPTV PLAYER SCREEN (fullscreen) — blank screen fix ka showcase:
 *  - hamesha loader dikhega (kabhi khaali black screen nahi),
 *  - server switch par live status ("Server 2/2 • VZY — try kar rahe hain…"),
 *  - fail hone par clear error + "Dobara try karo" button,
 *  - video READY hote hi loader hide + video visible.
 */
class IptvPlayerActivity : Activity(), IptvPlayerManager.Callback {

    private val repo get() = IptvRepository.get(this)
    private val executor = Executors.newSingleThreadExecutor()
    private var playerManager: IptvPlayerManager? = null
    private var channel: IptvChannel? = null

    private lateinit var playerView: PlayerView
    private lateinit var loader: View
    private lateinit var errorBox: View
    private lateinit var errorText: TextView
    private lateinit var serverStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_iptv_player)

        playerView = findViewById(R.id.playerView)
        loader = findViewById(R.id.playerLoader)
        errorBox = findViewById(R.id.playerErrorBox)
        errorText = findViewById(R.id.playerErrorText)
        serverStatus = findViewById(R.id.serverStatus)

        findViewById<View>(R.id.playerBackBtn).setOnClickListener { finish() }
        findViewById<View>(R.id.playerRetryBtn).setOnClickListener {
            errorBox.visibility = View.GONE
            playerManager?.retry()
        }

        val channelName = intent.getStringExtra("channelName") ?: ""
        channel = repo.cachedChannels().firstOrNull {
            M3uParser.normalize(it.name) == M3uParser.normalize(channelName)
        }

        playerManager = IptvPlayerManager(this, this)
        playerManager?.attach(playerView)
        showChannel()
    }

    private fun showChannel() {
        val ch = channel ?: run {
            errorText.text = "Channel list me nahi mila — IPTV home se dobara kholo."
            errorBox.visibility = View.VISIBLE
            return
        }
        findViewById<TextView>(R.id.channelTitle).text = ch.name
        playerManager?.play(ch)
    }

    // ---------------- IptvPlayerManager.Callback ----------------

    override fun onBuffering(show: Boolean) {
        runOnUiThread {
            loader.visibility = if (show && errorBox.visibility != View.VISIBLE) View.VISIBLE else View.GONE
        }
    }

    override fun onPlaying(spec: StreamSpec, serverIndex: Int, serverCount: Int) {
        runOnUiThread {
            loader.visibility = View.GONE
            errorBox.visibility = View.GONE
            serverStatus.text = "Server ${serverIndex + 1}/$serverCount • ${spec.serverTag}  •  chal raha hai"
        }
    }

    override fun onAttempt(
        spec: StreamSpec, serverIndex: Int, serverCount: Int,
        uaIndex: Int, uaCount: Int, autoSwitchedFromError: String?
    ) {
        runOnUiThread {
            loader.visibility = View.VISIBLE
            errorBox.visibility = View.GONE
            serverStatus.text = buildString {
                append("Server ${serverIndex + 1}/$serverCount • ${spec.serverTag}")
                if (uaCount > 1) append("  •  UA ${uaIndex + 1}/$uaCount")
                append("  •  chalu ho raha hai…")
                if (autoSwitchedFromError != null) {
                    append("\n(pichla attempt fail: $autoSwitchedFromError — auto switch)")
                }
            }
        }
    }

    override fun onAllServersFailed(message: String) {
        runOnUiThread {
            loader.visibility = View.GONE
            errorBox.visibility = View.VISIBLE
            errorText.text = message
        }
    }

    // ---------------- lifecycle ----------------

    override fun onStop() {
        super.onStop()
        playerManager?.let { /* keep playing in background not needed; pause */ }
        // IPTV background me chalana optional hai; default: player pause ho jaye
        playerView.player?.playWhenReady = false
    }

    override fun onDestroy() {
        super.onDestroy()
        playerManager?.release()
        playerManager = null
        executor.shutdown()
    }
}
