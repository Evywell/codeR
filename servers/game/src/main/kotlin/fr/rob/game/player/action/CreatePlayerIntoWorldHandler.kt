package fr.rob.game.player.action

import fr.rob.game.behavior.MovableBehavior
import fr.rob.game.behavior.ObjectSheetBehavior
import fr.rob.game.character.Character
import fr.rob.game.character.CharacterService
import fr.rob.game.component.MovementComponent
import fr.rob.game.component.resource.HealthComponent
import fr.rob.game.player.message.PlayerDescriptionMessage
import fr.rob.game.entity.ObjectManager
import fr.rob.game.entity.Position
import fr.rob.game.entity.WorldObject
import fr.rob.game.entity.controller.SplineMovementController
import fr.rob.game.entity.movement.spline.SplineMovementBrainInterface
import fr.rob.game.instance.MapInstance
import fr.rob.game.player.PlayerFactory
import fr.rob.game.player.session.SessionState
import fr.rob.game.world.GameCoroutines
import fr.rob.game.world.RandomRollEngine

class CreatePlayerIntoWorldHandler(
    private val playerFactory: PlayerFactory,
    private val characterService: CharacterService,
    private val objectManager: ObjectManager,
    private val splineMovementBrain: SplineMovementBrainInterface,
    private val coroutines: GameCoroutines,
) {
    /**
     * @throws fr.rob.game.player.session.IllegalSessionStateTransitionException when the session is not authenticated
     */
    fun execute(command: CreatePlayerIntoWorldCommand) {
        // Synchronous, before launching: a second login in the same tick must already see LOADING.
        command.gameSession.beginLoading()

        coroutines.launch("load-character-${command.characterId}") {
            val character = try {
                coroutines.database {
                    characterService.loadFromCharacterIdForAccountId(command.gameSession.accountId, command.characterId)
                }
            } catch (e: Exception) {
                command.gameSession.cancelLoading()
                throw e
            }

            // The connection may have closed while the character was loading.
            if (character == null || command.gameSession.isClosed) {
                command.gameSession.cancelLoading()
                return@launch
            }

            try {
                createPlayerIntoWorld(command, character)
            } catch (e: Exception) {
                if (command.gameSession.state == SessionState.LOADING) {
                    command.gameSession.cancelLoading()
                }
                throw e
            }
        }
    }

    private fun createPlayerIntoWorld(command: CreatePlayerIntoWorldCommand, character: Character) {
        val playerGameSession = command.gameSession
        val (player, position) = playerFactory.createFromCharacterForSession(
            playerGameSession,
            character,
        )

        // @todo remove this
        val worldObject = createMobAroundPosition(1u, Position(10f, 0f, 1f, 0f), command.mapInstance)

        objectManager.addEntityIntoInstance(player, command.mapInstance, position)

        // Only once the player is really in the instance, so a failure above leaves the session in LOADING and is rolled back.
        playerGameSession.enterWorld(player)

        // @todo Send player info
        player.ownerGameSession.send(PlayerDescriptionMessage(player.guid, player.name))

        // send info to unity + ask to move
        val controller = SplineMovementController(worldObject, splineMovementBrain)
        controller.initiateMovementToPosition(Position(10f, 10f, 1f, 0f))
    }

    private fun createMobAroundPosition(entry: UInt, mobPosition: Position, mapInstance: MapInstance): WorldObject {
        val worldObject = objectManager.spawnObject(entry, mobPosition, mapInstance)

        worldObject.addComponent(HealthComponent(100))
        worldObject.addBehavior(ObjectSheetBehavior(RandomRollEngine()))

        worldObject.addComponent(MovementComponent())
        worldObject.addBehavior(MovableBehavior)

        return worldObject
    }
}
