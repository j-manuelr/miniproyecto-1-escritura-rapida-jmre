package com.example.typeGame.model;

/**
 * Contract for any word provider used in the game.
 *
 * <p>Decouples the word source from the game model, allowing different
 * implementations (static list, file, database, API) to be swapped
 * without modifying dependent classes. Supports the Open/Closed Principle
 * and the Dependency Inversion Principle.</p>
 *
 * @author Juan Rosero
 * @version 1.0
 */
public interface IWordProvider {

    /**
     * Returns the next available word or phrase.
     *
     * <p>If all words have been delivered, the implementation must
     * reset and restart automatically before returning a value.</p>
     *
     * @return the next non-null word or phrase
     */
    String getNextWord();

    /**
     * Resets the provider so words can be delivered again from the beginning,
     * potentially in a different order.
     */
    void reset();

    /**
     * Returns the total number of words available in this provider.
     *
     * @return word count
     */
    int getTotalWords();
}
