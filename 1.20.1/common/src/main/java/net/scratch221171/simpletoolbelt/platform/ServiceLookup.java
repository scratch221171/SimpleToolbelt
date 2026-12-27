package net.scratch221171.simpletoolbelt.platform;

import java.util.ServiceLoader;

public final class ServiceLookup {
    private ServiceLookup() {}

    public static <T> T find(Class<T> service) {
        return ServiceLoader.load(service, service.getClassLoader())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No implementation found for " + service.getName()));
    }
}
