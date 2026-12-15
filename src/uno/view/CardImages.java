package uno.view;

import javafx.scene.image.Image;
import uno.cards.Card;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public final class CardImages {
    private static final Map<String, Image> CACHE = new HashMap<>();

    private CardImages() {}

    public static Image getFront(Card card) {
        return load(fileNameFor(card));
    }

    public static Image getBack() {
        return load("cards/back.png");
    }

    private static String fileNameFor(Card card) {
        String color = card.getColor().name().toLowerCase();
        String value = card.getValue().name().toLowerCase();
        if (!card.isWild()) {
            return "cards/" + color + "_" + value + ".png";
        }  else {
            return "cards/" + value + "_black.png";
        }
    }

    private static Image load(String filename) {
        Image cached = CACHE.get(filename);
        if (cached != null) {
            return cached;
        }

        URL url = CardImages.class.getResource(filename);
        if (url == null) {
            throw new IllegalStateException("Resource not found: " + filename);
        }
        Image image = new Image(url.toExternalForm());
        CACHE.put(filename, image);
        return image;
    }
}
