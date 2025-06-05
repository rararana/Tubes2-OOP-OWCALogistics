package com.labpro.plugin;

import com.labpro.model.Parcel;
import com.labpro.repository.ParcelRepository;
import javafx.scene.Node;
import java.io.IOException;

public class ParcelTypeAnalyticsPlugin implements Plugin {
    private final AnalyticsPlugin<Parcel, String> genericPlugin;

    public ParcelTypeAnalyticsPlugin() throws IOException {
        ParcelRepository repo = new ParcelRepository();

        this.genericPlugin = new AnalyticsPlugin<>(
                "Parcel Type Overview",
                "Analytics Plugin - Parcel Type Distribution",
                () -> {
                    try {
                        return repo.findAll();
                    } catch (IOException e) {
                        return new java.util.ArrayList<>();
                    }
                },
                Parcel::getType,
                type -> type
        );
    }

    @Override
    public String getName() {
        return genericPlugin.getName();
    }

    @Override
    public Node getWidget() {
        return genericPlugin.getWidget();
    }
}