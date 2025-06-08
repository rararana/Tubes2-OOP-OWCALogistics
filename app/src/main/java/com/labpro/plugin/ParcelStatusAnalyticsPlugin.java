package com.labpro.plugin;

import java.io.IOException;

import com.labpro.enums.ParcelStatus;
import com.labpro.model.Parcel;
import com.labpro.repository.ParcelRepository;
import com.labpro.service.RepositoryManager;

import javafx.scene.Node;


public class ParcelStatusAnalyticsPlugin implements Plugin {
    private final AnalyticsPlugin<Parcel, ParcelStatus> genericPlugin;
    ParcelRepository repo = RepositoryManager.getInstance().getParcelRepository();

    public ParcelStatusAnalyticsPlugin() throws IOException {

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
