package com.karaokepro.app.domain.classifier

import com.karaokepro.app.data.local.entity.CategoryEntity
import com.karaokepro.app.domain.util.TextNormalizer

data class ClassificationMatch(
    val categoryName: String,
    val confidence: Float,
    val reason: String
)

data class ClassificationResult(
    val matches: List<ClassificationMatch>,
    val isIdentified: Boolean
) {
    val categoryNames: List<String>
        get() = matches.map { it.categoryName }
}

data class AudioCharacteristics(
    val durationMs: Long = 0L,
    val bitrateBps: Int = 0,
    val sampleRateHz: Int = 0,
    val estimatedBpm: Int? = null
)

/**
 * Offline intelligent rhythm/genre classifier.
 *
 * Combines:
 * 1. Embedded metadata genre tags & release year tags
 * 2. Folder path taxonomy cues (e.g., /Sertanejo/, /Gospel/, /Anos 80/)
 * 3. Curated Brazilian & International artist dictionary
 * 4. Title & keyword signals (including romantic/gospel/decade cues)
 * 5. Optional audio characteristics (BPM / duration cues)
 *
 * Conservative policy: if no category reaches [CONFIDENCE_THRESHOLD], returns ONLY
 * "Não identificado" instead of guessing.
 */
object RhythmClassifier {

    const val CONFIDENCE_THRESHOLD = 0.60f

    private val genreTagRules: Map<String, List<String>> = mapOf(
        "Sertanejo" to listOf("sertanejo", "modao", "caipira", "universitario", "arrocha", "sofrência", "sofrencia", "country br"),
        "Forró" to listOf("forro", "forró", "baiao", "xote", "arrasta pe", "pe de serra", "vaquejada"),
        "Piseiro" to listOf("piseiro", "pisadinha", "bregadeira"),
        "Pagode" to listOf("pagode", "pagodinho", "pagode 90"),
        "Samba" to listOf("samba", "sambao", "partido alto", "samba enredo", "bossa nova"),
        "Gospel" to listOf("gospel", "louvor", "adoracao", "crista", "evangelica", "harpa crista", "christian", "worship", "catolica", "hino"),
        "Rock" to listOf("rock", "hard rock", "pop rock", "rock nacional", "metal", "punk", "grunge", "classic rock", "indie rock", "alternative"),
        "Pop nacional" to listOf("pop nacional", "pop br", "pop brasileiro", "brazilian pop"),
        "Pop internacional" to listOf("pop internacional", "international pop", "dance pop", "synthpop", "electropop"),
        "Funk" to listOf("funk", "funk carioca", "baile funk", "funk melody", "funk ostentacao", "mandelao"),
        "Axé" to listOf("axe", "axé", "bahia", "carnaval", "trio eletrico", "pagodao baiano"),
        "MPB" to listOf("mpb", "musica popular brasileira", "tropicalia", "bossa"),
        "Românticas" to listOf("romantica", "romanticas", "romantico", "romantic", "ballad", "balada", "love song", "brega romantico", "flashback romantico"),
        "Anos 80" to listOf("anos 80", "80s", "decada de 80", "flashback 80"),
        "Anos 90" to listOf("anos 90", "90s", "decada de 90", "flashback 90"),
        "Anos 2000" to listOf("anos 2000", "2000s", "decada de 2000"),
        "Internacionais" to listOf("internacional", "internacionais", "english", "ingles", "flashback internacional", "latin", "spanish", "espanhol")
    )

    private val artistCatalog: Map<String, List<String>> = mapOf(
        // Sertanejo
        "chitaozinho xororo" to listOf("Sertanejo", "Românticas"),
        "chitaozinho e xororo" to listOf("Sertanejo", "Românticas"),
        "bruno marrone" to listOf("Sertanejo", "Românticas"),
        "bruno e marrone" to listOf("Sertanejo", "Românticas"),
        "zeze di camargo" to listOf("Sertanejo", "Românticas"),
        "zeze di camargo e luciano" to listOf("Sertanejo", "Românticas"),
        "leandro e leonardo" to listOf("Sertanejo", "Românticas", "Anos 90"),
        "leonardo" to listOf("Sertanejo"),
        "jorge e mateus" to listOf("Sertanejo"),
        "jorge mateus" to listOf("Sertanejo"),
        "gusttavo lima" to listOf("Sertanejo"),
        "marilia mendonca" to listOf("Sertanejo", "Românticas"),
        "henrique e juliano" to listOf("Sertanejo"),
        "maiara e maraisa" to listOf("Sertanejo"),
        "luan santana" to listOf("Sertanejo", "Pop nacional"),
        "milionario e jose rico" to listOf("Sertanejo"),
        "tiao carreiro" to listOf("Sertanejo"),
        "eduardo costa" to listOf("Sertanejo", "Românticas"),
        "cesar menotti" to listOf("Sertanejo"),
        "victor e leo" to listOf("Sertanejo", "Românticas"),
        "simone e simaria" to listOf("Sertanejo", "Forró"),
        "simone mendes" to listOf("Sertanejo"),
        "ana castela" to listOf("Sertanejo"),
        "ze neto e cristiano" to listOf("Sertanejo"),
        "matheus e kauan" to listOf("Sertanejo"),
        "daniel" to listOf("Sertanejo", "Românticas"),
        "sergio reis" to listOf("Sertanejo"),
        "paula fernandes" to listOf("Sertanejo", "Românticas"),
        "cristiano araujo" to listOf("Sertanejo"),
        "amado batista" to listOf("Sertanejo", "Românticas"),
        "gian e giovanni" to listOf("Sertanejo", "Românticas"),
        "rick e renner" to listOf("Sertanejo"),
        "joao paulo e daniel" to listOf("Sertanejo", "Anos 90"),
        "michel telo" to listOf("Sertanejo"),
        "israel e rodolffo" to listOf("Sertanejo"),
        "lauana prado" to listOf("Sertanejo"),

        // Forró
        "luiz gonzaga" to listOf("Forró", "MPB"),
        "dominguinhos" to listOf("Forró", "MPB"),
        "falamansa" to listOf("Forró"),
        "calcinha preta" to listOf("Forró", "Românticas"),
        "avioes do forro" to listOf("Forró"),
        "xand aviao" to listOf("Forró", "Piseiro"),
        "wesley safadao" to listOf("Forró", "Piseiro"),
        "limao com mel" to listOf("Forró", "Românticas"),
        "mastruz com leite" to listOf("Forró", "Anos 90"),
        "magniﬁcos" to listOf("Forró", "Românticas"),
        "magnificos" to listOf("Forró", "Românticas"),
        "desejo de menina" to listOf("Forró", "Românticas"),
        "frank aguiar" to listOf("Forró"),
        "alceu valenca" to listOf("Forró", "MPB"),
        "elba ramalho" to listOf("Forró", "MPB"),
        "solange almeida" to listOf("Forró"),
        "rastape" to listOf("Forró"),
        "bicho de pe" to listOf("Forró"),

        // Piseiro
        "joao gomes" to listOf("Piseiro", "Forró"),
        "baroes da pisadinha" to listOf("Piseiro"),
        "os baroes da pisadinha" to listOf("Piseiro"),
        "tarcisio do acordeon" to listOf("Piseiro", "Forró"),
        "vitor fernandes" to listOf("Piseiro"),
        "ze vaqueiro" to listOf("Piseiro", "Forró"),
        "nattan" to listOf("Piseiro", "Forró"),
        "mari fernandez" to listOf("Piseiro", "Forró"),
        "henry freitas" to listOf("Piseiro", "Forró"),
        "raii saia rodada" to listOf("Piseiro", "Forró"),
        "saia rodada" to listOf("Piseiro", "Forró"),

        // Pagode
        "so pra contrariar" to listOf("Pagode", "Anos 90"),
        "spc" to listOf("Pagode", "Anos 90"),
        "alexandre pires" to listOf("Pagode", "Românticas"),
        "exaltasamba" to listOf("Pagode", "Anos 90"),
        "pericles" to listOf("Pagode", "Românticas"),
        "thiaguinho" to listOf("Pagode"),
        "raca negra" to listOf("Pagode", "Anos 90", "Românticas"),
        "sorriso maroto" to listOf("Pagode", "Românticas"),
        "ferrugem" to listOf("Pagode", "Românticas"),
        "belo" to listOf("Pagode", "Românticas"),
        "soweto" to listOf("Pagode", "Anos 90"),
        "katinguele" to listOf("Pagode", "Anos 90"),
        "grupo revelacao" to listOf("Pagode", "Samba"),
        "revelacao" to listOf("Pagode", "Samba"),
        "turma do pagode" to listOf("Pagode"),
        "menos e mais" to listOf("Pagode"),
        "dilsinho" to listOf("Pagode", "Românticas"),
        "pixote" to listOf("Pagode", "Românticas"),
        "mumuzinho" to listOf("Pagode", "Samba"),
        "jeito moleque" to listOf("Pagode", "Anos 2000"),
        "art popular" to listOf("Pagode", "Anos 90"),
        "molejo" to listOf("Pagode", "Anos 90"),
        "negritude junior" to listOf("Pagode", "Anos 90"),
        "os travessos" to listOf("Pagode", "Anos 90"),

        // Samba
        "zeca pagodinho" to listOf("Samba", "Pagode"),
        "alcione" to listOf("Samba", "MPB"),
        "beth carvalho" to listOf("Samba"),
        "cartola" to listOf("Samba", "MPB"),
        "martinho da vila" to listOf("Samba"),
        "jorge aragao" to listOf("Samba"),
        "diogo nogueira" to listOf("Samba"),
        "arlindo cruz" to listOf("Samba"),
        "bezerra da silva" to listOf("Samba"),
        "fundo de quintal" to listOf("Samba", "Pagode"),
        "paulinho da viola" to listOf("Samba", "MPB"),
        "clara nunes" to listOf("Samba", "MPB"),
        "demônios da garoa" to listOf("Samba"),
        "demonios da garoa" to listOf("Samba"),
        "adoniran barbosa" to listOf("Samba"),
        "seu jorge" to listOf("Samba", "MPB"),

        // Gospel
        "aline barros" to listOf("Gospel"),
        "fernandinho" to listOf("Gospel"),
        "gabriela rocha" to listOf("Gospel"),
        "diante do trono" to listOf("Gospel"),
        "ana paula valadao" to listOf("Gospel"),
        "anderson freire" to listOf("Gospel"),
        "cassiane" to listOf("Gospel"),
        "damares" to listOf("Gospel"),
        "bruna karla" to listOf("Gospel"),
        "thalles roberto" to listOf("Gospel"),
        "andre valadao" to listOf("Gospel"),
        "isadora pompeo" to listOf("Gospel"),
        "preto no branco" to listOf("Gospel"),
        "kleber lucas" to listOf("Gospel"),
        "regis danese" to listOf("Gospel"),
        "eyshila" to listOf("Gospel"),
        "midian lima" to listOf("Gospel"),
        "morada" to listOf("Gospel"),
        "casa worship" to listOf("Gospel"),
        "kemuel" to listOf("Gospel"),
        "harpa crista" to listOf("Gospel"),
        "padre marcelo rossi" to listOf("Gospel"),
        "padre fabio de melo" to listOf("Gospel"),
        "hillsong" to listOf("Gospel", "Internacionais"),
        "fernanda brum" to listOf("Gospel"),
        "shirley carvalhaes" to listOf("Gospel"),
        "lauriete" to listOf("Gospel"),
        "elaine martins" to listOf("Gospel"),
        "eli soares" to listOf("Gospel"),

        // Rock (BR + Intl)
        "legiao urbana" to listOf("Rock", "Anos 80"),
        "renato russo" to listOf("Rock", "Anos 80"),
        "titas" to listOf("Rock", "Anos 80"),
        "paralamas do sucesso" to listOf("Rock", "Anos 80"),
        "os paralamas do sucesso" to listOf("Rock", "Anos 80"),
        "baraovermelho" to listOf("Rock", "Anos 80"),
        "barao vermelho" to listOf("Rock", "Anos 80"),
        "cazuza" to listOf("Rock", "Anos 80", "MPB"),
        "engenheiros do hawaii" to listOf("Rock", "Anos 80"),
        "capital inicial" to listOf("Rock"),
        "charlie brown jr" to listOf("Rock", "Anos 2000"),
        "los hermanos" to listOf("Rock", "Anos 2000"),
        "skank" to listOf("Rock", "Pop nacional"),
        "jota quest" to listOf("Rock", "Pop nacional"),
        "cpm 22" to listOf("Rock", "Anos 2000"),
        "nx zero" to listOf("Rock", "Anos 2000"),
        "pitty" to listOf("Rock", "Anos 2000"),
        "raul seixas" to listOf("Rock"),
        "rita lee" to listOf("Rock", "MPB"),
        "kid abelha" to listOf("Rock", "Pop nacional", "Anos 80"),
        "rpm" to listOf("Rock", "Anos 80"),
        "ira" to listOf("Rock", "Anos 80"),
        "ultraje a rigor" to listOf("Rock", "Anos 80"),
        "mamonas assassinas" to listOf("Rock", "Anos 90"),
        "raimundos" to listOf("Rock", "Anos 90"),
        "biquini cavadao" to listOf("Rock", "Anos 80"),
        "o rappa" to listOf("Rock"),
        "detonautas" to listOf("Rock", "Anos 2000"),
        "queen" to listOf("Rock", "Internacionais", "Anos 80"),
        "bon jovi" to listOf("Rock", "Internacionais", "Anos 80"),
        "guns n roses" to listOf("Rock", "Internacionais", "Anos 80"),
        "nirvana" to listOf("Rock", "Internacionais", "Anos 90"),
        "ac dc" to listOf("Rock", "Internacionais"),
        "metallica" to listOf("Rock", "Internacionais"),
        "linkin park" to listOf("Rock", "Internacionais", "Anos 2000"),
        "coldplay" to listOf("Rock", "Pop internacional", "Internacionais"),
        "u2" to listOf("Rock", "Internacionais"),
        "aerosmith" to listOf("Rock", "Internacionais"),
        "scorpions" to listOf("Rock", "Internacionais", "Românticas"),
        "red hot chili peppers" to listOf("Rock", "Internacionais"),
        "the beatles" to listOf("Rock", "Internacionais"),
        "beatles" to listOf("Rock", "Internacionais"),
        "pink floyd" to listOf("Rock", "Internacionais"),
        "oasis" to listOf("Rock", "Internacionais", "Anos 90"),
        "evanescence" to listOf("Rock", "Internacionais", "Anos 2000"),
        "green day" to listOf("Rock", "Internacionais"),
        "foo fighters" to listOf("Rock", "Internacionais"),

        // Pop nacional
        "lulu santos" to listOf("Pop nacional", "Rock", "Anos 80"),
        "roberto carlos" to listOf("Românticas", "MPB", "Pop nacional"),
        "fabio jr" to listOf("Românticas", "Pop nacional"),
        "sandy e junior" to listOf("Pop nacional", "Anos 90"),
        "rouge" to listOf("Pop nacional", "Anos 2000"),
        "kelly key" to listOf("Pop nacional", "Anos 2000"),
        "iza" to listOf("Pop nacional"),
        "luisa sonza" to listOf("Pop nacional", "Funk"),
        "pabllo vittar" to listOf("Pop nacional"),
        "gloria groove" to listOf("Pop nacional"),
        "jao" to listOf("Pop nacional"),
        "melim" to listOf("Pop nacional"),
        "anavitoria" to listOf("Pop nacional", "MPB"),
        "vitor kley" to listOf("Pop nacional"),
        "vanessa da mata" to listOf("Pop nacional", "MPB"),
        "nando reis" to listOf("Pop nacional", "Rock"),
        "kell smith" to listOf("Pop nacional"),
        "claudinho e buchecha" to listOf("Funk", "Pop nacional", "Anos 90"),
        "roupa nova" to listOf("Românticas", "Pop nacional", "Anos 80"),
        "fagner" to listOf("MPB", "Românticas"),
        "ze ramalho" to listOf("MPB", "Rock"),

        // Pop internacional & Internacionais
        "michael jackson" to listOf("Pop internacional", "Internacionais", "Anos 80"),
        "madonna" to listOf("Pop internacional", "Internacionais", "Anos 80"),
        "whitney houston" to listOf("Pop internacional", "Internacionais", "Românticas"),
        "celine dion" to listOf("Pop internacional", "Internacionais", "Românticas", "Anos 90"),
        "mariah carey" to listOf("Pop internacional", "Internacionais", "Românticas"),
        "adele" to listOf("Pop internacional", "Internacionais", "Românticas"),
        "bruno mars" to listOf("Pop internacional", "Internacionais"),
        "ed sheeran" to listOf("Pop internacional", "Internacionais", "Românticas"),
        "taylor swift" to listOf("Pop internacional", "Internacionais"),
        "lady gaga" to listOf("Pop internacional", "Internacionais"),
        "beyonce" to listOf("Pop internacional", "Internacionais"),
        "rihanna" to listOf("Pop internacional", "Internacionais"),
        "katy perry" to listOf("Pop internacional", "Internacionais"),
        "britney spears" to listOf("Pop internacional", "Internacionais", "Anos 2000"),
        "backstreet boys" to listOf("Pop internacional", "Internacionais", "Anos 90"),
        "elton john" to listOf("Pop internacional", "Internacionais", "Românticas"),
        "phil collins" to listOf("Pop internacional", "Internacionais", "Anos 80"),
        "cyndi lauper" to listOf("Pop internacional", "Internacionais", "Anos 80"),
        "a ha" to listOf("Pop internacional", "Internacionais", "Anos 80"),
        "abba" to listOf("Pop internacional", "Internacionais"),
        "bee gees" to listOf("Pop internacional", "Internacionais"),
        "elvis presley" to listOf("Internacionais", "Rock"),
        "frank sinatra" to listOf("Internacionais", "Românticas"),
        "shakira" to listOf("Pop internacional", "Internacionais"),
        "dua lipa" to listOf("Pop internacional", "Internacionais"),
        "the weeknd" to listOf("Pop internacional", "Internacionais"),
        "justin bieber" to listOf("Pop internacional", "Internacionais"),
        "maroon 5" to listOf("Pop internacional", "Internacionais"),
        "amy winehouse" to listOf("Pop internacional", "Internacionais"),
        "roxette" to listOf("Pop internacional", "Internacionais", "Anos 90"),
        "lionel richie" to listOf("Pop internacional", "Internacionais", "Românticas", "Anos 80"),
        "air supply" to listOf("Internacionais", "Românticas", "Anos 80"),
        "bryan adams" to listOf("Rock", "Internacionais", "Românticas"),
        "george michael" to listOf("Pop internacional", "Internacionais", "Anos 80"),

        // Funk
        "anitta" to listOf("Funk", "Pop nacional"),
        "ludmilla" to listOf("Funk", "Pop nacional"),
        "mc kevinho" to listOf("Funk"),
        "kevinho" to listOf("Funk"),
        "mc livinho" to listOf("Funk"),
        "mc hariel" to listOf("Funk"),
        "mc ryan sp" to listOf("Funk"),
        "mc pedrinho" to listOf("Funk"),
        "mc don juan" to listOf("Funk"),
        "mc gui" to listOf("Funk"),
        "mc guime" to listOf("Funk"),
        "mc pocahontas" to listOf("Funk"),
        "pocah" to listOf("Funk"),
        "valesca popozuda" to listOf("Funk"),
        "bonde do tigrao" to listOf("Funk", "Anos 2000"),
        "mc marcinho" to listOf("Funk"),
        "latino" to listOf("Funk", "Pop nacional"),
        "dennis dj" to listOf("Funk"),
        "pedro sampaio" to listOf("Funk", "Pop nacional"),
        "lexa" to listOf("Funk", "Pop nacional"),
        "mc daniel" to listOf("Funk"),

        // Axé
        "ivete sangalo" to listOf("Axé"),
        "claudia leitte" to listOf("Axé"),
        "chiclete com banana" to listOf("Axé"),
        "bell marques" to listOf("Axé"),
        "banda eva" to listOf("Axé"),
        "asa de aguia" to listOf("Axé"),
        "daniela mercury" to listOf("Axé"),
        "harmonia do samba" to listOf("Axé"),
        "leo santana" to listOf("Axé"),
        "psirico" to listOf("Axé"),
        "e o tchan" to listOf("Axé", "Anos 90"),
        "araketu" to listOf("Axé", "Anos 90"),
        "cheiro de amor" to listOf("Axé"),
        "babado novo" to listOf("Axé", "Anos 2000"),
        "jammil" to listOf("Axé"),
        "olodum" to listOf("Axé"),
        "timbalada" to listOf("Axé"),
        "netinho" to listOf("Axé", "Anos 90"),
        "margareth menezes" to listOf("Axé"),
        "parangole" to listOf("Axé"),

        // MPB
        "caetano veloso" to listOf("MPB"),
        "chico buarque" to listOf("MPB"),
        "djavan" to listOf("MPB", "Românticas"),
        "marisa monte" to listOf("MPB", "Pop nacional"),
        "gilberto gil" to listOf("MPB"),
        "elis regina" to listOf("MPB"),
        "milton nascimento" to listOf("MPB"),
        "gal costa" to listOf("MPB"),
        "maria bethania" to listOf("MPB"),
        "tom jobim" to listOf("MPB"),
        "vinicius de moraes" to listOf("MPB"),
        "toquinho" to listOf("MPB"),
        "tim maia" to listOf("MPB", "Românticas"),
        "jorge ben jor" to listOf("MPB", "Samba"),
        "cassia eller" to listOf("MPB", "Rock"),
        "ana carolina" to listOf("MPB", "Românticas"),
        "seu jorge" to listOf("MPB", "Samba"),
        "tribalistas" to listOf("MPB", "Pop nacional", "Anos 2000"),
        "adriana calcanhotto" to listOf("MPB"),
        "almir sater" to listOf("MPB", "Sertanejo"),
        "belchior" to listOf("MPB"),
        "ney matogrosso" to listOf("MPB"),
        "gonzaguinha" to listOf("MPB"),
        "lenine" to listOf("MPB"),
        "maria gadu" to listOf("MPB"),
        "tiago iorc" to listOf("MPB", "Pop nacional")
    )

    private val titleKeywordRules: Map<String, List<String>> = mapOf(
        "Gospel" to listOf(
            "porque ele vive", "aleluia", "hallelujah", "jesus", "deus e fiel", "espirito santo",
            "louvor", "adoracao", "harpa crista", "grandioso es tu", "faz um milagre",
            "raridade", "ninguem explica deus", "ressuscita me", "sabor de mel", "deus de promessas",
            "lugar secreto", "me atraiu", "bondade de deus", "tu es fiel", "oceanos"
        ),
        "Sertanejo" to listOf(
            "evidencias", "boate azul", "fio de cabelo", "sinonimos", "dormi na praca",
            "galopeira", "chora me liga", "ai se eu te pego", "infiel", "cheirosa",
            "telefone mudo", "majestade o sabia", "chalana", "saudade da minha terra",
            "no dia em que eu sai de casa", "e o amor", "pense em mim", "entre tapas e beijos"
        ),
        "Pagode" to listOf(
            "a barata", "cheia de manias", "deixa acontecer", "ta vendo aquela lua",
            "lancinho", "telegrama", "que se chama amor", "coracao radiante", "cilada",
            "me apaixonei pela pessoa errada", "depois do prazer", "mineirinho", "essa tal liberdade"
        ),
        "Rock" to listOf(
            "anna julia", "tempo perdido", "pais e filhos", "eduardo e monica", "faroeste caboclo",
            "mulher de fases", "exagerado", "bohemian rhapsody", "livin on a prayer",
            "sweet child o mine", "hotel california", "we are the champions", "primeiros erros"
        ),
        "Forró" to listOf(
            "asa branca", "xote dos milagres", "xote da alegria", "rindo a toa",
            "manchete dos jornais", "voce nao vale nada", "meu vaqueiro meu peao", "esperando na janela"
        ),
        "Piseiro" to listOf(
            "meu pedaco de pecado", "rita", "ta rocheda", "basta voce me ligar", "investe em mim",
            "aquelas coisas", "volta comigo bb"
        ),
        "Axé" to listOf(
            "sorte grande", "poeira", "eva", "we are carnaval", "prefixo de verao",
            "diga que valeu", "canto da cidade", "farao", "beija flor", "danca do vampiro"
        ),
        "Funk" to listOf(
            "show das poderosas", "vai malandra", "olha a explosao", "bum bum tam tam",
            "cerol na mao", "glamurosa", "rap da felicidade", "so love", "envolver"
        ),
        "MPB" to listOf(
            "garota de ipanema", "aguas de marco", "aquarela", "oceano", "flor de lis",
            "sozinho", "como nossos pais", "velha infancia", "azul da cor do mar", "gostava tanto de voce"
        ),
        "Românticas" to listOf(
            "my heart will go on", "i will always love you", "total eclipse of the heart",
            "careless whisper", "amor i love you", "como e grande o meu amor por voce",
            "detalhes", "alma gemea", "dona", "whisky a go go", "chuva de prata"
        )
    )

    private val internationalEnglishStopwords = setOf(
        "the", "love", "heart", "night", "you", "your", "with", "without", "forever",
        "always", "never", "world", "dream", "baby", "tonight", "dance", "fire", "rain",
        "angel", "heaven", "sweet", "broken", "beautiful", "remember", "nothing", "everything"
    )

    /**
     * Classifies a song into one or more categories using all locally available metadata,
     * folder path, artist/title cues, year, and optional audio features.
     *
     * Never invents a genre when evidence is weak: returns "Não identificado" instead.
     */
    fun classify(
        title: String,
        artist: String,
        rawGenre: String = "",
        filePath: String = "",
        year: Int? = null,
        audio: AudioCharacteristics? = null
    ): ClassificationResult {
        val scores = LinkedHashMap<String, Float>()
        val reasons = LinkedHashMap<String, String>()

        fun addScore(category: String, score: Float, reason: String) {
            val prev = scores[category] ?: 0f
            val combined = minOf(1.0f, prev + score)
            scores[category] = combined
            if (!reasons.containsKey(category) || score >= prev) {
                reasons[category] = reason
            }
        }

        val normGenre = TextNormalizer.normalize(rawGenre)
        val normPath = TextNormalizer.normalize(filePath)
        val normArtist = TextNormalizer.normalize(artist)
        val normTitle = TextNormalizer.normalize(title)
        val combinedArtistTitle = "$normArtist $normTitle".trim()

        // 1. Explicit metadata genre tag (high confidence: 0.90)
        if (normGenre.isNotBlank()) {
            for ((category, keywords) in genreTagRules) {
                if (keywords.any { kw -> matchesTokenOrPhrase(normGenre, TextNormalizer.normalize(kw)) }) {
                    addScore(category, 0.90f, "Tag de gênero: $rawGenre")
                }
            }
            if (normGenre == "pop") {
                if (isLikelyInternational(normTitle, normArtist)) {
                    addScore("Pop internacional", 0.78f, "Tag Pop + idioma internacional")
                    addScore("Internacionais", 0.70f, "Idioma internacional")
                } else if (normArtist.isNotBlank()) {
                    addScore("Pop nacional", 0.65f, "Tag Pop")
                }
            }
        }

        // 2. Folder path taxonomy cues (strong signal when library is organized by folders: 0.80)
        if (normPath.isNotBlank()) {
            val pathSegments = filePath.split('/', '\\').dropLast(1).map { TextNormalizer.normalize(it) }
            for (seg in pathSegments) {
                if (seg.isBlank()) continue
                for ((category, keywords) in genreTagRules) {
                    if (keywords.any { kw -> matchesTokenOrPhrase(seg, TextNormalizer.normalize(kw)) }) {
                        addScore(category, 0.80f, "Pasta: $seg")
                    }
                }
            }
        }

        // 3. Curated artist dictionary (high confidence: 0.85)
        if (normArtist.isNotBlank() || normTitle.isNotBlank()) {
            for ((knownArtist, categories) in artistCatalog) {
                val matched = (normArtist.isNotBlank() && matchesTokenOrPhrase(normArtist, knownArtist)) ||
                    (knownArtist.length >= 6 && matchesTokenOrPhrase(combinedArtistTitle, knownArtist))
                if (matched) {
                    categories.forEachIndexed { idx, category ->
                        val weight = if (idx == 0) 0.85f else 0.72f
                        addScore(category, weight, "Artista reconhecido: $knownArtist")
                    }
                }
            }
        }

        // 4. Known song title keywords (strong confidence: 0.75)
        if (normTitle.isNotBlank()) {
            for ((category, titleKeys) in titleKeywordRules) {
                if (titleKeys.any { tk -> matchesTokenOrPhrase(normTitle, tk) }) {
                    addScore(category, 0.75f, "Título característico")
                }
            }
            // Funk artist prefix heuristic: "MC <nome>"
            if (Regex("(^|\\s)mc\\s+[a-z0-9]+").containsMatchIn(normArtist)) {
                addScore("Funk", 0.78f, "Prefixo MC detectado")
            }
        }

        // 5. Release year metadata -> Decade category (only as additive or standalone if valid decade)
        if (year != null) {
            when (year) {
                in 1980..1989 -> addScore("Anos 80", 0.85f, "Ano $year")
                in 1990..1999 -> addScore("Anos 90", 0.85f, "Ano $year")
                in 2000..2009 -> addScore("Anos 2000", 0.85f, "Ano $year")
            }
        }

        // 6. Optional audio characteristics (supporting signal only — never forces a wild guess)
        if (audio?.estimatedBpm != null && scores.isNotEmpty()) {
            val bpm = audio.estimatedBpm
            if (bpm in 60..85 && scores.containsKey("Sertanejo")) {
                addScore("Românticas", 0.62f, "Andamento lento (${bpm} BPM)")
            } else if (bpm in 128..145 && scores.containsKey("Forró")) {
                addScore("Piseiro", 0.62f, "Andamento característico (${bpm} BPM)")
            }
        }

        // 7. International language heuristic (only when 2+ strong English words exist in title)
        if (isLikelyInternational(normTitle, normArtist) && scores.none { it.key == "Internacionais" }) {
            val engMatches = countEnglishWordHits(normTitle)
            if (engMatches >= 3) {
                addScore("Internacionais", 0.66f, "Idioma inglês identificado no título")
            }
        }

        val accepted = scores.entries
            .filter { it.value >= CONFIDENCE_THRESHOLD }
            .sortedByDescending { it.value }
            .take(3)
            .map { (cat, score) ->
                ClassificationMatch(
                    categoryName = cat,
                    confidence = score,
                    reason = reasons[cat].orEmpty()
                )
            }

        return if (accepted.isEmpty()) {
            ClassificationResult(
                matches = listOf(
                    ClassificationMatch(
                        categoryName = CategoryEntity.UNIDENTIFIED_NAME,
                        confidence = 0f,
                        reason = "Informações insuficientes para classificar com segurança"
                    )
                ),
                isIdentified = false
            )
        } else {
            ClassificationResult(
                matches = accepted,
                isIdentified = true
            )
        }
    }

    private fun matchesTokenOrPhrase(haystack: String, needle: String): Boolean {
        if (haystack.isBlank() || needle.isBlank()) return false
        if (haystack == needle) return true
        val paddedHaystack = " $haystack "
        val paddedNeedle = " $needle "
        return paddedHaystack.contains(paddedNeedle)
    }

    private fun countEnglishWordHits(normTitle: String): Int {
        if (normTitle.isBlank()) return 0
        val tokens = normTitle.split(" ").filter { it.length >= 3 }
        return tokens.count { it in internationalEnglishStopwords }
    }

    private fun isLikelyInternational(normTitle: String, normArtist: String): Boolean {
        return countEnglishWordHits("$normTitle $normArtist") >= 2
    }
}
