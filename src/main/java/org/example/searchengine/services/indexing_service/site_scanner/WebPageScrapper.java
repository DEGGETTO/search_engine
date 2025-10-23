package org.example.searchengine.services.indexing_service.site_scanner;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.example.searchengine.services.db_service.SiteService;
import org.example.searchengine.utils.URIRegex;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

@Slf4j
@Data
@Component
@Scope(BeanDefinition.SCOPE_PROTOTYPE)
public class WebPageScrapper {
    @Value("${site-scanner-settings.timeout:30000}")
    private int timeout;
    @Value("${site-scanner-settings.userAgent:DefaultSiteScannerBot}")
    private String userAgent;
    @Value("${site-scanner-settings.referrer:http://www.google.com}")
    private String referrer;
    @Autowired
    private SiteService siteService;

    private final String url;
    private final String path;
    private int statusCode;
    private String statusMessage;
    private Document htmlDocument;
    public Set<String> childPagePathSet = new HashSet<>();

    public WebPageScrapper(String url, String path) {
        this.url = url;
        this.path = path;
    }

    @PostConstruct
    public void postConstruct() {
        try {
            Connection.Response response = Jsoup.connect(url + path)
                    .timeout(timeout)
                    .userAgent(userAgent)
                    .referrer(referrer)
                    .ignoreHttpErrors(true)
                    .execute();
            statusCode = response.statusCode();
            statusMessage = response.statusMessage();
            htmlDocument = response.parse();
        } catch (IOException e) {
            log.error(e.getMessage());
            statusCode = 503;
            statusMessage = "503 Service not available";
            htmlDocument = Jsoup.parse("");
        }
        initChildPagePathSet();
    }

    private void initChildPagePathSet() {
        String regex = URIRegex.PROTOCOL + url + URIRegex.RESOURCE_PATH + URIRegex.END_POINT;
        Pattern pattern = Pattern.compile(regex);

        Elements elements = htmlDocument.select("a[href]");
        for (Element element : elements) {
            String childLink = element.absUrl("href");
            if (pattern.matcher(childLink).find()) {
                String childPath = URI.create(childLink).getPath();
                childPagePathSet.add(childPath);
            }
        }
    }
}
