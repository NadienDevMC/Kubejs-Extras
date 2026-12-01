package nadiendev.kjsinfinityextras.compat.extendedcrafting;

import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.function.Function;

record RecipeMachine(String id, String category, String labelKey, String signature, int square, boolean core, boolean catalyst,
                     List<InputSlot> inputs, int outputs, List<Field> fields, Function<RecipeContext, Built> builder) {
    static final int MAX_OUTPUTS = 4;
    static final int MAX_FIELDS = 8;

    boolean cellActive(int cell) {
        if (square > 0) {
            int offset = (9 - square) / 2;
            int row = cell / 9;
            int col = cell % 9;

            if (row >= offset && row < offset + square && col >= offset && col < offset + square) {
                return true;
            }
        }

        for (InputSlot slot : inputs) {
            if (slot.cell() == cell) {
                return true;
            }
        }

        return false;
    }

    int fieldIndex(String name) {
        for (int i = 0; i < fields.size(); i++) {
            if (fields.get(i).name().equals(name)) {
                return i;
            }
        }

        return -1;
    }

    record InputSlot(int cell, String label) {
    }

    enum Kind {
        INT,

        NUMBER,

        TEXT,

        CHOICE
    }

    record Field(String name, Kind kind, String method, List<String> options, String choiceKey, String tooltipKey) {
        String labelKey() {
            return "field." + name;
        }
    }

    record Built(String call, String idPath, ResourceLocation outputId) {
    }

    record Category(String id, String modId, String labelKey) {
    }
}
