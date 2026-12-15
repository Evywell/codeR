package fr.rob.game.entity.guid

import fr.rob.game.entity.WorldObject
import java.util.concurrent.atomic.AtomicInteger

class ObjectGuidGenerator {
    private val counter = AtomicInteger(0)

    /**
     * @throws InvalidObjectGuidException when the type is PLAYER, use createForPlayer instead
     */
    fun next(type: ObjectGuid.GUID_TYPE, entry: UInt): ObjectGuid {
        if (type == ObjectGuid.GUID_TYPE.PLAYER) {
            throw InvalidObjectGuidException("Player guids are built from the character id")
        }

        return ObjectGuid(ObjectGuid.LowGuid(entry, counter.incrementAndGet().toUInt()), type)
    }

    fun createForPlayer(characterId: Int): ObjectGuid =
        ObjectGuid(ObjectGuid.LowGuid(0u, characterId.toUInt()), ObjectGuid.GUID_TYPE.PLAYER)

    fun createForScriptableObject(owner: WorldObject, counter: Int): ObjectGuid =
        ObjectGuid(ObjectGuid.LowGuid(owner.guid.getCounter(), counter.toUInt()), ObjectGuid.GUID_TYPE.SCRIPTABLE_OBJECT)
}
