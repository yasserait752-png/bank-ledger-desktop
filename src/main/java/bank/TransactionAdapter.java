package bank;

import com.google.gson.*;

import java.lang.reflect.Type;

public class TransactionAdapter implements JsonSerializer<Transaction>, JsonDeserializer<Transaction> {

    @Override
    public JsonElement serialize(Transaction src, Type typeOfSrc, JsonSerializationContext context) {

        JsonObject obj = new JsonObject();

        obj.addProperty("CLASSNAME", src.getClass().getSimpleName());

        JsonElement elem = context.serialize(src);
        obj.add("INSTANCE", elem);

        return obj;
    }


    @Override
    public Transaction deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
        JsonObject obj = json.getAsJsonObject();

        String className = obj.get("CLASSNAME").getAsString();

        JsonElement instance = obj.get("INSTANCE");

        return switch (className) {
            case "Payment" -> context.deserialize(instance, Payment.class);
            case "IncomingTransfer" -> context.deserialize(instance, IncomingTransfer.class);
            case "OutgoingTransfer" -> context.deserialize(instance, OutgoingTransfer.class);
            default -> throw new IllegalArgumentException("Unknown transaction type: " + className);
        };
    }

}
