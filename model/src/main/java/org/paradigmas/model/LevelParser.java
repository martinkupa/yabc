package org.paradigmas.model;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;


public class LevelParser {

    public static <T extends Entity> List<T> parseLevel(String levelName) throws LevelParsingException{
        List<T> entities = new ArrayList<>();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            var stream = (LevelParser.class.getResourceAsStream("levels/"+levelName));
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

    private static <T extends Entity> void parseEntities(Document document, String tagName, List<T> entities) throws LevelParsingException {
        try {
            NodeList nodeList = document.getElementsByTagName(tagName);
            for (int i = 0; i < nodeList.getLength(); i++) {
                Element element = (Element) nodeList.item(i);
                String type = element.getAttribute("type");
                Position position = new Position(
                        Integer.parseInt(element.getAttribute("x")),
                        Integer.parseInt(element.getAttribute("y"))
                );

                T entity = createEntity(type, position);
                entities.add(entity);
            }
        } catch (Exception e) {
            throw new LevelParsingException("Unexpected error while parsing entities", e);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends Entity> T createEntity(String type, Position position) throws LevelParsingException {
        try {
            Class<?> clazz = Class.forName(type);
            Constructor<?> constructor = clazz.getDeclaredConstructor(Position.class);
            return (T) constructor.newInstance(position);
        } catch (Exception e) {
            throw new LevelParsingException("Error creating entity of type: " + type, e);
        }
    }
}
