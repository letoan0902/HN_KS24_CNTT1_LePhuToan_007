package org.example.lephutoan_hakathon.model;

public class Artwork {
    private Long id;
    private String title;
    private String artist;
    private Integer year;
    private String artImage;

    public Artwork() {
    }

    public Artwork(Long id, String title, String artist, Integer year, String artImage) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.year = year;
        this.artImage = artImage;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public String getArtImage() {
        return artImage;
    }

    public void setArtImage(String artImage) {
        this.artImage = artImage;
    }
}
