package lt.viko.eif.jguscia.newsScraper.service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
/**
 * Service for extracting article links from a Respublika news listing page.
 */
@Service
public class RespublikaListParser {
    /**
     * Parses the given Respublika HTML and returns article URLs.
     *
     * @param html HTML content of the Respublika listing page
     * @return list of parsed article URLs
     */
    public List<String> parse(String html) {
        List<String> hrefs = new ArrayList<>();
        Document document = Jsoup.parse(html);
        Elements links = document.select("a.news_title_red_link_small[href]");
        for (Element link : links) {
            String url = "http://respublika.lt/" + link.attr("href");
                hrefs.add(url);
        }
        return hrefs;
    }
}
