package pl.put.poznan.transformer.logic;

/**
 * This is just an example to show that the logic should be outside the REST service.
 * Transforms the input text using the requested list of transformations.
 */
public class TextTransformer {

    /**
     * Names of the transformations to apply to the text.
     */
    private final String[] transforms;

    /**
     * Creates a transformer with the given list of transformations.
     *
     * @param transforms names of the transformations to apply
     */
    public TextTransformer(String[] transforms){
        this.transforms = transforms;
    }

    /**
     * Transforms the given text. In this example it simply converts the text
     * to upper case regardless of the requested transformations.
     *
     * @param text input text to transform
     * @return transformed text
     */
    public String transform(String text){
        // of course, normally it would do something based on the transforms
        return text.toUpperCase();
    }
}
