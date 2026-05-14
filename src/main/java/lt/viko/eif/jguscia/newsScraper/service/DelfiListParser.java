package lt.viko.eif.jguscia.newsScraper.service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
/**
 * Service for extracting article links from a Delfi news listing page.
 */
@Service
public class DelfiListParser {
    /**
     * Parses the given Delfi HTML and returns article URLs.
     *
     * @param html HTML content of the Delfi listing page
     * @return list of parsed article URLs
     */
    public List<String> parse(String html) {
        List<String> hrefs = new ArrayList<>();
        Document document = Jsoup.parse(html);
        Elements links = document.select("h5.headline-title.headline-title--size-h4.headline-title--size-sm-h6 > a[href]");
        for (Element link : links) {
            String url = link.attr("href");
            if(url.startsWith("/news")) {
                url = "https://www.delfi.lt/" + url;
            }
            if (!url.endsWith("/diskusija")) {
                hrefs.add(url);
            }
        }
        return hrefs;
    }
}
