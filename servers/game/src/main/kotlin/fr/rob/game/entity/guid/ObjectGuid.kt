package fr.rob.game.entity.guid

/**
 * Layout on 64 bits: type (8 bits) | entry (24 bits) | counter (32 bits).
 */
class ObjectGuid(private val rawValue: Long) {
    constructor(lowGuid: LowGuid, type: GUID_TYPE) : this(
        (type.value.toLong() shl TYPE_SHIFT) or lowGuid.getRawValue(),
    )

    fun isPlayer(): Boolean = getTypeValue() == GUID_TYPE.PLAYER.value
    fun isGameObject(): Boolean = getTypeValue() == GUID_TYPE.GAME_OBJECT.value
    fun isScriptableObject(): Boolean = getTypeValue() == GUID_TYPE.SCRIPTABLE_OBJECT.value

    fun getRawValue(): Long = rawValue

    /**
     * @throws InvalidObjectGuidException when the type bits match no GUID_TYPE
     */
    fun getType(): GUID_TYPE = GUID_TYPE.entries.find { it.value == getTypeValue() }
        ?: throw InvalidObjectGuidException("Invalid guid type ${getTypeValue()}")

    fun getEntry(): UInt = ((rawValue ushr ENTRY_SHIFT) and ENTRY_MASK).toUInt()

    fun getCounter(): UInt = (rawValue and COUNTER_MASK).toUInt()

    private fun getTypeValue(): Int = (rawValue ushr TYPE_SHIFT).toInt()

    override fun equals(other: Any?): Boolean = other is ObjectGuid && rawValue == other.rawValue

    override fun hashCode(): Int = rawValue.hashCode()

    /**
     * @throws InvalidObjectGuidException when the entry does not fit in 24 bits
     */
    data class LowGuid(val entry: UInt, val counter: UInt) {
        init {
            if (entry.toLong() > ENTRY_MASK) {
                throw InvalidObjectGuidException("Entry $entry does not fit in 24 bits")
            }
        }

        fun getRawValue(): Long = (entry.toLong() shl ENTRY_SHIFT) or counter.toLong()
    }

    enum class GUID_TYPE(val value: Int) {
        GAME_OBJECT(0x00),
        PLAYER(0x01),
        SCRIPTABLE_OBJECT(0x02),
    }

    private companion object {
        const val TYPE_SHIFT = 56
        const val ENTRY_SHIFT = 32
        const val ENTRY_MASK = 0xFFFFFFL
        const val COUNTER_MASK = 0xFFFFFFFFL
    }
}
