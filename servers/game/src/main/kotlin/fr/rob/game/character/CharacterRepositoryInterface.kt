package fr.rob.game.character

interface CharacterRepositoryInterface {
    /**
     * Returns null when the character does not exist or does not belong to the account.
     */
    fun findForAccount(accountId: Int, characterId: Int): Character?
}
