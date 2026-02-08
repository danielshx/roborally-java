package de.lmu.roborally.common;

import com.google.gson.*;
import de.lmu.roborally.network.message.map.Field;
import de.lmu.roborally.network.message.map.Orientation;

import java.lang.reflect.Type;

/**
 * This class is responsible for serializing Field objects into JSON format.
 * It handles the serialization of different field types and their specific properties.
 */
public class FieldSerializer implements JsonSerializer<Field> {

    /**
     * Serializes a Field object into a JSON representation.
     *
     * @param src The Field object to serialize.
     * @param typeOfSrc The type of the source object.
     * @param context The context for serialization.
     * @return A JsonElement representing the serialized Field object.
     */
    @Override
    public JsonElement serialize(Field src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject object = new JsonObject();

        // Required keys
        object.addProperty("type", JSONUtility.getSerializedName(src.getType()));
        object.addProperty("isOnBoard", JSONUtility.getSerializedName(src.getIsOnBoard()));

        // Optional keys, depending on field type
        switch (src.getType()) {
            case CONVEYOR_BELT -> {
                object.addProperty("speed", src.getSpeed());
                JsonArray orientationsArray = new JsonArray();
                for (Orientation orientation : src.getOrientations()) {
                    orientationsArray.add(JSONUtility.getSerializedName(orientation));
                }
                object.add("orientations", orientationsArray);
            }
            case PUSH_PANEL -> {
                JsonArray orientationsArray = new JsonArray();
                for (Orientation orientation : src.getOrientations()) {
                    orientationsArray.add(JSONUtility.getSerializedName(orientation));
                }
                object.add("orientations", orientationsArray);

                JsonArray registersArray = new JsonArray();
                for (int register : src.getRegisters()) {
                    registersArray.add(register);
                }
                object.add("registers", registersArray);
            }
            case GEAR, WALL, ANTENNA, RESTART_POINT -> {
                JsonArray orientationsArray = new JsonArray();
                for (Orientation orientation : src.getOrientations()) {
                    orientationsArray.add(JSONUtility.getSerializedName(orientation));
                }
                object.add("orientations", orientationsArray);
            }
            case ENERGY_SPACE, CHECK_POINT -> {
                object.addProperty("count", src.getCount());
            }
            case LASER -> {
                object.addProperty("count", src.getCount());

                JsonArray orientationsArray = new JsonArray();
                for (Orientation orientation : src.getOrientations()) {
                    orientationsArray.add(JSONUtility.getSerializedName(orientation));
                }
                object.add("orientations", orientationsArray);
            }
        }
        return object;
    }
}
