package lt.viko.eif.jguscia.newsScraper.service;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

class RespublikaListParserTest {
    private final RespublikaListParser respublikaListParser = new RespublikaListParser();

    // Tests that Respublika article links are parsed from the listing HTML.
    @Test
    void parseShouldReturnArticleLinks() {
        String html = """
                <html>
                    <body>
                        <a class="news_title_red_link_small" href="article-1">Article 1</a>
                        <a class="news_title_red_link_small" href="article-2">Article 2</a>
                    </body>
                </html>
                """;
        List<String> result = respublikaListParser.parse(html);
        assertThat(result).containsExactly(
                "http://respublika.lt/article-1",
                "http://respublika.lt/article-2"
        );
    }

    // Tests that links outside the expected Respublika structure are ignored.
    @Test
    void parseShouldIgnoreLinksWithoutExpectedClass() {
        String html = """
                <html>
                    <body>
                        <a href="article-1">Wrong link</a>
                        <a class="other_class" href="article-2">Wrong class</a>
                    </body>
                </html>
                """;
        List<String> result = respublikaListParser.parse(html);
        assertThat(result).isEmpty();
    }

    // Tests that only links with href attributes are parsed.
    @Test
    void parseShouldIgnoreExpectedClassWithoutHref() {
        String html = """
                <html>
                    <body>
                        <a class="news_title_red_link_small">No href</a>
                        <a class="news_title_red_link_small" href="article-1">Article 1</a>
                    </body>
                </html>
                """;
        List<String> result = respublikaListParser.parse(html);
        assertThat(result).containsExactly(
                "http://respublika.lt/article-1"
        );
    }

    // Tests that empty HTML returns an empty list.
    @Test
    void parseShouldReturnEmptyListWhenHtmlIsEmpty() {
        List<String> result = respublikaListParser.parse("");
        assertThat(result).isEmpty();
    }
}