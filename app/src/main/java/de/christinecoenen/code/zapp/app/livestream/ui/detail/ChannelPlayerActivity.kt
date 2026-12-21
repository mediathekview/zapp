package de.christinecoenen.code.zapp.app.livestream.ui.detail

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import android.view.KeyEvent
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import de.christinecoenen.code.zapp.R
import de.christinecoenen.code.zapp.app.livestream.ui.ProgramInfoViewModel
import de.christinecoenen.code.zapp.app.player.AbstractPlayerActivity
import de.christinecoenen.code.zapp.app.player.VideoInfo
import de.christinecoenen.code.zapp.app.settings.repository.SettingsRepository
import de.christinecoenen.code.zapp.models.channels.ChannelModel
import de.christinecoenen.code.zapp.utils.system.ShortcutHelper
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class ChannelPlayerActivity : AbstractPlayerActivity() {

	companion object {

		private const val EXTRA_CHANNEL_ID = "de.christinecoenen.code.zapp.EXTRA_CHANNEL_ID"

		@JvmStatic
		fun getStartIntent(context: Context?, channelId: String?): Intent {
			return Intent(context, ChannelPlayerActivity::class.java).apply {
				action = Intent.ACTION_VIEW
				putExtra(EXTRA_CHANNEL_ID, channelId)
			}
		}

	}

	private val viewModel: ChannelPlayerActivityViewModel by viewModel()
	private val programInfoViewModel: ProgramInfoViewModel by viewModel()
	private val settingsRepository: SettingsRepository by inject()
	private val audioManager by lazy {
		getSystemService(Context.AUDIO_SERVICE) as AudioManager
	}

	override val shouldShowOverlay = true

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		viewModel.channel.observe(this, ::onChannelLoaded)
		viewModel.previousChannelLiveData.observe(this, ::onPrevChannelLoaded)
		viewModel.nextChannelLiveData.observe(this, ::onNextChannelLoaded)
		programInfoViewModel.title.observe(this, ::onShowTitleChanged)
	}

	override fun dispatchKeyEvent(event: KeyEvent): Boolean {
		if (settingsRepository.tvMode &&
			event.action == KeyEvent.ACTION_DOWN &&
			event.repeatCount == 0
		) {
			when (event.keyCode) {
				KeyEvent.KEYCODE_DPAD_LEFT -> {
					viewModel.previousChannelLiveData.value?.let(::playChannel)
					return true
				}

				KeyEvent.KEYCODE_DPAD_RIGHT -> {
					viewModel.nextChannelLiveData.value?.let(::playChannel)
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

	override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
		super.onCreateMenu(menu, menuInflater)

		menuInflater.inflate(R.menu.activity_channel_player, menu)
	}

	override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
		when (menuItem.itemId) {
			R.id.menu_program_info -> {
				val modalBottomSheet = ProgramInfoSheetDialogFragment.newInstance(
					viewModel.channel.value!!.id,
					ProgramInfoSheetDialogFragment.Size.Small
				)
				modalBottomSheet.show(supportFragmentManager, ProgramInfoSheetDialogFragment.TAG)
				return true
			}
		}

		return super.onMenuItemSelected(menuItem)
	}

	override fun onShareMenuItemClicked() {
		val channel = viewModel.channel.value ?: return
		channel.playExternally(this)
	}

	override suspend fun getVideoInfoFromIntent(intent: Intent): VideoInfo {
		val channelId = intent.extras?.getString(EXTRA_CHANNEL_ID)
			?: throw IllegalArgumentException("Channel id is not allowed to be null.")

		ShortcutHelper.reportShortcutUsageGuarded(this, channelId)

		val channel = viewModel.setChannelId(channelId)
		settingsRepository.lastPlayedChannelId = channelId
		programInfoViewModel.setChannelId(channelId)

		return VideoInfo.fromChannel(channel)
	}

	private fun onChannelLoaded(channel: ChannelModel) {
		title = channel.name
	}

	private fun onPrevChannelLoaded(channel: ChannelModel?) {
		binding.btnPrev.isEnabled = channel != null

		if (channel == null) {
			return
		}

		binding.btnPrev.setOnClickListener {
			playChannel(channel)
		}
	}

	private fun onNextChannelLoaded(channel: ChannelModel?) {
		binding.btnNext.isEnabled = channel != null

		if (channel == null) {
			return
		}

		binding.btnNext.setOnClickListener {
			playChannel(channel)
		}
	}

	private fun playChannel(channel: ChannelModel) {
		startActivity(getStartIntent(this, channel.id))
	}

	private fun onShowTitleChanged(sshowTitle: String) {
		supportActionBar?.let {
			it.subtitle = sshowTitle
		}
	}
}
