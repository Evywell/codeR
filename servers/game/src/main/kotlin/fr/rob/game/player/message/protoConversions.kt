package fr.rob.game.player.message

import fr.raven.proto.message.game.PositionProto
import fr.rob.game.entity.Position
import fr.rob.game.map.maths.Vector3f

fun Position.toProto(): PositionProto.Position =
    PositionProto.Position.newBuilder()
        .setPosX(x)
        .setPosY(y)
        .setPosZ(z)
        .setOrientation(orientation)
        .build()

fun Vector3f.toProtoVec3(): PositionProto.PositionVec3 =
    PositionProto.PositionVec3.newBuilder()
        .setPosX(x)
        .setPosY(y)
        .setPosZ(z)
        .build()
