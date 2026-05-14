package lt.viko.eif.jguscia.newsScraper.dto;
/**
 * Data transfer object containing parsed article information.
 */
public class ScrapeResult {

    private String link;
    private String title;
    private String body;
    /**
     * Creates a scrape result with article link, title, and body text.
     *
     * @param link original article link
     * @param title parsed article title
     * @param body parsed article body text
     */
    public ScrapeResult(String link, String title, String body) {
        this.link = link;
        this.title = title;
        this.body = body;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }
}

//lrytas
// pradinis elementas        <h3 class="text-lg font-semibold leading-6 text-black-custom">
// full link                <a href="/lietuvosdiena/kriminalai/2026/05/08/news/pasienieciai-sutrukde-trims-is-pabrades-pasprukusiems-migrantams-isskristi-i-berlyna-42351799" class="">
// title                    Pasieniečiai sutrukdė trims iš Pabradės pasprukusiems migrantams išskristi į Berlyną <!----></a><!----></h3>

// in full post view
// title                    <div class="summary"></div>
// tekstas visi elementai-> <div class="custom-text text-black-custom text-xl leading-[1.9rem]"></div>



//delfi
// pradinis elementas        <h5 class="headline-title headline-title--size-h4 headline-title--size-sm-h6">
// full link                <a href="https://www.delfi.lt/naujienos/uzsienyje/tai-luzio-momentas-lenkija-pirmoji-zenge-zingsni-kuri-netrukus-zengs-ir-lietuva-120247628" tabindex="0">
// title
// „Tai lūžio momentas“: Lenkija pirmoji žengė žingsnį, kurį netrukus žengs ir Lietuva</a> <!----> <!----></h5>

// in full post view
// title                    <h1 class="article-info__title" data-v-667ab346=""></h1>
// tekstas                  visi  <div class="fragment fragment-html fragment-html--paragraph fragment--teaser"><p></p></div>



//respublika
// full link                <a class="news_title_red_link_small" style="font-size:16px; color: black;" href="/lt/naujienos/lietuva/nusikaltimai_ir_nelaimes/dhl-padegamuju-siuntu-byla-parodymus-dave-pirmas-kaltinamasis/">
// title                    DHL padegamųjų siuntų byla: pirmasis parodymus davė Ukrainos pilietis</a>

// in full post view
// title                    <h1 class="news_title_red_link" style="display: inline; float: unset;">DHL padegamųjų siuntų byla: pirmasis parodymus davė Ukrainos pilietis</h1>
// tekstas                  <div id="p2"> all child <p> except first 2





