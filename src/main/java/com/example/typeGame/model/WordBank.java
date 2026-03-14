package com.example.typeGame.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Static word bank for the "Escritura Rápida" game.
 *
 * <p>Implements {@link IWordProvider} by maintaining an internal shuffled list
 * of words and phrases grouped by difficulty. Once all entries have been
 * delivered, the list is reshuffled and restarted automatically.</p>
 *
 * @author Juan Rosero
 * @version 1.0
 * @see IWordProvider
 */
public class WordBank implements IWordProvider {

    /** Internal list holding all available words and phrases. */
    private final List<String> wordList;

    /** Index of the next word to be returned from the shuffled list. */
    private int currentIndex;

    /**
     * Constructs a new {@code WordBank}, loads all words, shuffles them,
     * and sets the index to the beginning.
     */
    public WordBank() {
        wordList = new ArrayList<>();
        loadWords();
        Collections.shuffle(wordList);
        currentIndex = 0;
    }

    /**
     * Populates the internal list with words and phrases ordered from
     * easiest to hardest.
     */
    private void loadWords() {
        // Simple words – levels 1-5
        wordList.add("univalle");
        wordList.add("central");
        wordList.add("campus");
        wordList.add("flor");
        wordList.add("sira");
        wordList.add("3743");
        wordList.add("luna");
        wordList.add("sol");
        wordList.add("mar");
        wordList.add("parcial");

        // Medium words – levels 6-10
        wordList.add("computadora");
        wordList.add("teclado");
        wordList.add("pantalla");
        wordList.add("versalles");
        wordList.add("montaña");
        wordList.add("biblioteca");
        wordList.add("universo");
        wordList.add("chocolate");
        wordList.add("mariposa");
        wordList.add("dinosaurio");

        // Short phrases – levels 11-15
        wordList.add("tratado de versalles");
        wordList.add("buenas tardes");
        wordList.add("juego rapido");
        wordList.add("tecla enter");
        wordList.add("morera gordinflon");

        // Phrases with uppercase and punctuation – levels 16+
        wordList.add("Java es genial");
        wordList.add("Escribe rapido!");
        wordList.add("El tiempo vuela");
        wordList.add("No te equivoques.");
        wordList.add("Concentracion total");

        // Hard single words
        wordList.add("extraordinario");
        wordList.add("programacion");
        wordList.add("arquitectura");
        wordList.add("responsabilidad");
        wordList.add("implementacion");
        wordList.add("desarrollador");
        wordList.add("funcionalidad");
        wordList.add("especificacion");
        wordList.add("documentacion");
        wordList.add("estructurado");

        // Hard phrases
        wordList.add("El gato negro duerme");
        wordList.add("Corre antes de tiempo");
        wordList.add("JavaFX es visual");
        wordList.add("Codigo limpio siempre");
        wordList.add("No cometas errores");
    }

    /**
     * {@inheritDoc}
     *
     * <p>If the end of the list is reached, the list is reshuffled
     * and the index resets to zero before returning the next word.</p>
     */
    @Override
    public String getNextWord() {
        if (currentIndex >= wordList.size()) {
            Collections.shuffle(wordList);
            currentIndex = 0;
        }
        return wordList.get(currentIndex++);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void reset() {
        Collections.shuffle(wordList);
        currentIndex = 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getTotalWords() {
        return wordList.size();
    }
}
