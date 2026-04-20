package org.example.lephutoan_hakathon.service;

import org.example.lephutoan_hakathon.dto.ArtworkForm;
import org.example.lephutoan_hakathon.model.Artwork;
import org.example.lephutoan_hakathon.repository.ArtworkRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;

@Service
public class ArtworkService {
    private final ArtworkRepository artworkRepository;

    public ArtworkService(ArtworkRepository artworkRepository) {
        this.artworkRepository = artworkRepository;
    }

    public List<Artwork> search(String keyword) {
        List<Artwork> artworks = artworkRepository.findAll();
        if (!StringUtils.hasText(keyword)) {
            return artworks;
        }

        String normalizedKeyword = keyword.trim().toLowerCase(Locale.ROOT);
        return artworks.stream()
                .filter(artwork -> containsIgnoreCase(artwork.getTitle(), normalizedKeyword)
                        || containsIgnoreCase(artwork.getArtist(), normalizedKeyword))
                .toList();
    }

    public Artwork findById(Long id) {
        return artworkRepository.findById(id);
    }

    public Long getNextId() {
        return artworkRepository.getNextId();
    }

    public Artwork create(ArtworkForm form, String artImage) {
        Artwork artwork = new Artwork(
                form.getId(),
                form.getTitle().trim(),
                form.getArtist().trim(),
                form.getYear(),
                artImage
        );
        return artworkRepository.save(artwork);
    }

    public boolean update(Long id, ArtworkForm form, String artImage) {
        Artwork artwork = new Artwork(
                id,
                form.getTitle().trim(),
                form.getArtist().trim(),
                form.getYear(),
                artImage
        );
        return artworkRepository.update(artwork);
    }

    public boolean delete(Long id) {
        return artworkRepository.deleteById(id);
    }

    public ArtworkForm toForm(Artwork artwork) {
        ArtworkForm form = new ArtworkForm();
        form.setId(artwork.getId());
        form.setTitle(artwork.getTitle());
        form.setArtist(artwork.getArtist());
        form.setYear(artwork.getYear());
        form.setCurrentArtImage(artwork.getArtImage());
        return form;
    }

    private boolean containsIgnoreCase(String source, String keyword) {
        return source != null && source.toLowerCase(Locale.ROOT).contains(keyword);
    }
}
