package org.example.lephutoan_hakathon.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.example.lephutoan_hakathon.dto.ArtworkForm;
import org.example.lephutoan_hakathon.model.Artwork;
import org.example.lephutoan_hakathon.service.ArtworkService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Controller
@RequestMapping
public class ArtworkController {
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png");
    private static final String FALLBACK_IMAGE = "/images/default.png";

    private final ArtworkService artworkService;

    public ArtworkController(ArtworkService artworkService) {
        this.artworkService = artworkService;
    }

    @GetMapping
    public String home(
            @RequestParam(name = "keyword", required = false) String keyword,
            Model model
    ) {
        List<Artwork> artworks = artworkService.search(keyword);
        model.addAttribute("artworks", artworks);
        model.addAttribute("keyword", keyword == null ? "" : keyword.trim());
        model.addAttribute("hasKeyword", StringUtils.hasText(keyword));
        model.addAttribute("fallbackImage", FALLBACK_IMAGE);
        return "home";
    }

    @GetMapping("/artworks/add")
    public String viewAddForm(Model model) {
        ArtworkForm artworkForm = new ArtworkForm();
        artworkForm.setId(artworkService.getNextId());
        model.addAttribute("artworkForm", artworkForm);
        populateFormPage(model, false, null);
        return "artwork-form";
    }

    @PostMapping("/artworks/add")
    public String createArtwork(
            @Valid @ModelAttribute("artworkForm") ArtworkForm artworkForm,
            BindingResult result,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (artworkForm.getId() == null) {
            artworkForm.setId(artworkService.getNextId());
        }

        validateImageFile(artworkForm.getImageFile(), result);

        if (result.hasErrors()) {
            populateFormPage(model, false, null);
            return "artwork-form";
        }

        String artImage = storeImage(artworkForm.getImageFile(), request);
        Artwork createdArtwork = artworkService.create(artworkForm, artImage);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Đã thêm tác phẩm \"" + createdArtwork.getTitle() + "\" thành công."
        );
        return "redirect:/";
    }

    @GetMapping("/artworks/edit/{id}")
    public String viewEditForm(
            @PathVariable("id") Long id,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Artwork artwork = artworkService.findById(id);
        if (artwork == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy tác phẩm cần chỉnh sửa.");
            return "redirect:/";
        }

        model.addAttribute("artworkForm", artworkService.toForm(artwork));
        populateFormPage(model, true, id);
        return "artwork-form";
    }

    @PostMapping("/artworks/edit/{id}")
    public String updateArtwork(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("artworkForm") ArtworkForm artworkForm,
            BindingResult result,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Artwork existingArtwork = artworkService.findById(id);
        if (existingArtwork == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Tác phẩm không còn tồn tại.");
            return "redirect:/";
        }

        artworkForm.setId(id);
        if (!StringUtils.hasText(artworkForm.getCurrentArtImage())) {
            artworkForm.setCurrentArtImage(existingArtwork.getArtImage());
        }

        validateImageFile(artworkForm.getImageFile(), result);

        if (result.hasErrors()) {
            populateFormPage(model, true, id);
            return "artwork-form";
        }

        String artImage = artworkForm.getCurrentArtImage();
        if (artworkForm.getImageFile() != null && !artworkForm.getImageFile().isEmpty()) {
            artImage = storeImage(artworkForm.getImageFile(), request);
        }

        artworkService.update(id, artworkForm, artImage);
        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Đã cập nhật tác phẩm \"" + artworkForm.getTitle().trim() + "\"."
        );
        return "redirect:/";
    }

    @PostMapping("/artworks/delete/{id}")
    public String deleteArtwork(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes
    ) {
        boolean deleted = artworkService.delete(id);
        if (deleted) {
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa tác phẩm khỏi triển lãm.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy tác phẩm để xóa.");
        }
        return "redirect:/";
    }

    private void populateFormPage(Model model, boolean editMode, Long artworkId) {
        model.addAttribute("editMode", editMode);
        model.addAttribute("fallbackImage", FALLBACK_IMAGE);
        model.addAttribute("formAction",
                editMode ? "/artworks/edit/" + artworkId : "/artworks/add");
    }

    private void validateImageFile(MultipartFile imageFile, BindingResult result) {
        if (imageFile == null || imageFile.isEmpty()) {
            return;
        }

        String extension = StringUtils.getFilenameExtension(imageFile.getOriginalFilename());
        if (extension == null || !ALLOWED_EXTENSIONS.contains(extension.toLowerCase(Locale.ROOT))) {
            result.rejectValue("imageFile", "artwork.imageFile.invalid",
                    "Chỉ chấp nhận file ảnh định dạng .jpg hoặc .png");
        }
    }

    private String storeImage(MultipartFile imageFile, HttpServletRequest request) {
        if (imageFile == null || imageFile.isEmpty()) {
            return null;
        }

        String uploadRootPath = request.getServletContext().getRealPath("/images/uploads/");
        File uploadDirectory = new File(uploadRootPath);
        if (!uploadDirectory.exists()) {
            uploadDirectory.mkdirs();
        }

        String extension = StringUtils.getFilenameExtension(imageFile.getOriginalFilename());
        String storedFileName = UUID.randomUUID() + "." + extension.toLowerCase(Locale.ROOT);
        File destination = new File(uploadDirectory, storedFileName);

        try {
            imageFile.transferTo(destination);
        } catch (IOException e) {
            throw new RuntimeException("Không thể lưu ảnh tác phẩm", e);
        }

        return "uploads/" + storedFileName;
    }
}
