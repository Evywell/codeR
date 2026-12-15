package fr.rob.game.entity.guid

import fr.rob.game.entity.WorldObject

class ObjectGuidGenerator {

    fun fromGuidInfo(guidInfo: GuidInfo): ObjectGuid = ObjectGuid(guidInfo.lowGuid, guidInfo.type)

    fun createForPlayer(characterId: Int): ObjectGuid {
        val low = ObjectGuid.LowGuid(0u, characterId.toUInt())

        return fromGuidInfo(GuidInfo(low, ObjectGuid.GUID_TYPE.PLAYER))
    }

    fun createForScriptableObject(owner: WorldObject, counter: Int): ObjectGuid {
        val low = ObjectGuid.LowGuid(owner.guid.getCounter(), counter.toUInt())

        return fromGuidInfo(GuidInfo(low, ObjectGuid.GUID_TYPE.SCRIPTABLE_OBJECT))
    }

    data class GuidInfo(val lowGuid: ObjectGuid.LowGuid, val type: ObjectGuid.GUID_TYPE)
}
