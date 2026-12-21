package de.christinecoenen.code.zapp.tv.player

import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import androidx.leanback.app.VideoSupportFragment
import androidx.leanback.app.VideoSupportFragmentGlueHost
import androidx.leanback.media.PlaybackTransportControlGlue
import androidx.leanback.widget.PlaybackControlsRow
import androidx.media3.ui.leanback.LeanbackPlayerAdapter
import de.christinecoenen.code.zapp.app.player.Player
import de.christinecoenen.code.zapp.app.player.VideoInfo
import de.christinecoenen.code.zapp.app.settings.repository.SettingsRepository
import de.christinecoenen.code.zapp.models.channels.ChannelModel
import de.christinecoenen.code.zapp.tv.error.ErrorActivity
import de.christinecoenen.code.zapp.utils.system.LifecycleOwnerHelper.launchOnCreated
import org.koin.android.ext.android.inject

class PlayerFragment : VideoSupportFragment() {

	private lateinit var transportControlGlue: PlaybackTransportControlGlue<LeanbackPlayerAdapter>

	private val player: Player by inject()
	private val settingsRepository: SettingsRepository by inject()

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		val videoInfo =
			activity?.intent?.getSerializableExtra(PlayerActivity.EXTRA_VIDEO_INFO) as VideoInfo?
				?: throw IllegalArgumentException("videoInfo extra has to be set")
		activity?.intent?.getStringExtra(PlayerActivity.EXTRA_CHANNEL_ID)?.let {
			settingsRepository.lastPlayedChannelId = it
		}

		val glueHost = VideoSupportFragmentGlueHost(this@PlayerFragment)

		val playerAdapter = LeanbackPlayerAdapter(requireContext(), player.exoPlayer, 1000)
		playerAdapter.setRepeatAction(PlaybackControlsRow.RepeatAction.INDEX_NONE)

		transportControlGlue = PlaybackTransportControlGlue(activity, playerAdapter)
		transportControlGlue.host = glueHost
		transportControlGlue.title = videoInfo.title
		transportControlGlue.subtitle = videoInfo.subtitle
		transportControlGlue.isSeekEnabled = true
		transportControlGlue.playWhenPrepared()

		launchOnCreated {
			player.load(videoInfo)
			player.resume()
		}

		launchOnCreated {
			player.errorResourceId.collect {
				if (it == null || it == -1) {
					return@collect
				}

				onError(it)
			}
		}
	}

	override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
		super.onViewCreated(view, savedInstanceState)
		player.setView(view)
	}

	override fun onPause() {
		super.onPause()
		transportControlGlue.pause()
	}

	override fun onDestroy() {
		player.destroy()
		super.onDestroy()
	}

	fun playChannel(channel: ChannelModel) {
		transportControlGlue.title = channel.name
		transportControlGlue.subtitle = channel.subtitle
		launchOnCreated {
			player.load(VideoInfo.fromChannel(channel))
			player.resume()
		}
	}

	private fun onError(@StringRes messageResId: Int) {
		val message = getString(messageResId)
		val intent = ErrorActivity.getStartIntent(requireContext(), message)
		startActivity(intent)
		requireActivity().finish()
	}
}
