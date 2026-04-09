package it.unipd.dei.webapp.resource;

import com.fasterxml.jackson.core.JsonGenerator;
import java.util.List;
import java.util.ArrayList;

/**
 * Represents a category and its associated list of movies. Allows to provide cleaner JSON responses.
 */
public class CategoryWithMovies extends AbstractResource{

    /**
     * The category details.
     */
    private final Category category;

    /**
     * The list of movies belonging to this category.
     */
    private final List<Movie> movies;

    /**
     * Creates a new CategoryWithMovies object.
     * @param category the category details.
     * @param movies   the list of movies in this category.
     */
    public CategoryWithMovies(Category category, List<Movie> movies) {
        this.category = category;
        this.movies = (movies != null) ? movies : new ArrayList<>();
    }

    /**
     * Returns the category details.
     * * @return the category.
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Returns the list of movies.
     * * @return the list of movies.
     */
    public List<Movie> getMovies() {
        return movies;
    }

    /**
     * Writes the JSON representation of the movie role.
     *
     * @param jg the generator to use for writing.
     * @throws Exception if an error occurs during JSON writing.
     */
//    @Override
//    public void writeJSON(JsonGenerator jg) throws Exception {
//        jg.writeStartObject();
//
//        // Serialize the Category details
//        if (category != null) {
//            jg.writeFieldName("category");
//            category.writeJSON(jg);
//        }
//
//        // Serialize the List of Movies
//        jg.writeArrayFieldStart("movies");
//        for (Movie m : movies) {
//            m.writeJSON(jg);
//        }
//        jg.writeEndArray();
//
//        jg.writeEndObject();
//    }
}
