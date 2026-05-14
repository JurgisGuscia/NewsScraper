package lt.viko.eif.jguscia.newsScraper.service;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

class RytasListParserTest {
    private final RytasListParser rytasListParser = new RytasListParser();

    // Tests that Lrytas article links are parsed from the listing HTML.
    @Test
    void parseShouldReturnArticleLinks() {
        String html = """
                <html>
                    <body>
                        <h3 class="text-lg font-semibold leading-6 text-black-custom">
                            <a href="article-1">Article 1</a>
                        </h3>
                        <h3 class="text-lg font-semibold leading-6 text-black-custom">
                            <a href="article-2">Article 2</a>
                        </h3>
                    </body>
                </html>
                """;
        List<String> result = rytasListParser.parse(html);
        assertThat(result).containsExactly(
                "http://lrytas.lt/article-1",
                "http://lrytas.lt/article-2"
        );
    }

    // Tests that Lrytas TV links are ignored.
    @Test
    void parseShouldIgnoreTvLrytasLinks() {
        String html = """
                <html>
                    <body>
                        <h3 class="text-lg font-semibold leading-6 text-black-custom">
                            <a href="article-1">Article 1</a>
                        </h3>
                        <h3 class="text-lg font-semibold leading-6 text-black-custom">
                            <a href="https://tv.lrytas.lt/article-2">TV article</a>
                        </h3>
                    </body>
                </html>
                """;
        List<String> result = rytasListParser.parse(html);
        assertThat(result).containsExactly(
                "http://lrytas.lt/article-1"
        );
    }

    // Tests that comment links are ignored.
    @Test
    void parseShouldIgnoreCommentLinks() {
        String html = """
                <html>
                    <body>
                        <h3 class="text-lg font-semibold leading-6 text-black-custom">
                            <a href="article-1">Article 1</a>
                        </h3>
                        <h3 class="text-lg font-semibold leading-6 text-black-custom">
                            <a href="article-1/comments">Comments</a>
                        </h3>
                    </body>
                </html>
                """;
        List<String> result = rytasListParser.parse(html);
        assertThat(result).containsExactly(
                "http://lrytas.lt/article-1"
        );
    }

    // Tests that links outside the expected Lrytas headline structure are ignored.
    @Test
    void parseShouldIgnoreLinksOutsideExpectedHeadlineStructure() {
        String html = """
                <html>
                    <body>
                        <a href="article-1">Wrong structure</a>

                        <h3 class="other-class">
                            <a href="article-2">Wrong class</a>
                        </h3>
                    </body>
                </html>
                """;
        List<String> result = rytasListParser.parse(html);
        assertThat(result).isEmpty();
    }

    // Tests that empty HTML returns an empty list.
    @Test
    void parseShouldReturnEmptyListWhenHtmlIsEmpty() {
        List<String> result = rytasListParser.parse("");
        assertThat(result).isEmpty();
    }
}