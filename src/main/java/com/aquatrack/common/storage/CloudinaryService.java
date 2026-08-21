package com.aquatrack.common.storage;

import com.aquatrack.common.exception.StorageException;
import com.aquatrack.common.exception.ValidationException;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private static final List<String> ALLOWED_CONTENT_TYPES =
            List.of("image/png", "image/jpg", "image/jpeg", "image/gif");

    private final Cloudinary cloudinary;

    public StoredFile storedFile(MultipartFile file) {
        try {
            validateFile(file);

            Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(),
                    ObjectUtils.emptyMap());

            String publicId = (String) result.get("public_id");
            String secureUrl = (String) result.get("secure_url");
            return new StoredFile(publicId, secureUrl);
        }catch (Exception e){
            throw new StorageException("Error while uploading file", e);
        }
    }

    public void deleteFile(String publicId) {
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        }catch (Exception e){
            throw new StorageException("Error while deleting file", e);
        }
    }

    private void validateFile(MultipartFile file) {
        if(file == null || file.isEmpty()){
            throw new ValidationException("File is empty");
        }
        if(!ALLOWED_CONTENT_TYPES.contains(file.getContentType())){
            throw new ValidationException("File extension is not allowed");
        }
    }


}
