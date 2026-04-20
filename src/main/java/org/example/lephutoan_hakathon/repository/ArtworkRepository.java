package org.example.lephutoan_hakathon.repository;

import org.example.lephutoan_hakathon.model.Artwork;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class ArtworkRepository {
    private final List<Artwork> artworks = new ArrayList<>();
    private final AtomicLong idSequence = new AtomicLong();

    public ArtworkRepository() {
        artworks.add(new Artwork(1L, "Thiếu nữ bên hoa huệ", "Tô Ngọc Vân", 1943, "thieunubenhoahue.jpg"));
        artworks.add(new Artwork(2L, "Em Thúy", "Trần Văn Cẩn", 1943, "emthuy.jpg"));
        artworks.add(new Artwork(3L, "Kết nạp đảng ở Điện Biên Phủ", "Nguyễn Sáng", 1963, "ketnapdangodienbienphu.jpg"));
        idSequence.set(artworks.stream()
                .map(Artwork::getId)
                .max(Long::compareTo)
                .orElse(0L));
    }

    public synchronized List<Artwork> findAll() {
        return artworks.stream()
                .sorted(Comparator.comparingLong(Artwork::getId))
                .map(this::copyOf)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public synchronized Artwork findById(Long id) {
        return artworks.stream()
                .filter(artwork -> artwork.getId().equals(id))
                .findFirst()
                .map(this::copyOf)
                .orElse(null);
    }

    public synchronized Long getNextId() {
        return idSequence.get() + 1;
    }

    public synchronized Artwork save(Artwork artwork) {
        Artwork toSave = copyOf(artwork);
        if (toSave.getId() == null) {
            toSave.setId(idSequence.incrementAndGet());
        } else {
            idSequence.updateAndGet(current -> Math.max(current, toSave.getId()));
        }
        artworks.add(toSave);
        return copyOf(toSave);
    }

    public synchronized boolean update(Artwork artwork) {
        for (int i = 0; i < artworks.size(); i++) {
            if (artworks.get(i).getId().equals(artwork.getId())) {
                artworks.set(i, copyOf(artwork));
                return true;
            }
        }
        return false;
    }

    public synchronized boolean deleteById(Long id) {
        return artworks.removeIf(artwork -> artwork.getId().equals(id));
    }

    private Artwork copyOf(Artwork artwork) {
        return new Artwork(
                artwork.getId(),
                artwork.getTitle(),
                artwork.getArtist(),
                artwork.getYear(),
                artwork.getArtImage()
        );
    }
}
