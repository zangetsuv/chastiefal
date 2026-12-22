package dev.chastiefol.content;

import java.util.List;

public final class ChastiefolForms {
    public record Form(int number, String id, String name, String power) {}

    public static final List<Form> ALL = List.of(
            new Form(1, "chastiefol", "Chastiefol", "Spirit Spear"),
            new Form(2, "guardian", "Guardian", "Wooden Guardian"),
            new Form(3, "fossilization", "Fossilization", "Petrifying Spear"),
            new Form(4, "sunflower", "Sunflower", "Solar Bloom"),
            new Form(5, "increase", "Increase", "Thousand Petals"),
            new Form(6, "yggdra_cloth", "Yggdra Cloth", "Spirit Mantle"),
            new Form(7, "luminosity", "Luminosity", "Radiant Lance"),
            new Form(8, "pollen_garden", "Pollen Garden", "Sanctuary")
    );

    private ChastiefolForms() {}

    public static Form get(int index) {
        return ALL.get(Math.floorMod(index, ALL.size()));
    }
}
