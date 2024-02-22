package helper.rest;

import data.api.RestHandlerInterface;

import java.util.List;
import java.util.Map;

public class RestHandler implements RestHandlerInterface {

    @Override
    public void init() throws Exception {

    }

    @Override
    public void setupFreeMarker() throws Exception {

    }

    @Override
    public List<Map<String, Object>> getStammdaten() {
        return null;
    }

    @Override
    public List<Map<String, Object>> getReden() {
        return null;
    }
}
