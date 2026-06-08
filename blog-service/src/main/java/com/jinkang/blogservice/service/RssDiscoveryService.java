package com.jinkang.blogservice.service;

import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class RssDiscoveryService {

    public List<FeedCandidate> discoverFeeds(String url) {
        List<FeedCandidate> candidates = new ArrayList<>();
        
        try {
            if (looksLikeFeed(url)) {
                candidates.add(new FeedCandidate(url, "RSS/Atom Feed", url));
                return candidates;
            }

            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(10000)
                    .get();

            Elements links = doc.select("link[type='application/rss+xml'], link[type='application/atom+xml'], " +
                                        "link[type='application/rdf+xml'], a[href*='rss'], a[href*='atom'], a[href*='feed']");
            
            for (Element link : links) {
                String href = link.attr("href");
                if (href != null && !href.isEmpty()) {
                    String absoluteUrl = makeAbsolute(url, href);
                    String title = link.attr("title");
                    if (title == null || title.isEmpty()) {
                        title = link.text();
                    }
                    if (title == null || title.isEmpty()) {
                        title = "RSS/Atom Feed";
                    }
                    
                    if (!containsUrl(candidates, absoluteUrl)) {
                        candidates.add(new FeedCandidate(absoluteUrl, title, absoluteUrl));
                    }
                }
            }

            if (candidates.isEmpty()) {
                guessCommonFeedUrls(url, candidates);
            }

        } catch (Exception e) {
            log.error("Failed to discover feeds from url: " + url, e);
        }
        
        return candidates;
    }

    private boolean looksLikeFeed(String url) {
        String lowerUrl = url.toLowerCase();
        return lowerUrl.contains("/rss") || lowerUrl.contains("/atom") || 
               lowerUrl.contains("/feed") || lowerUrl.endsWith(".xml") ||
               lowerUrl.endsWith(".rss") || lowerUrl.endsWith(".atom");
    }

    private void guessCommonFeedUrls(String baseUrl, List<FeedCandidate> candidates) {
        List<String> guesses = new ArrayList<>();
        guesses.add("/rss");
        guesses.add("/rss.xml");
        guesses.add("/feed");
        guesses.add("/feed.xml");
        guesses.add("/atom");
        guesses.add("/atom.xml");
        guesses.add("/index.xml");
        guesses.add("/blog/rss");
        guesses.add("/blog/feed");
        guesses.add("/news/rss");
        
        for (String guess : guesses) {
            try {
                String fullUrl = makeAbsolute(baseUrl, guess);
                if (!containsUrl(candidates, fullUrl)) {
                    candidates.add(new FeedCandidate(fullUrl, "Possible RSS Feed", fullUrl));
                }
            } catch (Exception e) {
                // 忽略无效的URL
            }
        }
    }

    private String makeAbsolute(String baseUrl, String href) {
        try {
            if (href.startsWith("http://") || href.startsWith("https://")) {
                return href;
            }
            
            URL base = new URL(baseUrl);
            URL absolute = new URL(base, href);
            return absolute.toString();
        } catch (Exception e) {
            return href;
        }
    }

    private boolean containsUrl(List<FeedCandidate> candidates, String url) {
        return candidates.stream().anyMatch(c -> c.getUrl().equals(url));
    }

    public static class FeedCandidate {
        private String url;
        private String title;
        private String feedUrl;

        public FeedCandidate(String url, String title, String feedUrl) {
            this.url = url;
            this.title = title;
            this.feedUrl = feedUrl;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getFeedUrl() {
            return feedUrl;
        }

        public void setFeedUrl(String feedUrl) {
            this.feedUrl = feedUrl;
        }
    }
}
