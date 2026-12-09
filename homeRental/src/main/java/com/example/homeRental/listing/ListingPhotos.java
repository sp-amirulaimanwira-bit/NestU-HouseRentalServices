package com.example.homeRental.listing;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;

import org.springframework.web.multipart.MultipartFile;

final class ListingPhotos {

    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final int MAX_PIXELS = 12_000_000;
    private static final int MAX_PHOTOS = 5;

    private ListingPhotos() {
    }

    static List<ListingPhoto> read(List<MultipartFile> files) {
        var selected = files.stream().filter(file -> !file.isEmpty()).toList();
        if (selected.size() > MAX_PHOTOS) {
            throw new IllegalArgumentException("Select up to five photos.");
        }

        var photos = new ArrayList<ListingPhoto>();
        for (MultipartFile file : selected) {
            if (file.getSize() > MAX_BYTES) {
                throw new IllegalArgumentException("Each photo must be 2 MB or smaller.");
            }
            photos.add(readPhoto(file));
        }
        return photos;
    }

    private static ListingPhoto readPhoto(MultipartFile file) {
        try {
            byte[] data = file.getBytes();
            try (var input = new MemoryCacheImageInputStream(new ByteArrayInputStream(data))) {
                var readers = ImageIO.getImageReaders(input);
                if (!readers.hasNext()) {
                    throw invalidPhoto();
                }
                var reader = readers.next();
                try {
                    String contentType = switch (reader.getFormatName()) {
                        case "JPEG", "jpeg", "JPG", "jpg" -> "image/jpeg";
                        case "PNG", "png" -> "image/png";
                        default -> throw invalidPhoto();
                    };
                    reader.setInput(input, true, true);
                    if ((long) reader.getWidth(0) * reader.getHeight(0) > MAX_PIXELS) {
                        throw new IllegalArgumentException("Each photo must be 12 megapixels or smaller.");
                    }
                    reader.read(0).flush();
                    return new ListingPhoto(contentType, data);
                } finally {
                    reader.dispose();
                }
            }
        } catch (IOException ex) {
            throw invalidPhoto();
        }
    }

    private static IllegalArgumentException invalidPhoto() {
        return new IllegalArgumentException("Upload readable JPEG or PNG photos.");
    }
}
