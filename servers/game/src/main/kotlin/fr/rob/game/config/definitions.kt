package fr.rob.game.config

import fr.raven.log.LoggerFactoryInterface
import fr.raven.log.log4j.LoggerFactory
import fr.rob.core.database.ConnectionManager
import fr.rob.core.database.pool.ConnectionPool
import fr.rob.core.database.pool.ConnectionPoolManager
import fr.rob.core.event.EventManager
import fr.rob.core.event.EventManagerInterface
import fr.rob.core.opcode.v2.OpcodeFunctionRegistryInterface
import fr.rob.game.ability.AbilityIncrementalIdentifierGenerator
import fr.rob.game.ability.AbilityInfo
import fr.rob.game.ability.AbilityRequirements
import fr.rob.game.ability.AbilityType
import fr.rob.game.ability.ObjectAbilityManager
import fr.rob.game.ability.effect.InstantDamageEffect
import fr.rob.game.ability.launch.LaunchType
import fr.rob.game.ability.launch.projectile.FixedTimeProjectileParameters
import fr.rob.game.ability.service.AbilityExecutor
import fr.rob.game.ability.service.AbilityRequirementChecker
import fr.rob.game.ability.service.phase.CastingPhaseHandler
import fr.rob.game.ability.service.phase.LaunchingPhaseHandler
import fr.rob.game.ability.service.phase.ResolvingPhaseHandler
import fr.rob.game.ability.trigger.AbilityTriggerType
import fr.rob.game.ability.trigger.ApplyEffectsTrigger
import fr.rob.game.player.action.CreatePlayerIntoWorldHandler
import fr.rob.game.character.CharacterService
import fr.rob.game.character.waitingroom.CharacterWaitingRoom
import fr.rob.game.entity.ObjectManager
import fr.rob.game.entity.guid.ObjectGuidGenerator
import fr.rob.game.entity.movement.spline.SplineMovementBrainInterface
import fr.rob.game.entity.movement.spline.SplineWithFallbackMovementBrain
import fr.rob.game.entity.movement.spline.TeleportToDestinationSplineMovementBrain
import fr.rob.game.entity.movement.spline.UnitySplineMovementBrain
import fr.rob.game.entity.template.Creature
import fr.rob.game.instance.InstanceManager
import fr.rob.game.instance.InstanceUpdateService
import fr.rob.game.player.InstanceFinderInterface
import fr.rob.game.player.PlayerFactory
import fr.rob.game.map.grid.GridBuilder
import fr.rob.game.map.grid.GridConstraintChecker
import fr.rob.game.map.MapManager
import fr.rob.game.map.loader.DatabaseMapLoader
import fr.rob.game.map.loader.MapLoaderInterface
import fr.rob.game.persistence.map.MapRepository
import fr.rob.game.persistence.map.MapRepositoryInterface
import fr.rob.game.map.loader.WorldObjectsLoaderInterface
import fr.rob.game.map.loader.creature.CreatureLoader
import fr.rob.game.persistence.map.CreatureRepository
import fr.rob.game.persistence.map.CreatureRepositoryInterface
import fr.rob.game.world.function.CastSpellFunction
import fr.rob.game.world.function.CheatTeleportFunction
import fr.rob.game.world.function.LogIntoWorldFunction
import fr.rob.game.world.function.MovePlayerFunction
import fr.rob.game.entity.movement.MovementValidator
import fr.rob.game.player.action.RemovePlayerFromWorldHandler
import fr.rob.game.player.action.DisconnectedSessionProcessor
import fr.rob.game.player.session.DisconnectedSessionQueue
import fr.rob.game.world.function.PlayerEngageCombatFunction
import fr.rob.game.world.function.RemoveFromWorldFunction
import fr.rob.game.world.function.WorldFunctionRegistry
import fr.rob.game.world.packet.WorldPacketQueue
import fr.rob.game.world.clock.GameClock
import fr.rob.game.entity.visibility.VisibilityService
import fr.rob.game.entity.notifier.WorldObjectUpdatedNotifier
import fr.rob.game.world.clock.SystemGameClock
import fr.rob.game.world.clock.WorldTime
import fr.rob.game.player.session.SessionState
import fr.rob.game.player.FakeInstanceFinder
import fr.rob.game.persistence.character.MysqlCheckCharacterExist
import fr.rob.game.persistence.character.MysqlFetchCharacter
import fr.rob.game.physic.ObjectMovedHandler
import fr.rob.game.physic.ObjectMovingWithDestinationHandler
import fr.rob.game.physic.ObjectReachedDestinationHandler
import fr.rob.game.physic.PhysicObjectInteraction
import fr.rob.game.physic.PhysicOpcodeFunctionRegistry
import fr.rob.game.physic.unity.UnityIntegration
import fr.rob.game.network.opcode.CMSG_CHEAT_TELEPORT
import fr.rob.game.network.opcode.CMSG_LOG_INTO_WORLD
import fr.rob.game.network.opcode.CMSG_PLAYER_CAST_SPELL
import fr.rob.game.network.opcode.CMSG_PLAYER_ENGAGE_COMBAT
import fr.rob.game.network.opcode.CMSG_PLAYER_MOVEMENT
import fr.rob.game.network.opcode.CMSG_PLAYER_USE_ABILITY
import fr.rob.game.network.opcode.CMSG_REMOVE_FROM_WORLD
import fr.rob.game.world.GameCoroutines
import fr.rob.game.world.WorldDispatcher
import fr.rob.game.world.WorldTaskQueue
import fr.rob.game.world.function.UseAbilityFunction
import kotlinx.coroutines.asCoroutineDispatcher
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.withOptions
import org.koin.core.qualifier.named
import org.koin.dsl.module
import java.util.concurrent.Executors

val globalModule =
    module {
        single<EventManagerInterface>(named("EVENT_MANAGER_DATABASE")) { EventManager() }
        single<EventManagerInterface> { EventManager() }
        singleOf<LoggerFactoryInterface> { LoggerFactory({}.javaClass.classLoader.getResourceAsStream("log4j.config.xml")!!) }
        single<GameClock> { SystemGameClock() }
        single { WorldTime() }
        single { InstanceManager(GridBuilder(GridConstraintChecker())) }
        single { VisibilityService() }
        single { WorldObjectUpdatedNotifier(get()) }
        single { InstanceUpdateService(get(), get()) }
        single<InstanceFinderInterface> { FakeInstanceFinder(get()) }
    }

val databaseModule =
    module {
        singleOf(::ConnectionManager) withOptions {
            named("EVENT_MANAGER_DATABASE")
        }

        single<ConnectionPoolManager> { params -> ConnectionPoolManager(params.get(), get()) }
        single<ConnectionPool>(named(DB_WORLD)) { get<ConnectionPoolManager>().getPool(DB_WORLD)!! }
        single<ConnectionPool>(named(DB_REALM)) { get<ConnectionPoolManager>().getPool(DB_REALM)!! }
        single {
            // Single thread on purpose: MySQL repositories share one non thread-safe JDBC connection each
            val databaseDispatcher = Executors.newSingleThreadExecutor(
                Thread.ofPlatform().name("database-worker").factory(),
            ).asCoroutineDispatcher()

            GameCoroutines(
                WorldDispatcher(get()),
                databaseDispatcher,
                get<LoggerFactoryInterface>().create("coroutines"),
            ) { databaseDispatcher.close() }
        }
    }

val mapModule =
    module {
        single<MapRepositoryInterface> { MapRepository(get<ConnectionPool>(named(DB_WORLD)).getNextConnection()) }
        single<MapLoaderInterface> { DatabaseMapLoader(get()) }

        single<CreatureRepositoryInterface> { CreatureRepository(get<ConnectionPool>(named(DB_WORLD)).getNextConnection()) }
        single<WorldObjectsLoaderInterface<Creature>> { CreatureLoader(get()) }

        singleOf(::MapManager)
    }

val opcodeModule =
    module {
        single { ObjectGuidGenerator() }

        single {
            CharacterService(
                MysqlCheckCharacterExist(get<ConnectionPool>(named(DB_WORLD)).getNextConnection()),
                MysqlFetchCharacter(get<ConnectionPool>(named(DB_WORLD)).getNextConnection()),
            )
        }

        single {
            PlayerFactory(
                get(),
                get(),
            )
        }

        single { ObjectManager(get(), get()) }

        single { WorldTaskQueue() }

        single { PhysicObjectInteraction() }

        single(named("PHYSIC_FUNCTION_DEFINITIONS")) {
            arrayOf(
                OpcodeFunctionRegistryInterface.OpcodeFunctionItem(0x01, ObjectMovedHandler(get(), get())),
                OpcodeFunctionRegistryInterface.OpcodeFunctionItem(0x02, ObjectReachedDestinationHandler(get(), get())),
                OpcodeFunctionRegistryInterface.OpcodeFunctionItem(0x03, ObjectMovingWithDestinationHandler(get(), get())),
            )
        }

        single {
            UnityIntegration(
                get(),
                PhysicOpcodeFunctionRegistry(get(named("PHYSIC_FUNCTION_DEFINITIONS"))),
                get<LoggerFactoryInterface>().create("physic"),
            )
        }

        single<SplineMovementBrainInterface> {
            val unityBrain = UnitySplineMovementBrain(get(), get(), get())
            val straightBrain = TeleportToDestinationSplineMovementBrain()

            SplineWithFallbackMovementBrain(arrayOf(unityBrain, straightBrain), get<LoggerFactoryInterface>().create("spline_brain"))
        }

        single { CharacterWaitingRoom() }
        single { CreatePlayerIntoWorldHandler(get(), get(), get(), get(), get()) }

        single { AbilityRequirementChecker() }

        single(named("ABILITY_PHASE_HANDLERS")) {
            listOf(
                CastingPhaseHandler(get()),
                LaunchingPhaseHandler(),
                ResolvingPhaseHandler(),
            )
        }
        single { AbilityExecutor(get(), get(named("ABILITY_PHASE_HANDLERS"))) }

        single<ObjectAbilityManager> {
            val manager = ObjectAbilityManager(get(), AbilityIncrementalIdentifierGenerator())

            // TODO: change this
            arrayOf(
                AbilityInfo(
                    identifier = 1,
                    type = AbilityType.MAGICAL,
                    abilityRequirement = AbilityRequirements(emptyArray()),
                    castingTimeMs = AbilityInfo.INSTANT_CASTING_TIME,
                    launchType = LaunchType.Instant,
                ),
                AbilityInfo(
                    identifier = 2,
                    type = AbilityType.MAGICAL,
                    abilityRequirement = AbilityRequirements.createNoRequirement(),
                    castingTimeMs = 4000,
                    launchType = LaunchType.FixedTimeProjectile(FixedTimeProjectileParameters(2000)),
                    triggers = mapOf(
                        AbilityTriggerType.RESOLVING_TRIGGERED to ApplyEffectsTrigger(
                            listOf(InstantDamageEffect.InstantDamageEffectInfo(40)),
                        ),
                    ),
                )
            ).forEach { manager.defineAbility(it) }

            manager
        }

        single(named("FUNCTION_DEFINITIONS")) {
            arrayOf(
                WorldFunctionRegistry.WorldFunctionItem(CMSG_LOG_INTO_WORLD, LogIntoWorldFunction(get(), get()), SessionState.AUTHENTICATED),
                WorldFunctionRegistry.WorldFunctionItem(CMSG_PLAYER_MOVEMENT, MovePlayerFunction(get()), SessionState.IN_WORLD),
                WorldFunctionRegistry.WorldFunctionItem(CMSG_REMOVE_FROM_WORLD, RemoveFromWorldFunction(get()), SessionState.IN_WORLD),
                WorldFunctionRegistry.WorldFunctionItem(CMSG_CHEAT_TELEPORT, CheatTeleportFunction(get()), SessionState.IN_WORLD),
                WorldFunctionRegistry.WorldFunctionItem(CMSG_PLAYER_CAST_SPELL, CastSpellFunction(), SessionState.IN_WORLD),
                WorldFunctionRegistry.WorldFunctionItem(CMSG_PLAYER_ENGAGE_COMBAT, PlayerEngageCombatFunction(), SessionState.IN_WORLD),
                WorldFunctionRegistry.WorldFunctionItem(CMSG_PLAYER_USE_ABILITY, UseAbilityFunction(get()), SessionState.IN_WORLD),
            )
        }
        single { MovementValidator() }
        single { RemovePlayerFromWorldHandler() }
        single { DisconnectedSessionQueue() }
        single { DisconnectedSessionProcessor(get(), get()) }
        single { WorldFunctionRegistry(get(named("FUNCTION_DEFINITIONS"))) }
        single { WorldPacketQueue(get(), get<LoggerFactoryInterface>().create("world")) }
    }
