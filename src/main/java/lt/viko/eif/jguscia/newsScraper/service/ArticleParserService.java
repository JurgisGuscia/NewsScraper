package lt.viko.eif.jguscia.newsScraper.service;

import lt.viko.eif.jguscia.newsScraper.dto.ScrapeResult;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
/**
 * Service for parsing scraped article HTML into article result objects.
 */
@Service
public class ArticleParserService {
    /**
     * Parses full article pages from supported news sources.
     *
     * @param htmls scraped article pages with their original URLs
     * @return list of parsed article results
     */
    public List<ScrapeResult> parse(List<ArticleScraperService.ScrapedPage> htmls){
        List<ScrapeResult> response = new ArrayList<>();
        for (ArticleScraperService.ScrapedPage html : htmls){
            Document document = Jsoup.parse(html.html());
            if(html.url().contains("lrytas.lt")) {
                String domain = html.url();
                String title = document.select("div.summary").text();
                Elements bodyElements = document.select(
                        "p.custom-text.text-black-custom.text-xl, div.custom-text.text-black-custom.text-xl"
                );
                String body = bodyElements.text();
                response.add(new ScrapeResult(domain, title, body));
            }
            if(html.url().contains("delfi.lt")) {
                String domain = html.url();
                String title = document.select("h1.article-info__title").text();
                Elements bodyElements = document.select(
                        "div.fragment.fragment-html.fragment-html--paragraph > p"
                );
                String body = bodyElements.text();
                response.add(new ScrapeResult(domain, title, body));
            }
            if(html.url().contains("respublika.lt")) {
                String domain = html.url();
                String title = document.select("h1.news_title_red_link").text();
                Elements bodyElements = document.select("div#p2 > p:gt(1)");
                String body = bodyElements.text();
                response.add(new ScrapeResult(domain, title, body));
            }
        }
        return response;
    }
}
