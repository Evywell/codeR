package fr.rob.game.test.unit.domain.game.world.entity.visibility

import fr.rob.game.ability.Ability
import fr.rob.game.ability.AbilityInfo
import fr.rob.game.ability.AbilityRequirements
import fr.rob.game.ability.AbilityTargetParameter
import fr.rob.game.ability.AbilityType
import fr.rob.game.ability.event.AbilityStateUpdateEvent
import fr.rob.game.ability.event.NotifyAbilityStateUpdateListener
import fr.rob.game.ability.launch.LaunchType
import fr.rob.game.combat.ObjectSheetUpdated
import fr.rob.game.combat.ObjectSheetUpdatedListener
import fr.rob.game.component.resource.HealthComponent
import fr.rob.game.entity.Position
import fr.rob.game.entity.WorldObject
import fr.rob.game.entity.guid.ObjectGuid
import fr.rob.game.entity.guid.ObjectGuidGenerator
import fr.rob.game.entity.visibility.VisibilityService
import fr.rob.game.instance.MapInstance
import fr.rob.game.player.Player
import fr.rob.game.player.message.AbilityStateUpdateMessage
import fr.rob.game.player.message.HealthMessage
import fr.rob.game.player.session.GameSession
import fr.rob.game.test.unit.sandbox.network.session.StoreMessageSender
import fr.rob.game.test.unit.tools.DummyWorldObjectBuilder
import fr.rob.game.test.unit.tools.WorldBuilder
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ObserverBroadcastTest {
    private val worldBuilder = WorldBuilder()
    private val guidGenerator = ObjectGuidGenerator()
    private val objectBuilder = DummyWorldObjectBuilder(guidGenerator)
    private val visibilityService = VisibilityService()
    private val instance: MapInstance = worldBuilder.buildBasicWorld(zoneSize = 400)

    private class Client(val player: Player, val sender: StoreMessageSender) {
        inline fun <reified T> bodies(): List<T> = sender.getMessages().map { it.message.body }.filterIsInstance<T>()
    }

    private var nextPlayerId = 1

    private fun player(position: Position): Client {
        val sender = StoreMessageSender()
        val id = nextPlayerId++
        val player = Player(GameSession(id, sender), guidGenerator.createForPlayer(id), "Player $id", 1)
        worldBuilder.addIntoInstance(player, instance, position)

        return Client(player, sender)
    }

    private fun unit(position: Position): WorldObject = objectBuilder.createUnit().also { worldBuilder.addIntoInstance(it, instance, position) }

    private fun ability(source: WorldObject) = Ability(
        1,
        AbilityInfo(1, AbilityType.MAGICAL, AbilityRequirements(arrayOf()), AbilityInfo.INSTANT_CASTING_TIME, LaunchType.Instant),
        source,
        AbilityTargetParameter(null, source),
    )

    private fun abilityStateUpdate(source: WorldObject) =
        AbilityStateUpdateEvent(Ability.AbilityState.NOT_STARTED, Ability.AbilityState.CASTING, ability(source))

    @Test
    fun `health updates only go to players that see the object`() {
        val mob = unit(Position(0f, 0f, 0f, 0f)).also { it.addComponent(HealthComponent(100)) }
        val observer = player(Position(30f, 0f, 0f, 0f))
        // Inside the former 50x50 square, outside the visibility radius
        val stranger = player(Position(45f, 45f, 0f, 0f))
        visibilityService.update(instance)

        ObjectSheetUpdatedListener(visibilityService).invoke(ObjectSheetUpdated(mob))

        assertEquals(listOf(mob.guid), observer.bodies<HealthMessage>().map { it.objectId })
        assertTrue(stranger.bodies<HealthMessage>().isEmpty())
    }

    @Test
    fun `a player receives its own health update`() {
        val client = player(Position(0f, 0f, 0f, 0f))
        client.player.addComponent(HealthComponent(100))
        visibilityService.update(instance)

        ObjectSheetUpdatedListener(visibilityService).invoke(ObjectSheetUpdated(client.player))

        assertEquals(listOf(client.player.guid), client.bodies<HealthMessage>().map { it.objectId })
    }

    @Test
    fun `ability state updates only go to players that see the caster`() {
        val mob = unit(Position(0f, 0f, 0f, 0f))
        val observer = player(Position(30f, 0f, 0f, 0f))
        val stranger = player(Position(45f, 45f, 0f, 0f))
        visibilityService.update(instance)

        NotifyAbilityStateUpdateListener(visibilityService).invoke(abilityStateUpdate(mob))

        assertEquals(listOf(mob.guid), observer.bodies<AbilityStateUpdateMessage>().map { it.caster })
        assertTrue(stranger.bodies<AbilityStateUpdateMessage>().isEmpty())
    }

    @Test
    fun `a player receives its own ability state update`() {
        val client = player(Position(0f, 0f, 0f, 0f))
        visibilityService.update(instance)

        NotifyAbilityStateUpdateListener(visibilityService).invoke(abilityStateUpdate(client.player))

        assertEquals(listOf<ObjectGuid>(client.player.guid), client.bodies<AbilityStateUpdateMessage>().map { it.caster })
    }
}
