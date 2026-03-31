package it.unipd.dei.webapp.resource;

public class Movie {
  private final Long id;
  private final String title;
  private final String synopsis;
  private final int releaseYear;
  private final int runningTime;
  private final AgeRating ageRating;
  private final double basePriceEur;
  private final String posterPic;
  private final String trailer;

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
  }

  public Long getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public String getSynopsis() {
    return synopsis;
  }

  public int getReleaseYear() {
    return releaseYear;
  }

  public int getRunningTime() {
    return runningTime;
  }

  public AgeRating getAgeRating() {
    return ageRating;
  }

  public double getBasePriceEur() {
    return basePriceEur;
  }

  public String getPosterPic() {
    return posterPic;
  }

  public String getTrailer() {
    return trailer;
  }

  public static MovieBuilder builder() {
    return new MovieBuilder();
  }

  public static class MovieBuilder {
    private Long id = null;
    private String title;
    private String synopsis;
    private int releaseYear;
    private int runningTime;
    private AgeRating ageRating;
    private double basePriceEur;
    private String posterPic;
    private String trailer = null;

    private MovieBuilder() {}

    public MovieBuilder withId(Long id) {
      this.id = id;
      return this;
    }

    public MovieBuilder withTitle(String title) {
      this.title = title;
      return this;
    }

    public MovieBuilder withSynopsis(String synopsis) {
      this.synopsis = synopsis;
      return this;
    }

    public MovieBuilder withReleaseYear(int releaseYear) {
      this.releaseYear = releaseYear;
      return this;
    }

    public MovieBuilder withRunningTime(int runningTime) {
      this.runningTime = runningTime;
      return this;
    }

    public MovieBuilder withAgeRating(AgeRating AgeRating) {
      this.ageRating = AgeRating;
      return this;
    }

    public MovieBuilder withBasePriceEur(double basePriceEur) {
      this.basePriceEur = basePriceEur;
      return this;
    }

    public MovieBuilder withPosterPic(String posterPic) {
      this.posterPic = posterPic;
      return this;
    }

    public MovieBuilder withTrailer(String trailer) {
      this.trailer = trailer;
      return this;
    }

    public Movie build() {
      /* validation */
      return new Movie(this);
    }
  }
}
