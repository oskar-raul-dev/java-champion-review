package smelly;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// Nulidad explícita con JSpecify: NullAway marca el uso de un @Nullable sin revisarlo.
@NullMarked
public class Lookup {

    @Nullable String find(String key) {
        return key.isEmpty() ? null : key;
    }

    int length(String key) {
        return find(key).length();
    }
}
