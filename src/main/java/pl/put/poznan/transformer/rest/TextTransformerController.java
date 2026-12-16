package pl.put.poznan.transformer.rest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import pl.put.poznan.transformer.logic.TextTransformer;

import java.util.Arrays;


/**
 * Example REST controller that exposes text transformation endpoints.
 */
@RestController
@RequestMapping("/{text}")
public class TextTransformerController {

    /**
     * Logger used to trace incoming text transformation requests.
     */
    private static final Logger logger = LoggerFactory.getLogger(TextTransformerController.class);

    /**
     * Transforms the text given as a path variable using transformations
     * supplied as a query parameter.
     *
     * @param text       text to transform
     * @param transforms names of the transformations to apply
     * @return transformed text as JSON
     */
    @RequestMapping(method = RequestMethod.GET, produces = "application/json")
    public String get(@PathVariable String text,
                              @RequestParam(value="transforms", defaultValue="upper,escape") String[] transforms) {

        // log the parameters
        logger.debug(text);
        logger.debug(Arrays.toString(transforms));

        // perform the transformation, you should run your logic here, below is just a silly example
        TextTransformer transformer = new TextTransformer(transforms);
        return transformer.transform(text);
    }

    /**
     * Transforms the text given as a path variable using transformations
     * supplied in the request body.
     *
     * @param text       text to transform
     * @param transforms names of the transformations to apply
     * @return transformed text as JSON
     */
    @RequestMapping(method = RequestMethod.POST, produces = "application/json")
    public String post(@PathVariable String text,
                      @RequestBody String[] transforms) {

        // log the parameters
        logger.debug(text);
        logger.debug(Arrays.toString(transforms));

        // perform the transformation, you should run your logic here, below is just a silly example
        TextTransformer transformer = new TextTransformer(transforms);
        return transformer.transform(text);
    }



}
