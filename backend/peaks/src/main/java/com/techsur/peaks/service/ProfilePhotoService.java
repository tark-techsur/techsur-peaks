package com.techsur.peaks.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import javax.imageio.ImageIO;
import javax.imageio.stream.ImageInputStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import com.techsur.peaks.repository.ExplorerRepository;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
public class ProfilePhotoService {
    private static final long MAX_BYTES = 5 * 1024 * 1024;
    private final ExplorerRepository explorers;
    private final String endpoint, region, accessKey, secretKey, bucket;

    public ProfilePhotoService(ExplorerRepository explorers,
            @Value("${peaks.storage.endpoint}") String endpoint,
            @Value("${peaks.storage.region}") String region,
            @Value("${peaks.storage.access-key}") String accessKey,
            @Value("${peaks.storage.secret-key}") String secretKey,
            @Value("${peaks.storage.bucket}") String bucket) {
        this.explorers = explorers; this.endpoint = endpoint; this.region = region;
        this.accessKey = accessKey; this.secretKey = secretKey; this.bucket = bucket;
    }

    private S3Client client() {
        if (endpoint.isBlank() || accessKey.isBlank() || secretKey.isBlank() || bucket.isBlank())
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Profile photo storage is not configured");
        return S3Client.builder().endpointOverride(URI.create(endpoint)).region(Region.of(region))
            .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
            .forcePathStyle(true).build();
    }

    public void upload(Long explorerId, MultipartFile file) throws IOException {
        if (file.isEmpty() || file.getSize() > MAX_BYTES)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose an image under 5 MB");
        byte[] original = file.getBytes();
        byte[] png;
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(original))) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a JPEG or PNG image");
            var reader = readers.next();
            try {
                String format = reader.getFormatName();
                if (!format.equalsIgnoreCase("jpeg") && !format.equalsIgnoreCase("png"))
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a JPEG or PNG image");
                reader.setInput(input, true, true);
                if (reader.getWidth(0) > 4096 || reader.getHeight(0) > 4096)
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image dimensions must not exceed 4096 pixels");
                BufferedImage image = reader.read(0);
                var output = new ByteArrayOutputStream();
                ImageIO.write(image, "png", output);
                png = output.toByteArray();
            } finally {
                reader.dispose();
            }
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (IOException | RuntimeException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid image", ex);
        }
        var explorer = explorers.findById(explorerId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        try (var s3 = client()) {
            s3.putObject(PutObjectRequest.builder().bucket(bucket).key(key(explorerId)).contentType("image/png").build(), RequestBody.fromBytes(png));
        }
        explorer.setProfileImageUrl("/api/explorers/" + explorerId + "/photo");
        explorers.save(explorer);
    }

    public byte[] get(Long explorerId) {
        var explorer = explorers.findById(explorerId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!("/api/explorers/" + explorerId + "/photo").equals(explorer.getProfileImageUrl()))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        try (var s3 = client()) {
            return s3.getObjectAsBytes(GetObjectRequest.builder().bucket(bucket).key(key(explorerId)).build()).asByteArray();
        }
    }

    private String key(Long explorerId) {
        return "explorer-photos/" + explorerId + "/profile.png";
    }
}
