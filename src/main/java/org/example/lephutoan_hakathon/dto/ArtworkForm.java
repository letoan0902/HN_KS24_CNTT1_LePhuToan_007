package org.example.lephutoan_hakathon.dto;

import jakarta.validation.constraints.*;
import org.springframework.web.multipart.MultipartFile;

public class ArtworkForm {
    private Long id;

    @NotBlank(message = "Tên tác phẩm không được để trống")
    @Size(min = 5, max = 150, message = "Tên tác phẩm phải từ 5 đến 150 ký tự")
    private String title;

    @NotBlank(message = "Tên họa sĩ không được để trống")
    private String artist;

    @NotNull(message = "Năm sáng tác không được để trống")
    @Min(value = 1000, message = "Năm sáng tác phải lớn hơn hoặc bằng 1000")
    @Max(value = 2026, message = "Năm sáng tác phải bé hơn hoặc bằng 2026")
    private Integer year;

    private String currentArtImage;
    private MultipartFile imageFile;

    public ArtworkForm() {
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

    public String getCurrentArtImage() {
        return currentArtImage;
    }

    public void setCurrentArtImage(String currentArtImage) {
        this.currentArtImage = currentArtImage;
    }

    public MultipartFile getImageFile() {
        return imageFile;
    }

    public void setImageFile(MultipartFile imageFile) {
        this.imageFile = imageFile;
    }
}
