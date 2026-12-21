package de.christinecoenen.code.zapp.tv.player

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import android.view.KeyEvent
import androidx.fragment.app.FragmentActivity
import de.christinecoenen.code.zapp.R
import de.christinecoenen.code.zapp.app.settings.repository.SettingsRepository
import de.christinecoenen.code.zapp.app.player.VideoInfo
import de.christinecoenen.code.zapp.repositories.ChannelRepository
import org.koin.android.ext.android.inject

class PlayerActivity : FragmentActivity() {

	companion object {

		const val EXTRA_VIDEO_INFO: String = "EXTRA_VIDEO_INFO"
		const val EXTRA_CHANNEL_ID: String = "EXTRA_CHANNEL_ID"

		fun getStartIntent(
			context: Context,
			videoInfo: VideoInfo,
			channelId: String? = null
		): Intent {
			return Intent(context, PlayerActivity::class.java).apply {
				putExtra(EXTRA_VIDEO_INFO, videoInfo)
				putExtra(EXTRA_CHANNEL_ID, channelId)
			}
		}

	}

	private val settingsRepository: SettingsRepository by inject()
	private val channelRepository: ChannelRepository by inject()
	private val audioManager by lazy {
		getSystemService(Context.AUDIO_SERVICE) as AudioManager
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		setContentView(R.layout.tv_activity_player)
	}

	override fun dispatchKeyEvent(event: KeyEvent): Boolean {
		if (settingsRepository.tvMode &&
			event.action == KeyEvent.ACTION_DOWN &&
			event.repeatCount == 0
		) {
			when (event.keyCode) {
				KeyEvent.KEYCODE_DPAD_LEFT -> {
					switchChannel(-1)
					return true
				}

				KeyEvent.KEYCODE_DPAD_RIGHT -> {
					switchChannel(1)
					return true
				}

				KeyEvent.KEYCODE_DPAD_UP -> {
					audioManager.adjustStreamVolume(
						AudioManager.STREAM_MUSIC,
						AudioManager.ADJUST_RAISE,
						AudioManager.FLAG_SHOW_UI
					)
					return true
				}

				KeyEvent.KEYCODE_DPAD_DOWN -> {
					audioManager.adjustStreamVolume(
						AudioManager.STREAM_MUSIC,
						AudioManager.ADJUST_LOWER,
						AudioManager.FLAG_SHOW_UI
					)
					return true
				}
			}
		}

		return super.dispatchKeyEvent(event)
	}

	private fun switchChannel(offset: Int) {
		val channelId = intent.getStringExtra(EXTRA_CHANNEL_ID) ?: return
		val channelList = channelRepository.getChannelList()
		val channel = channelList.getAdjacentChannel(channelId, offset) ?: return
		val videoInfo = VideoInfo.fromChannel(channel)
		setIntent(getStartIntent(this, videoInfo, channel.id))
		settingsRepository.lastPlayedChannelId = channel.id
		(supportFragmentManager.findFragmentById(R.id.container_player_fragment) as? PlayerFragment)
			?.playChannel(channel)
	}
}
