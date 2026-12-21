package de.christinecoenen.code.zapp.models.channels

interface IChannelList : Iterable<ChannelModel> {

	operator fun get(index: Int): ChannelModel

	operator fun get(id: String): ChannelModel?

	fun size(): Int

	val list: List<ChannelModel>

	fun indexOf(channelId: String): Int

	fun getAdjacentChannel(channelId: String, offset: Int): ChannelModel? {
		val index = indexOf(channelId)
		val channelCount = size()
		if (index < 0 || channelCount == 0) {
			return null
		}

		val currentChannel = get(index)
		for (step in 1 until channelCount) {
			val candidate = get(Math.floorMod(index + offset * step, channelCount))
			if (candidate.drawableId != currentChannel.drawableId) {
				return candidate
			}
		}

		return null
	}
}
