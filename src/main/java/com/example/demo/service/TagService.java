package com.example.demo.service;

import com.example.demo.models.Tag;
import com.example.demo.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TagService {

    @Autowired
    private TagRepository tagRepository;

    // ===================================================================================================================
    // Admin: Buat tag baru
    public Tag createTag(String tagName) {
        if (tagName == null || tagName.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tag tidak boleh kosong!");
        }

        String cleanName = tagName.trim();
        if (tagRepository.existsByName(cleanName)) {
            throw new IllegalArgumentException("Tag '" + cleanName + "' sudah ada!");
        }

        String idTag = UUID.randomUUID().toString();
        Tag newTag = new Tag(idTag, cleanName);
        tagRepository.save(newTag);
        return newTag;
    }

    // ===================================================================================================================
    // Admin: Hapus tag
    public void deleteTag(String idTag) {
        tagRepository.deleteById(idTag);
    }

    // ===================================================================================================================
    // Admin & Form Post: tag terurut
    public List<Tag> getAllTagsSorted(String direction) {
        return tagRepository.findAllSorted(direction);
    }

    public List<Tag> getTagsByPostId(String idPost) {
        return tagRepository.findByPostId(idPost);
    }

    // Data grafik Top 10 tag terbanyak dipakai
    public Map<String, Integer> getTagUsageStats(Integer limit) {
        return tagRepository.getTagUsageStats(limit);
    }
}