package de.christinecoenen.code.zapp.app.settings.repository

import android.content.Context
import androidx.preference.PreferenceManager
import androidx.test.core.app.ApplicationProvider
import de.christinecoenen.code.zapp.AutoCloseKoinTest
import de.christinecoenen.code.zapp.R
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class SettingsRepositoryTest : AutoCloseKoinTest() {

	private lateinit var context: Context
	private lateinit var settingsRepository: SettingsRepository

	@Before
	fun setUp() {
		context = ApplicationProvider.getApplicationContext()
		PreferenceManager.getDefaultSharedPreferences(context).edit().clear().commit()
		settingsRepository = SettingsRepository(context)
	}

	@Test
	fun tvModeIsDisabledByDefaultAndCanBeEnabled() {
		assertFalse(settingsRepository.tvMode)

		PreferenceManager.getDefaultSharedPreferences(context).edit()
			.putBoolean(context.getString(R.string.pref_key_tv_mode), true)
			.commit()

		assertTrue(settingsRepository.tvMode)
	}

	@Test
	fun lastPlayedChannelIdIsPersistedAndCanBeCleared() {
		settingsRepository.lastPlayedChannelId = "channel-id"
		assertEquals("channel-id", settingsRepository.lastPlayedChannelId)

		settingsRepository.lastPlayedChannelId = null
		assertEquals(null, settingsRepository.lastPlayedChannelId)
	}
}
