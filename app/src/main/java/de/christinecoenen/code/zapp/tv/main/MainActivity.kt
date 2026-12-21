package de.christinecoenen.code.zapp.tv.main

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.FragmentActivity
import de.christinecoenen.code.zapp.R
import de.christinecoenen.code.zapp.app.player.VideoInfo
import de.christinecoenen.code.zapp.app.settings.repository.SettingsRepository
import de.christinecoenen.code.zapp.repositories.ChannelRepository
import de.christinecoenen.code.zapp.tv.player.PlayerActivity
import org.koin.android.ext.android.inject

class MainActivity : FragmentActivity() {

	private val settingsRepository: SettingsRepository by inject()
	private val channelRepository: ChannelRepository by inject()

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		setContentView(R.layout.tv_activity_main)

		if (savedInstanceState == null) {
			openLastPlayedChannelIfEnabled()
		}

		onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
			override fun handleOnBackPressed() {
				val mainFragment =
					supportFragmentManager.findFragmentById(R.id.main_fragment) as MainFragment

				// give MainFragment the change to hadle back presses by itself
				val backPressedHandled = mainFragment.onBackPressed()

				if (!backPressedHandled) {
					finish()
				}
			}
		})
	}

	private fun openLastPlayedChannelIfEnabled() {
		if (!settingsRepository.tvMode) {
			return
		}

		val channelId = settingsRepository.lastPlayedChannelId ?: return
		val channel = channelRepository.getChannelList()[channelId] ?: return
		startActivity(PlayerActivity.getStartIntent(this, VideoInfo.fromChannel(channel), channel.id))
	}
}
