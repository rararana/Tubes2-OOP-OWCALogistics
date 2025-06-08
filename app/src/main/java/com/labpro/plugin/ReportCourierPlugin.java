package com.labpro.plugin;
import com.labpro.model.Courier;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ReportCourierPlugin extends ReportPlugin<Courier> {
    public ReportCourierPlugin() {
        super();
    }
    @Override
    public String getName() {
        return "Generate Courier Report";
    }

    @Override
    protected void setupGenerator(List<Courier> data) {
        headers = Arrays.asList("Name", "Gender", "Date of Birth");
        content = new ArrayList<>();
        for (Courier courier : data) {
            List<String> temp = new ArrayList<>();
            temp.add(courier.getCourierName());
            temp.add(courier.getGender().getString());
            temp.add(courier.getBirthDate().toString());
            content.add(temp);
        }
    }
}
