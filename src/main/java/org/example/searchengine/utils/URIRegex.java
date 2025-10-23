package org.example.searchengine.utils;

import lombok.extern.slf4j.Slf4j;
import org.example.searchengine.exceptions.URIFormatException;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class URIRegex {
    public static final String PROTOCOL = "^(https?:\\/\\/)?";
    public static final String DOMAIN = "(([\\da-z-]+\\.)+([a-z]{2,6}))";
    public static final String RESOURCE_PATH = "((\\/[\\w-]*)+)?";
    public static final String ALLOWED_PAGE_FORMATS = "(\\.html)|(\\.other_format)";
    public static final String END_POINT = "(\\/[\\w-]+((\\?[\\w\\.-~=&\\/%]+)|(" + ALLOWED_PAGE_FORMATS + ")))?$";
    public static final String URL_FORMAT = PROTOCOL + DOMAIN;
    public static final String URI_FORMAT = URL_FORMAT + RESOURCE_PATH + END_POINT;

    public static boolean match(String link, String regex) {
        Matcher matcher = Pattern.compile(URI_FORMAT).matcher(link);
        if (matcher.find()) {
            return switch (regex) {
                case PROTOCOL -> (matcher.group(1) != null);
                case DOMAIN -> (matcher.group(2) != null);
                case RESOURCE_PATH -> (matcher.group(5) != null);
                case END_POINT -> (matcher.group(7) != null);
                case URL_FORMAT -> (matcher.group(1) != null) && (matcher.group(2) != null);
                case URI_FORMAT -> (matcher.group(1) != null)
                        && (matcher.group(2) != null)
                        && ((matcher.group(5) != null) || (matcher.group(7) != null));
                default -> throw new IllegalStateException("Unexpected value: " + regex);
            };
        } else {
            throw new URIFormatException("The link does not match the URI format.", link);
        }
    }

    public static boolean hasProtocol(String link) {
        return match(link, PROTOCOL);
    }

    public static boolean hasDomain(String link) {
        return match(link, DOMAIN);
    }

    public static boolean hasResourcePath(String link) {
        return match(link, RESOURCE_PATH);
    }

    public static boolean hasEndPoint(String link) {
        return match(link, END_POINT);
    }

    public static boolean isURLFormat(String link) {
        return match(link, URL_FORMAT);
    }

    public static boolean isURIFormat(String link) {
        return match(link, URI_FORMAT);
    }

    public static String fixURLFormat(String link) {
        String fixedLink = link.trim();
        if (!URIRegex.hasProtocol(fixedLink)) {
            fixedLink = "https://" + fixedLink;
        } else {
            fixedLink = fixedLink.replaceFirst("^http://", "https://");
        }
        if (!URIRegex.hasDomain(fixedLink)) {
            throw new URIFormatException("Wrong link format.", link);
        }
        if (URIRegex.hasResourcePath(fixedLink)) {
            throw new URIFormatException("Resource path is no acceptable for URL format.", link);
        }
        fixedLink = fixedLink.replaceFirst("://www\\.", "://");
        if (!URIRegex.isURLFormat(fixedLink)) {
            throw new URIFormatException("Wrong URL format.", link);
        }
        return fixedLink;
    }

    public static String fixURIFormat(String link) {
        String fixedLink = link.trim();
        if (!URIRegex.hasProtocol(fixedLink)) {
            fixedLink = "https://" + fixedLink;
        } else {
            fixedLink = fixedLink.replaceFirst("^http://", "https://");
        }
        if (!URIRegex.hasDomain(fixedLink)) {
            throw new URIFormatException("Wrong link format.", link);
        }
        if (!URIRegex.hasResourcePath(fixedLink) && !URIRegex.hasEndPoint(fixedLink)) {
            throw new URIFormatException("The URI format requires a resource path or endpoint.", link);
        }
        fixedLink = fixedLink.replaceFirst("://www\\.", "://");
        if (!URIRegex.isURIFormat(fixedLink)) {
            throw new URIFormatException("Wrong URI format.", link);
        }
        return fixedLink;
    }
}