package com.library.service.impl;

import com.library.service.ExternalBookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementation of ExternalBookService using Open Library API.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Service
public class OpenLibraryServiceImpl implements ExternalBookService {

    private static final Logger logger = LoggerFactory.getLogger(OpenLibraryServiceImpl.class);
    private static final String OPEN_LIBRARY_API = "https://openlibrary.org";

    private final RestTemplate restTemplate;

    @Value("${library.external-api.enabled:true}")
    private boolean apiEnabled;

    @Value("${library.external-api.timeout:5000}")
    private int timeout;

    public OpenLibraryServiceImpl() {
        this.restTemplate = new RestTemplate();
    }

    @Override
    @Cacheable(value = "externalBooks", key = "#isbn")
    public Optional<BookMetadata> fetchByIsbn(String isbn) {
        if (!apiEnabled) {
            logger.debug("External API disabled");
            return Optional.empty();
        }

        try {
            logger.info("Fetching book by ISBN: {}", isbn);
            
            String url = OPEN_LIBRARY_API + "/isbn/" + isbn + ".json";
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> data = response.getBody();
                return Optional.of(parseBookData(data, isbn));
            }
        } catch (Exception e) {
            logger.error("Error fetching book from Open Library: {}", isbn, e);
        }
        
        return Optional.empty();
    }

    @Override
    @Cacheable(value = "externalBookSearch", key = "'title:' + #title + ':' + #limit")
    public List<BookMetadata> searchByTitle(String title, int limit) {
        if (!apiEnabled) {
            return new ArrayList<>();
        }

        try {
            logger.info("Searching books by title: {}", title);
            
            String url = OPEN_LIBRARY_API + "/search.json?title=" + 
                    java.net.URLEncoder.encode(title, "UTF-8") + "&limit=" + limit;
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return parseSearchResults(response.getBody());
            }
        } catch (Exception e) {
            logger.error("Error searching books by title: {}", title, e);
        }
        
        return new ArrayList<>();
    }

    @Override
    @Cacheable(value = "externalBookSearch", key = "'author:' + #author + ':' + #limit")
    public List<BookMetadata> searchByAuthor(String author, int limit) {
        if (!apiEnabled) {
            return new ArrayList<>();
        }

        try {
            logger.info("Searching books by author: {}", author);
            
            String url = OPEN_LIBRARY_API + "/search.json?author=" + 
                    java.net.URLEncoder.encode(author, "UTF-8") + "&limit=" + limit;
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return parseSearchResults(response.getBody());
            }
        } catch (Exception e) {
            logger.error("Error searching books by author: {}", author, e);
        }
        
        return new ArrayList<>();
    }

    @Override
    public Optional<String> fetchCoverUrl(String isbn) {
        // Open Library Cover API
        String coverUrl = "https://covers.openlibrary.org/b/isbn/" + isbn + "-L.jpg";
        return Optional.of(coverUrl);
    }

    private BookMetadata parseBookData(Map<String, Object> data, String isbn) {
        BookMetadata metadata = new BookMetadata();
        metadata.setIsbn(isbn);
        metadata.setTitle((String) data.get("title"));
        metadata.setDescription(getDescription(data));
        
        if (data.get("number_of_pages") != null) {
            metadata.setPageCount(((Number) data.get("number_of_pages")).intValue());
        }
        
        metadata.setCoverUrl(fetchCoverUrl(isbn).orElse(null));
        
        return metadata;
    }

    private List<BookMetadata> parseSearchResults(Map<String, Object> response) {
        List<BookMetadata> results = new ArrayList<>();
        
        List<Map<String, Object>> docs = (List<Map<String, Object>>) response.get("docs");
        if (docs != null) {
            for (Map<String, Object> doc : docs) {
                BookMetadata metadata = new BookMetadata();
                metadata.setTitle((String) doc.get("title"));
                
                List<String> authors = (List<String>) doc.get("author_name");
                metadata.setAuthors(authors);
                
                List<String> isbns = (List<String>) doc.get("isbn");
                if (isbns != null && !isbns.isEmpty()) {
                    metadata.setIsbn(isbns.get(0));
                }
                
                if (doc.get("first_publish_year") != null) {
                    metadata.setPublishYear(((Number) doc.get("first_publish_year")).intValue());
                }
                
                List<String> publishers = (List<String>) doc.get("publisher");
                metadata.setPublishers(publishers);
                
                results.add(metadata);
            }
        }
        
        return results;
    }

    private String getDescription(Map<String, Object> data) {
        Object description = data.get("description");
        if (description instanceof String) {
            return (String) description;
        } else if (description instanceof Map) {
            return (String) ((Map) description).get("value");
        }
        return null;
    }
}
// Fix: Handle external API timeout
