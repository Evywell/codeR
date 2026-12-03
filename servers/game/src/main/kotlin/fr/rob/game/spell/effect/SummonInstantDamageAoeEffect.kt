package fr.rob.game.spell.effect

import fr.rob.game.entity.WorldObject
import fr.rob.game.spell.Spell
import fr.rob.game.spell.SpellEffectInfo
import fr.rob.game.spell.SpellEffectSummary
import fr.rob.game.spell.SpellEffectTypeEnum
import fr.rob.game.spell.SpellInfo

/**
 * @deprecated The spell system is deprecated; use the ability system instead.
 * Disabled: it placed the area outside of any chunk.
 */
class SummonInstantDamageAoeEffect(
    private val spellEffectInfo: SummonInstantDamageAoeEffectInfo,
    private val spellInfo: SpellInfo,
    private val caster: WorldObject,
) : EffectInterface {
    override fun cast(spellEffectSummary: SpellEffectSummary) {
        // val area = ScriptedWorldObject(
        //     ObjectGuidGenerator().createForScriptableObject(caster, spellInfo.identifier),
        // )
        //
        // area.addScript(InstantDamageAoeScript(area, caster, spellEffectInfo.damageValue, spellEffectInfo.radius, spellEffectInfo.frequencyMs, spellEffectInfo.durationMs))
        //
        // area.mapInstance = caster.mapInstance
        // area.position = caster.position
        // area.isInWorld = true
        // caster.mapInstance.pushEvent(AddedIntoWorldEvent(area))
        // caster.mapInstance.grid.addWorldObject(area)
    }

    class SummonInstantDamageAoeEffectInfo(val damageValue: Int, val radius: Float, val frequencyMs: Int, val durationMs: Int) :
        SpellEffectInfo(SpellEffectTypeEnum.SUMMON_AREA), EffectFromSpellInterface {
        override fun createEffectFromSpell(spell: Spell): EffectInterface =
            SummonInstantDamageAoeEffect(this, spell.spellInfo, spell.caster)
    }
}
