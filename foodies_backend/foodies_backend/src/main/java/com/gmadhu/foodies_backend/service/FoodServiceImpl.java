package com.gmadhu.foodies_backend.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.gmadhu.foodies_backend.dto.FoodRequest;
import com.gmadhu.foodies_backend.dto.FoodResponse;
import com.gmadhu.foodies_backend.entity.FoodEntity;
import com.gmadhu.foodies_backend.repository.FoodRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class FoodServiceImpl implements FoodService {

    @Autowired
    private FoodRepository foodRepository;

    private final Path uploadDir = Paths.get("uploads");

    @Value("${app.base-url:http://localhost:9090}")
    private String baseUrl;

    @Value("${cloudinary.cloud.name:}")
    private String cloudName;

    @Value("${cloudinary.api.key:}")
    private String apiKey;

    @Value("${cloudinary.api.secret:}")
    private String apiSecret;

    private Cloudinary cloudinary() {
        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true));
    }

    @Override
    public String uploadFile(MultipartFile file) {
        try {
            if (!cloudName.isBlank()) {
                Map<?, ?> result = cloudinary().uploader()
                        .upload(file.getBytes(), ObjectUtils.emptyMap());
                return result.get("secure_url").toString();
            }

            String original = file.getOriginalFilename();
            String extension = original.substring(original.lastIndexOf(".") + 1);
            String key = UUID.randomUUID() + "." + extension;
            try (InputStream input = file.getInputStream()) {
                Files.createDirectories(uploadDir);
                Files.copy(input, uploadDir.resolve(key));
            }
            return baseUrl + "/api/foods/images/" + key;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "File upload failed");
        }
    }

    @Override
    public FoodResponse addFood(FoodRequest request, MultipartFile file) {
        FoodEntity food = convertToEntity(request);
        food.setImageUrl(uploadFile(file));
        return convertToResponse(foodRepository.save(food));
    }

    @Override
    public List<FoodResponse> readFoods() {
        return foodRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public FoodResponse readFood(String id) {
        FoodEntity food = foodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Food not found for the id:" + id));
        return convertToResponse(food);
    }

    @Override
    public boolean deleteFile(String filename) {
        try {
            if (!cloudName.isBlank()) {
                int dot = filename.lastIndexOf(".");
                String publicId = dot > 0 ? filename.substring(0, dot) : filename;
                cloudinary().uploader().destroy(publicId, ObjectUtils.emptyMap());
            } else {
                Files.deleteIfExists(uploadDir.resolve(filename));
            }
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    @Override
    public void deleteFood(String id) {
        FoodResponse food = readFood(id);
        String imageUrl = food.getImageUrl();
        if (deleteFile(imageUrl.substring(imageUrl.lastIndexOf("/") + 1))) {
            foodRepository.deleteById(id);
        }
    }

    private FoodEntity convertToEntity(FoodRequest request) {
        return FoodEntity.builder()
                .name(request.getName())
                .description(request.getDescription())
                .category(request.getCategory())
                .price(request.getPrice())
                .build();
    }

    private FoodResponse convertToResponse(FoodEntity entity) {
        return FoodResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .category(entity.getCategory())
                .price(entity.getPrice())
                .imageUrl(entity.getImageUrl())
                .build();
    }
}