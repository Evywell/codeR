package fr.rob.game.character

class CharacterService(private val characterRepository: CharacterRepositoryInterface) {
    /**
     * Returns null when the character does not exist or does not belong to the account.
     *
     * Blocking database call: run it inside `GameCoroutines.database {}`, never directly on the world thread.
     */
    fun loadFromCharacterIdForAccountId(accountId: Int, characterId: Int): Character? =
        characterRepository.findForAccount(accountId, characterId)
}
