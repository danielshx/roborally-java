package de.lmu.roborally.common;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;
import de.lmu.roborally.network.message.Message;
import de.lmu.roborally.network.message.map.Field;

/**
 * This utility class provides methods for serializing and deserializing JSON messages using Gson.
 * It includes a static Gson instance with custom serializers and deserializers for specific classes.
 */
public class JSONUtility {

    /**
     * A Gson instance that is used to serialize and deserialize messages.
     * It registers custom serializers and deserializers for specific classes.
     */
    public static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(Message.class, new MessageDeserializer())
            .registerTypeAdapter(Field.class, new FieldSerializer())
            .create();


    private JSONUtility() {
    }

    /**
     * Used in {@link FieldSerializer} to get the serialized name of an enum constant defined via the
     * SerializedName annotation.
     *
     * <p>This is required as SerializedName annotations only work with Gson's default serializer.
     *
     * @param e the enum constant for which the serialized name should be retrieved
     *
     * @return the serialized name that the enum constant should be serialized to
     */
    public static String getSerializedName(Enum<?> e) {
        try {
            java.lang.reflect.Field field = e.getClass().getField(e.name());

            SerializedName annotation = field.getAnnotation(SerializedName.class);

            // Check if annotation exists
            if (annotation != null) {
                // Return the serialized name of the enum constant if it exists
                return annotation.value();
            } else {
                // Return the name of the enum constant if it doesn't exist
                return e.name();
            }
        } catch (Exception ex) {
            // If anything goes wrong, just return the regular name of the enum constant
            return e.name();
        }
    }
}
