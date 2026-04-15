package it.unipd.dei.webapp.resource;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a movie.
 * Since this is a very complex object, the Builder pattern helps you construct it (by providing a Fluent API).
 */
public class Movie extends AbstractResource {
  /**
   * The unique identifier of the movie
   */
  private final Integer id;

  /**
   * The title of the movie (English version)
   */
  private final String title;

  /**
   * The plot of the movie
   */
  private final String synopsis;

  /**
   * The release year of the movie (in the United States)
   */
  private final Integer releaseYear;

  /**
   * The duration of the movie (in minutes)
   */
  private final Integer runningTime;

  /**
   * The age classification of the movie
   */
  private final AgeRating ageRating;

  /**
   * The basic price of the movie
   */
  private final Double basePriceEur;

  /**
   * The path of the poster image
   */
  private final String posterPic;

  /**
   * The YouTube link of the trailer
   */
  private final String trailer;

  /**
   * Indicates whether the movie is currently active or available
   */
  private final boolean active;

  /**
   * The list of genres
   */
  private final List<Genre> genres;

  /**
   * The list of audio languages
   */
  private final List<Language> audios;

  /**
   * The list of subtitle languages
   */
  private final List<Language> subtitles;

  /**
   * The list of credits
   */
  private final List<Credit> credits;

  /**
   * Creates a movie with the help of {@link MovieBuilder}.
   * * @param builder the builder containing the movie configuration.
   */
  private Movie(MovieBuilder builder) {
    this.id = builder.id;
    this.title = builder.title;
    this.synopsis = builder.synopsis;
    this.releaseYear = builder.releaseYear;
    this.runningTime = builder.runningTime;
    this.ageRating = builder.ageRating;
    this.basePriceEur = builder.basePriceEur;
    this.posterPic = builder.posterPic;
    this.trailer = builder.trailer;
    this.active = builder.active;
    this.genres = List.copyOf(builder.genres);
    this.audios = List.copyOf(builder.audios);
    this.subtitles = List.copyOf(builder.subtitles);
    this.credits = List.copyOf(builder.credits);
  }

  /**
   * Returns the id.
   * * @return the id.
   */
  public Integer getId() {
    return id;
  }

  /**
   * Returns the title.
   * * @return the title.
   */
  public String getTitle() {
    return title;
  }

  /**
   * Returns the synopsis.
   * * @return the synopsis.
   */
  public String getSynopsis() {
    return synopsis;
  }

  /**
   * Returns the release year.
   * * @return the release year.
   */
  public Integer getReleaseYear() {
    return releaseYear;
  }

  /**
   * Returns the running time.
   * * @return the running time.
   */
  public Integer getRunningTime() {
    return runningTime;
  }

  /**
   * Returns the age rating.
   * * @return the age rating.
   */
  public AgeRating getAgeRating() {
    return ageRating;
  }

  /**
   * Returns the base price.
   * * @return the base price.
   */
  public Double getBasePriceEur() {
    return basePriceEur;
  }

  /**
   * Returns the poster path.
   * * @return the poster path.
   */
  public String getPosterPic() {
    return posterPic;
  }

  /**
   * Returns the trailer link.
   * * @return the trailer link.
   */
  public String getTrailer() {
    return trailer;
  }

  /**
   * Checks if the movie is active.
   * * @return {@code true} if active, {@code false} otherwise.
   */
  public boolean isActive() {
    return active;
  }

  /**
   * Returns the list of genres.
   * * @return the list of genres.
   */
  public List<Genre> getGenres() {
    return genres;
  }

  /**
   * Returns the list of audio languages.
   * * @return the list of audio languages.
   */
  public List<Language> getAudios() {
    return audios;
  }

  /**
   * Returns the list of subtitle languages.
   * * @return the list of subtitle languages.
   */
  public List<Language> getSubtitles() {
    return subtitles;
  }

  /**
   * Returns the list of credits.
   * * @return the list of credits.
   */
  public List<Credit> getCredits() {
    return credits;
  }


  /**
   * Returns a movie builder to construct a {@link Movie}.
   * * @return a new movie builder instance.
   */
  public static MovieBuilder builder() {
    return new MovieBuilder();
  }

  /**
   * Represents a movie builder.
   */
  public static class MovieBuilder {
    private Integer id;
    private String title;
    private String synopsis;
    private Integer releaseYear;
    private Integer runningTime;
    private AgeRating ageRating;
    private Double basePriceEur;
    private String posterPic;
    private String trailer;
    private boolean active;
    private List<Genre> genres = new ArrayList<>();
    private List<Language> audios = new ArrayList<>();
    private List<Language> subtitles = new ArrayList<>();
    private List<Credit> credits = new ArrayList<>();

    /**
     * Creates a movie builder.
     * This constructor is private to enforce the use of {@link Movie#builder()}.
     */
    private MovieBuilder() {}

    /**
     * Sets the unique identifier of the movie.
     * * @param id the unique identifier.
     * @return the movie builder itself.
     */
    public MovieBuilder withId(Integer id) {
      this.id = id;
      return this;
    }

    /**
     * Sets the title of the movie.
     * * @param title the title.
     * @return the movie builder itself.
     */
    public MovieBuilder withTitle(String title) {
      this.title = title;
      return this;
    }

    /**
     * Sets the plot of the movie.
     * * @param synopsis the plot.
     * @return the movie builder itself.
     */
    public MovieBuilder withSynopsis(String synopsis) {
      this.synopsis = synopsis;
      return this;
    }

    /**
     * Sets the release year of the movie.
     * * @param releaseYear the release year.
     * @return the movie builder itself.
     */
    public MovieBuilder withReleaseYear(Integer releaseYear) {
      this.releaseYear = releaseYear;
      return this;
    }

    /**
     * Sets the duration of the movie.
     * * @param runningTime the duration.
     * @return the movie builder itself.
     */
    public MovieBuilder withRunningTime(Integer runningTime) {
      this.runningTime = runningTime;
      return this;
    }

    /**
     * Sets the age classification of the movie.
     * * @param ageRating the age classification.
     * @return the movie builder itself.
     */
    public MovieBuilder withAgeRating(AgeRating ageRating) {
      this.ageRating = ageRating;
      return this;
    }

    /**
     * Sets the base price of the movie.
     * * @param basePriceEur the base price.
     * @return the movie builder itself.
     */
    public MovieBuilder withBasePriceEur(Double basePriceEur) {
      this.basePriceEur = basePriceEur;
      return this;
    }

    /**
     * Sets the path of the poster image.
     * * @param posterPic the poster path.
     * @return the movie builder itself.
     */
    public MovieBuilder withPosterPic(String posterPic) {
      this.posterPic = posterPic;
      return this;
    }

    /**
     * Sets the link of the trailer.
     * * @param trailer the trailer link.
     * @return the movie builder itself.
     */
    public MovieBuilder withTrailer(String trailer) {
      this.trailer = trailer;
      return this;
    }

    /**
     * Sets the active status of the movie.
     * * @param active the active status.
     * @return the movie builder itself.
     */
    public MovieBuilder withIsActive(boolean active) {
      this.active = active;
      return this;
    }

    /**
     * Sets the list of genres.
     * * @param genres list of genres.
     * @return the movie builder itself.
     */
    public MovieBuilder withGenres(List<Genre> genres) {
      this.genres = genres;
      return this;
    }

    /**
     * Sets the list of audio languages.
     * * @param audios the list of audio languages.
     * @return the movie builder itself.
     */
    public MovieBuilder withAudios(List<Language> audios) {
      this.audios = audios;
      return this;
    }

    /**
     * Sets the list of subtitle languages.
     * * @param subtitles the list of subtitle languages.
     * @return the movie builder itself.
     */
    public MovieBuilder withSubtitles(List<Language> subtitles) {
      this.subtitles = subtitles;
      return this;
    }

    /**
     * Sets the list of credits.
     * * @param credits the list of credits.
     * @return the movie builder itself.
     */
    public MovieBuilder withCredits(List<Credit> credits) {
      this.credits = credits;
      return this;
    }

    /**
     * Performs field validation and construction.
     * * @return a new {@link Movie} instance.
     */
    public Movie build() {
      /* validation */
      return new Movie(this);
    }
  }
}