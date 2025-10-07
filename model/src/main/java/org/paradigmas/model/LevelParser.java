package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

/**
 * Level parser that loads entities from an XML resource.
 *
 * <p>Looks up the resource at {@code /org/paradigmas/model/levels/<levelName>}.
 * It expects elements with the tags {@code player}, {@code enemy} and {@code staticObject}.
 * Each element must provide the attributes {@code type} (fully-qualified class name),
 * and {@code x} and {@code y} (integer coordinates).</p>
 *
 * <p>The class instantiates entities via reflection: it looks for a constructor
 * that accepts a {@link Position} and invokes it.</p>
 */
@NotNullByDefault
public class LevelParser {

    /**
     * Parses a level file and returns the list of entities found.
     *
     * @param levelName name of the level resource (for example "level1.xml").
     *                  The resource is searched under the package {@code org.paradigmas.model/levels/}.
     * @return list of entities created from the XML. The list will be empty if no entities are present.
     * @throws LevelParsingException if any error occurs while reading/parsing/instantiating entities.
     *                               Possible causes: resource not found, malformed XML,
     *                               missing attributes, or reflection errors.
     */
    public static List<Entity> parseLevel(String levelName) throws LevelParsingException {
        List<Entity> entities = new ArrayList<>();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            var stream = (LevelParser.class.getResourceAsStream("levels/" + levelName));
            Document document = builder.parse(stream);
            document.getDocumentElement().normalize();

            parseEntities(document, "player", entities);
            parseEntities(document, "enemy", entities);
            parseEntities(document, "staticObject", entities);

        } catch (Exception e) {
            throw new LevelParsingException("Error parsing level from " + levelName, e);
        }

        return entities;
    }

    /**
     * Extracts elements from the document by tag name and adds the resulting entities
     * to the supplied list.
     *
     * <p>For each element it expects attributes {@code type}, {@code x}, and {@code y}.</p>
     *
     * @param document already parsed and normalized XML document.
     * @param tagName  tag name to search for (e.g. "player", "enemy", "staticObject").
     * @param entities list to which created entities will be added.
     * @throws LevelParsingException if any error occurs while parsing nodes or creating entities.
     */
    private static void parseEntities(Document document, String tagName, List<Entity> entities) throws LevelParsingException {
        try {
            NodeList nodeList = document.getElementsByTagName(tagName);
            for (int i = 0; i < nodeList.getLength(); i++) {
                Element element = (Element) nodeList.item(i);
                String type = element.getAttribute("type");
                Position position = new Position(
                        Integer.parseInt(element.getAttribute("x")),
                        Integer.parseInt(element.getAttribute("y"))
                );

                var entity = createEntity(type, position);
                entities.add(entity);
            }
        } catch (Exception e) {
            throw new LevelParsingException("Unexpected error while parsing entities", e);
        }
    }

    /**
     * Creates an entity instance via reflection.
     *
     * <p>It expects {@code type} to be the fully-qualified class name (for example
     * {@code "org.paradigmas.model.PlayerTank"}), and for the class to expose a constructor
     * that accepts a single {@code Position} parameter.</p>
     *
     * @param type     fully-qualified class name to instantiate.
     * @param position position to pass to the entity's constructor.
     * @return the created instance.
     * @throws LevelParsingException if the class cannot be found, does not have the expected
     *                               constructor, or instantiation fails.
     */
    private static Entity createEntity(String type, Position position) throws LevelParsingException {
        try {
            Class<?> clazz = Class.forName(type);
            Constructor<?> constructor = clazz.getDeclaredConstructor(Position.class);
            return (Entity) constructor.newInstance(position);
        } catch (Exception e) {
            throw new LevelParsingException("Error creating entity of type: " + type, e);
        }
    }
}
