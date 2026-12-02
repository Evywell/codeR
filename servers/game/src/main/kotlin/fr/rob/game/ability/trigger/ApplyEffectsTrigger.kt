package fr.rob.game.ability.trigger

import fr.rob.game.ability.Ability
import fr.rob.game.ability.effect.AbilityEffectInfoInterface
import fr.rob.game.ability.effect.AbilityEffectSummary
import fr.rob.game.behavior.ObjectSheetBehavior

class ApplyEffectsTrigger(
    private val effectsInfo: List<AbilityEffectInfoInterface>,
) : AbilityTriggerInterface {
    override fun trigger(ability: Ability) {
        val effectSummary = AbilityEffectSummary()

        for (effectInfo in effectsInfo) {
            effectInfo.createEffectFromAbility(ability).apply(effectSummary)
        }

        effectSummary.getDamageSources().forEach { (target, sources) ->
            val objectSheetBehavior = target.getBehavior<ObjectSheetBehavior>()

            if (objectSheetBehavior != null) {
                val isCritical = objectSheetBehavior.isCriticalHit(ability.source)

                objectSheetBehavior.applyDamages(target, sources, isCritical)
            }
        }
    }
}
