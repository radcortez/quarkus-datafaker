package io.quarkiverse.datafaker.app;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;

import net.datafaker.Faker;

@Path("/faker")
public class DatafakerResource {
    @Inject
    Faker faker;

    @GET
    @Path("/name")
    public String name() {
        return faker.name().fullName();
    }
}
