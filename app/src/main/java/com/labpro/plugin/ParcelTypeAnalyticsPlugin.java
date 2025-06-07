package com.labpro.plugin;

import java.io.IOException;

import com.labpro.model.Parcel;
import com.labpro.repository.ParcelRepository;
import com.labpro.service.RepositoryManager;

import javafx.scene.Node;

public class ParcelTypeAnalyticsPlugin implements Plugin {
    private final AnalyticsPlugin<Parcel, String> genericPlugin;
    ParcelRepository repo = RepositoryManager.getInstance().getParcelRepository();

    public ParcelTypeAnalyticsPlugin() throws IOException {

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