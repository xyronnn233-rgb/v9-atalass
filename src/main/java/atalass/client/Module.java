package atalass.client;

import java.util.ArrayList;
import java.util.List;

final class Module {
    final String id, name, category, shortDesc, howTo;
    final List<String> commands = new ArrayList<>();
    final List<Bind> binds = new ArrayList<>();
    String openLabel;
    Runnable open;

    Module(String id, String name, String category, String shortDesc, String howTo) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.shortDesc = shortDesc;
        this.howTo = howTo;
    }
}
