package fr.rob.game.player.message

import com.google.protobuf.Message
import fr.raven.proto.message.game.MovementProto.Direction
import fr.raven.proto.message.game.MovementProto.MovementHeartbeat
import fr.raven.proto.message.game.MovementProto.MovementPhase
import fr.raven.proto.message.game.PositionProto
import fr.rob.game.component.MovementComponent
import fr.rob.game.entity.Position
import fr.rob.game.entity.guid.ObjectGuid
import fr.rob.game.network.opcode.SMSG_MOVEMENT_HEARTBEAT

data class MovementHeartbeatMessage(
    val objectId: ObjectGuid,
    val position: Position,
    val movement: MovementComponent.MovementInfo?,
) : GameMessageInterface {
    override val opcode: Int = SMSG_MOVEMENT_HEARTBEAT

    override fun toProto(): Message {
        val direction = if (movement != null) {
            Direction.newBuilder()
                .setX(movement.direction.x)
                .setY(movement.direction.y)
                .setZ(movement.direction.z)
                .build()
        } else {
            Direction.getDefaultInstance()
        }

        return MovementHeartbeat.newBuilder()
            .setGuid(objectId.getRawValue())
            .setPosition(
                PositionProto.Position.newBuilder()
                    .setPosX(position.x)
                    .setPosY(position.y)
                    .setPosZ(position.z)
                    .setOrientation(position.orientation)
                    .build(),
            )
            .setDirection(direction)
            .setPhase(if (movement === null || movement.isMoving()) MovementPhase.PHASE_BEGIN else MovementPhase.PHASE_END)
            .build()
    }
}
