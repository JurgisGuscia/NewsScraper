package lt.viko.eif.jguscia.newsScraper.service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
/**
 * Service for extracting article links from an Lrytas news listing page.
 */
@Service
public class RytasListParser {
    /**
     * Parses the given Lrytas HTML and returns article URLs.
     *
     * @param html HTML content of the Lrytas listing pag
     * @return list of parsed article URLs
     */
    public List<String> parse(String html){
        List<String> hrefs = new ArrayList<>();
        Document document = Jsoup.parse(html);
        Elements links = document.select("H3.text-lg.font-semibold.leading-6.text-black-custom > a[href]");
        for (Element link : links) {
            if(!link.attr("href").contains("tv.lrytas.lt")) {
                String url = "http://lrytas.lt/" + link.attr("href");
                if (!url.endsWith("/comments")) {
                    hrefs.add(url);
                }
            }
        }
        return hrefs;
    }
}
