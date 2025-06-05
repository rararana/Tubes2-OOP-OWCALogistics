package com.labpro.plugin;

import com.labpro.enums.ParcelStatus;
import com.labpro.model.Parcel;
import com.labpro.repository.ParcelRepository;
import javafx.scene.Node;
import java.io.IOException;


public class ParcelStatusAnalyticsPlugin implements Plugin {
    private final AnalyticsPlugin<Parcel, ParcelStatus> genericPlugin;

    public ParcelStatusAnalyticsPlugin() throws IOException {
        ParcelRepository repo = new ParcelRepository();

        this.genericPlugin = new AnalyticsPlugin<>(
                "Parcel Status Overview",
                "Analytics Plugin - Parcel Status Distribution",
                () -> {
                    try {
                        return repo.findAll();
                    } catch (IOException e) {
                        return new java.util.ArrayList<>();
                    }
                },
                Parcel::getStatus,
                ParcelStatus::name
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
