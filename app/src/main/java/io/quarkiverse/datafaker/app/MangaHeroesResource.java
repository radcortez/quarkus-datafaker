package io.quarkiverse.datafaker.app;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;

@Path("/manga_heroes")
public class MangaHeroesResource {
    @Inject
    MangaHeroes mangaHeroes;

    @GET
    @Path("/name")
    public String name() {
        return mangaHeroes.name();
    }
}
