package de.christinecoenen.code.zapp.models.channels

import de.christinecoenen.code.zapp.R
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SimpleChannelListTest {

	private val brNorth = ChannelModel(
		id = "br_nord",
		name = "BR Nord",
		subtitle = null,
		streamUrl = "https://example.com/br-nord",
		drawableId = R.drawable.channel_logo_br,
		color = 0
	)
	private val brSouth = ChannelModel(
		id = "br_sued",
		name = "BR Süd",
		subtitle = null,
		streamUrl = "https://example.com/br-sued",
		drawableId = R.drawable.channel_logo_br,
		color = 0
	)
	private val hr = ChannelModel(
		id = "hr",
		name = "HR",
		subtitle = null,
		streamUrl = "https://example.com/hr",
		drawableId = R.drawable.channel_logo_hr,
		color = 0
	)

	@Test
	fun adjacentChannelSkipsRegionalVariantsAndWrapsAtBothEnds() {
		val channels = SimpleChannelList(listOf(brNorth, brSouth, hr))

		assertEquals(hr, channels.getAdjacentChannel("br_nord", 1))
		assertEquals(hr, channels.getAdjacentChannel("br_nord", -1))
		assertEquals(brNorth, channels.getAdjacentChannel("hr", 1))
	}

	@Test
	fun adjacentChannelReturnsNullWhenAllChannelsShareTheSameBroadcaster() {
		val channels = SimpleChannelList(listOf(brNorth, brSouth))

		assertNull(channels.getAdjacentChannel("br_nord", 1))
	}

	@Test
	fun adjacentChannelReturnsNullForUnknownChannelOrEmptyList() {
		assertNull(SimpleChannelList(listOf(brNorth)).getAdjacentChannel("unknown", 1))
		assertNull(SimpleChannelList(emptyList()).getAdjacentChannel("br_nord", -1))
	}
}
