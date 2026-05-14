package lt.viko.eif.jguscia.newsScraper.service;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

class DelfiListParserTest {
    private final DelfiListParser delfiListParser = new DelfiListParser();
    // Tests that Delfi article links are parsed from the listing HTML.
    @Test
    void parseShouldReturnArticleLinks() {
        String html = """
                <html>
                    <body>
                        <h5 class="headline-title headline-title--size-h4 headline-title--size-sm-h6">
                            <a href="https://www.delfi.lt/news/article-1">Article 1</a>
                        </h5>
                        <h5 class="headline-title headline-title--size-h4 headline-title--size-sm-h6">
                            <a href="https://www.delfi.lt/news/article-2">Article 2</a>
                        </h5>
                    </body>
                </html>
                """;
        List<String> result = delfiListParser.parse(html);
        assertThat(result).containsExactly(
                "https://www.delfi.lt/news/article-1",
                "https://www.delfi.lt/news/article-2"
        );
    }

    // Tests that relative /news links are converted into full Delfi URLs.
    @Test
    void parseShouldConvertRelativeNewsLinksToFullUrls() {
        String html = """
                <html>
                    <body>
                        <h5 class="headline-title headline-title--size-h4 headline-title--size-sm-h6">
                            <a href="/news/article-1">Article 1</a>
                        </h5>
                    </body>
                </html>
                """;
        List<String> result = delfiListParser.parse(html);
        assertThat(result).containsExactly(
                "https://www.delfi.lt//news/article-1"
        );
    }

    // Tests that discussion links are ignored.
    @Test
    void parseShouldIgnoreDiscussionLinks() {
        String html = """
                <html>
                    <body>
                        <h5 class="headline-title headline-title--size-h4 headline-title--size-sm-h6">
                            <a href="https://www.delfi.lt/news/article-1">Article 1</a>
                        </h5>
                        <h5 class="headline-title headline-title--size-h4 headline-title--size-sm-h6">
                            <a href="https://www.delfi.lt/news/article-1/diskusija">Discussion</a>
                        </h5>
                    </body>
                </html>
                """;
        List<String> result = delfiListParser.parse(html);
        assertThat(result).containsExactly(
                "https://www.delfi.lt/news/article-1"
        );
    }

    // Tests that links with different HTML structure are ignored.
    @Test
    void parseShouldIgnoreLinksOutsideExpectedHeadlineStructure() {
        String html = """
                <html>
                    <body>
                        <a href="https://www.delfi.lt/news/article-1">Wrong structure</a>

                        <h5 class="other-class">
                            <a href="https://www.delfi.lt/news/article-2">Wrong class</a>
                        </h5>
                    </body>
                </html>
                """;
        List<String> result = delfiListParser.parse(html);
        assertThat(result).isEmpty();
    }

    // Tests that empty HTML returns an empty list.
    @Test
    void parseShouldReturnEmptyListWhenHtmlIsEmpty() {
        List<String> result = delfiListParser.parse("");
        assertThat(result).isEmpty();
    }
}