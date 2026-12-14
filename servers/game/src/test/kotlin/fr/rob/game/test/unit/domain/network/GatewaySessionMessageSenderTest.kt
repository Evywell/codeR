package fr.rob.game.test.unit.domain.network

import fr.raven.log.NullLogger
import fr.raven.proto.message.game.AbilityProto
import fr.raven.proto.message.game.DebugProto.DebugSignal
import fr.raven.proto.message.game.GameProto
import fr.raven.proto.message.game.MovementProto
import fr.raven.proto.message.game.MovementProto.MovementHeartbeat
import fr.raven.proto.message.game.NearbyObjectOpcodeProto.NearbyObjectOpcode
import fr.raven.proto.message.game.ObjectDescriptionProto.ObjectDescription
import fr.raven.proto.message.game.ObjectDestroyProto.ObjectDestroy
import fr.raven.proto.message.game.ObjectSheetProto.ObjectSheetUpdate
import fr.raven.proto.message.game.PlayerProto.PlayerDescription
import fr.rob.core.network.v2.session.SessionSocketInterface
import fr.rob.game.ability.Ability
import fr.rob.game.ability.AbilityInfo
import fr.rob.game.ability.AbilityRequirements
import fr.rob.game.ability.AbilityTargetParameter
import fr.rob.game.ability.AbilityType
import fr.rob.game.ability.launch.LaunchType
import fr.rob.game.component.MovementComponent
import fr.rob.game.entity.Position
import fr.rob.game.entity.guid.ObjectGuidGenerator
import fr.rob.game.map.maths.Vector3f
import fr.rob.game.network.opcode.SMSG_ABILITY_STATE_UPDATE
import fr.rob.game.network.opcode.SMSG_DEBUG_SIGNAL
import fr.rob.game.network.opcode.SMSG_MOVEMENT_HEARTBEAT
import fr.rob.game.network.opcode.SMSG_NEARBY_OBJECT_UPDATE
import fr.rob.game.network.opcode.SMSG_OBJECT_DESCRIPTION
import fr.rob.game.network.opcode.SMSG_OBJECT_DESTROY
import fr.rob.game.network.opcode.SMSG_OBJECT_HEALTH_UPDATED
import fr.rob.game.network.opcode.SMSG_OBJECT_MOVING_TO_DESTINATION
import fr.rob.game.network.opcode.SMSG_PLAYER_DESCRIPTION
import fr.rob.game.network.session.GatewayGameSession
import fr.rob.game.network.session.GatewaySessionMessageSender
import fr.rob.game.player.message.AbilityStateUpdateMessage
import fr.rob.game.player.message.DebugSignalMessage
import fr.rob.game.player.message.HealthMessage
import fr.rob.game.player.message.MovementHeartbeatMessage
import fr.rob.game.player.message.NearbyObjectMessage
import fr.rob.game.player.message.ObjectDescriptionMessage
import fr.rob.game.player.message.ObjectDestroyMessage
import fr.rob.game.player.message.ObjectMovingToDestinationMessage
import fr.rob.game.player.message.PlayerDescriptionMessage
import fr.rob.game.player.session.GameSession
import fr.rob.game.test.unit.tools.DummyWorldObjectBuilder
import fr.rob.game.test.unit.tools.WorldBuilder
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

class GatewaySessionMessageSenderTest {
    private val sentPackets = ArrayList<GameProto.Packet>()
    private val socket = object : SessionSocketInterface {
        override fun getIp(): String = "127.0.0.1"
        override fun send(data: Any) {
            sentPackets.add(data as GameProto.Packet)
        }
        override fun close() {}
    }
    private val session = GameSession(ACCOUNT_ID, GatewaySessionMessageSender(GatewayGameSession(NullLogger(), socket), NullLogger()))

    private val guidGenerator = ObjectGuidGenerator()
    private val objectBuilder = DummyWorldObjectBuilder(guidGenerator)
    private val guid = guidGenerator.createForPlayer(42)
    private val position = Position(1f, 2f, 3f, 0.5f)
    private val worldBuilder = WorldBuilder()
    private val instance = worldBuilder.buildBasicWorld()

    private fun singlePacket(opcode: Int): GameProto.Packet {
        val packet = sentPackets.single()

        assertEquals(ACCOUNT_ID, packet.sender)
        assertEquals(opcode, packet.opcode)

        return packet
    }

    private fun ability(castingTimeMs: Int, targetGuid: Boolean): Ability {
        val source = objectBuilder.createUnit()

        return Ability(
            3,
            AbilityInfo(5, AbilityType.MAGICAL, AbilityRequirements(arrayOf()), castingTimeMs, LaunchType.Instant),
            source,
            AbilityTargetParameter(if (targetGuid) guid else null, source),
        )
    }

    @Test
    fun `player description`() {
        session.send(PlayerDescriptionMessage(guid, "Evy"))

        val body = PlayerDescription.parseFrom(singlePacket(SMSG_PLAYER_DESCRIPTION).body)
        assertEquals(guid.getRawValue(), body.guid)
        assertEquals("Evy", body.name)
    }

    @Test
    fun `nearby object`() {
        session.send(NearbyObjectMessage(guid, position))

        val body = NearbyObjectOpcode.parseFrom(singlePacket(SMSG_NEARBY_OBJECT_UPDATE).body)
        assertEquals(guid.getRawValue(), body.guid)
        assertEquals(listOf(1f, 2f, 3f, 0.5f), listOf(body.posX, body.posY, body.posZ, body.orientation))
    }

    @Test
    fun `object destroy`() {
        session.send(ObjectDestroyMessage(guid))

        assertEquals(guid.getRawValue(), ObjectDestroy.parseFrom(singlePacket(SMSG_OBJECT_DESTROY).body).guid)
    }

    @Test
    fun `movement heartbeat without movement`() {
        session.send(MovementHeartbeatMessage(guid, position, null))

        val body = MovementHeartbeat.parseFrom(singlePacket(SMSG_MOVEMENT_HEARTBEAT).body)
        assertEquals(guid.getRawValue(), body.guid)
        assertEquals(listOf(1f, 2f, 3f, 0.5f), listOf(body.position.posX, body.position.posY, body.position.posZ, body.position.orientation))
        assertEquals(MovementProto.Direction.getDefaultInstance(), body.direction)
        assertEquals(MovementProto.MovementPhase.PHASE_BEGIN, body.phase)
    }

    @Test
    fun `movement heartbeat while moving`() {
        session.send(MovementHeartbeatMessage(guid, position, MovementComponent.MovementInfo(Vector3f(0.1f, 0.2f, 0.3f), MovementComponent.Phase.MOVING)))

        val body = MovementHeartbeat.parseFrom(singlePacket(SMSG_MOVEMENT_HEARTBEAT).body)
        assertEquals(listOf(0.1f, 0.2f, 0.3f), listOf(body.direction.x, body.direction.y, body.direction.z))
        assertEquals(MovementProto.MovementPhase.PHASE_BEGIN, body.phase)
    }

    @Test
    fun `movement heartbeat once stopped`() {
        session.send(MovementHeartbeatMessage(guid, position, MovementComponent.MovementInfo(Vector3f(0.1f, 0.2f, 0.3f), MovementComponent.Phase.STOPPED)))

        assertEquals(MovementProto.MovementPhase.PHASE_END, MovementHeartbeat.parseFrom(singlePacket(SMSG_MOVEMENT_HEARTBEAT).body).phase)
    }

    @Test
    fun health() {
        session.send(HealthMessage(guid, 75))

        val body = ObjectSheetUpdate.parseFrom(singlePacket(SMSG_OBJECT_HEALTH_UPDATED).body)
        assertEquals(guid.getRawValue(), body.guid)
        assertEquals(75, body.health)
    }

    @Test
    fun `debug signal`() {
        session.send(DebugSignalMessage("SIGNAL", 3))

        val body = DebugSignal.parseFrom(singlePacket(SMSG_DEBUG_SIGNAL).body)
        assertEquals("SIGNAL", body.name)
        assertEquals(3, body.value)
    }

    @Test
    fun `object moving to destination`() {
        session.send(ObjectMovingToDestinationMessage(guid, Vector3f(4f, 5f, 6f)))

        val body = MovementProto.ObjectMovingToDestination.parseFrom(singlePacket(SMSG_OBJECT_MOVING_TO_DESTINATION).body)
        assertEquals(guid.getRawValue(), body.guid)
        assertEquals(listOf(4f, 5f, 6f), listOf(body.destination.posX, body.destination.posY, body.destination.posZ))
    }

    @Test
    fun `object description without ongoing ability`() {
        val worldObject = objectBuilder.createUnit().also { worldBuilder.addIntoInstance(it, instance, position) }

        session.send(ObjectDescriptionMessage(worldObject))

        val body = ObjectDescription.parseFrom(singlePacket(SMSG_OBJECT_DESCRIPTION).body)
        assertEquals(worldObject.guid.getRawValue(), body.guid)
        assertEquals(listOf(1f, 2f, 3f, 0.5f), listOf(body.position.posX, body.position.posY, body.position.posZ, body.position.orientation))
        assertEquals(0, body.ongoingAbilitiesCount)
    }

    @Test
    fun `object description with ongoing abilities`() {
        val worldObject = objectBuilder.createUnit().also { worldBuilder.addIntoInstance(it, instance, position) }
        val targeted = ability(1000, targetGuid = true).also { it.updateTimers(300) }
        val untargeted = ability(AbilityInfo.INSTANT_CASTING_TIME, targetGuid = false).also { it.setState(Ability.AbilityState.DONE) }
        worldObject.addOngoingAbility(targeted)
        worldObject.addOngoingAbility(untargeted)

        session.send(ObjectDescriptionMessage(worldObject))

        val abilities = ObjectDescription.parseFrom(singlePacket(SMSG_OBJECT_DESCRIPTION).body).ongoingAbilitiesList
        assertEquals(2, abilities.size)

        val first = abilities[0]
        assertEquals(listOf(3, 5, Ability.AbilityState.NOT_STARTED.value), listOf(first.abilityId, first.abilityInfoId, first.abilityState))
        assertEquals(true, first.isInProgress)
        assertEquals(700, first.remainingCastingTimeMs)
        assertEquals(guid.getRawValue(), first.explicitTargetGuid)

        val second = abilities[1]
        assertEquals(Ability.AbilityState.DONE.value, second.abilityState)
        assertFalse(second.isInProgress)
        assertEquals(0L, second.explicitTargetGuid)
    }

    @Test
    fun `ability state update`() {
        val ability = ability(1000, targetGuid = false).also { it.updateTimers(300) }

        session.send(AbilityStateUpdateMessage(guid, ability, Ability.AbilityState.CASTING))

        val body = AbilityProto.AbilityStateUpdate.parseFrom(singlePacket(SMSG_ABILITY_STATE_UPDATE).body)
        assertEquals(guid.getRawValue(), body.sourceGuid)
        assertEquals(listOf(3, 5, Ability.AbilityState.CASTING.value), listOf(body.abilityId, body.abilityInfoId, body.abilityState))
        assertEquals(1000, body.castingTimeMs)
        assertEquals(300, body.elapsedCastingTimeMs)
    }

    companion object {
        private const val ACCOUNT_ID = 7
    }
}
