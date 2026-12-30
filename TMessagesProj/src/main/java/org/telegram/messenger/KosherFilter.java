package org.telegram.messenger;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * KosherGram content filter (added by the fork, not part of upstream Telegram).
 *
 * Blocks global-search queries that contain problematic words, using the same
 * word lists and normalization as Avi's "Masen" filter app (explicit words +
 * ambiguous/visual words; in Telegram search both are blocked, since search
 * results here are mostly channels/groups/media). Matching is whole-token
 * (phrases match consecutive tokens) to avoid false positives such as "sex"
 * inside "Sussex", with Hebrew prefix and English plural variants.
 */
public final class KosherFilter {

    private static final String[] BLOCKED_WORDS = {
        "פורנו",
        "פורנוגרפיה",
        "סקס",
        "סרטי סקס",
        "סרט סקס",
        "אתרי סקס",
        "יחסי מין",
        "זיון",
        "לזיין",
        "מזדיין",
        "מזדיינת",
        "זין",
        "בולבול",
        "ציצים",
        "עירום",
        "ערום",
        "ערומה",
        "חשפנית",
        "חשפן",
        "זונה",
        "זנות",
        "נערות ליווי",
        "נערת ליווי",
        "אוננות",
        "לאונן",
        "מציצה",
        "מין אוראלי",
        "אנאלי",
        "פטיש",
        "בדסמ",
        "אורגיה",
        "שלישייה מינית",
        "אירוטיקה",
        "אירוטי",
        "חזה חשוף",
        "תמונות עירום",
        "סרטי זימה",
        "זימה",
        "porn",
        "pornography",
        "porno",
        "xxx",
        "sex",
        "sex video",
        "sex videos",
        "nude",
        "nudes",
        "naked",
        "hentai",
        "milf",
        "blowjob",
        "handjob",
        "anal",
        "oral sex",
        "masturbation",
        "orgasm",
        "erotic",
        "erotica",
        "fetish",
        "bdsm",
        "escort girls",
        "prostitute",
        "hooker",
        "stripper",
        "camgirl",
        "onlyfans",
        "brazzers",
        "xvideos",
        "pornhub",
        "redtube",
        "xnxx",
        "rule34",
        "nsfw",
        "boobs",
        "tits",
        "pussy",
        "cock",
        "dick pic",
        "dick pics",
        "cum",
        "creampie",
        "threesome",
        "gangbang",
        "incest",
        "hardcore",
        "softcore",
        "playboy",
        "penthouse",
        "جنس",
        "سكس",
        "بورن",
        "إباحي",
        "اباحية",
        "أفلام جنسية",
        "مقاطع جنسية",
        "عاري",
        "عارية",
        "عري",
        "نيك",
        "شرموطة",
        "قحبة",
        "دعارة",
        "порно",
        "секс",
        "эротика",
        "голые",
        "голая",
        "обнажённая",
        "обнаженная",
        "проститутка",
        "минет",
        "мастурбация",
        "хентай",
        "pornographie",
        "sexe",
        "nue",
        "nu intégral",
        "érotique",
        "prostituée",
        "striptease",
        "pornografía",
        "sexo",
        "desnuda",
        "desnudo",
        "erótico",
        "prostituta",
        "masturbación",
        "tetas",
        "pornografie",
        "nackt",
        "nackte",
        "erotik",
        "prostituierte",
        "titten",
        "בגד ים",
        "בגדי ים",
        "ביקיני",
        "חוף",
        "מסאז",
        "עיסוי",
        "דוגמנית",
        "דוגמניות",
        "הלבשה תחתונה",
        "תחתונים",
        "חזייה",
        "חזיה",
        "שמלת מיני",
        "ריקוד בטן",
        "רקדנית בטן",
        "בגד גוף",
        "ליאוטרד",
        "גרביונים",
        "שיזוף",
        "מיטת שיזוף",
        "מעודדות",
        "צירלידר",
        "סקסי",
        "חשוף",
        "חשופה",
        "bikini",
        "beach",
        "swimsuit",
        "swimwear",
        "massage",
        "model",
        "models",
        "lingerie",
        "underwear",
        "bra",
        "panties",
        "miniskirt",
        "belly dance",
        "cheerleader",
        "leotard",
        "stockings",
        "nude art",
        "body paint",
        "yoga pants",
        "sexy",
        "cleavage",
        "thong",
        "topless",
        "hot girls",
        "بيكيني",
        "شاطئ",
        "مساج",
        "عارضة أزياء",
        "ملابس داخلية",
        "бикини",
        "пляж",
        "массаж",
        "модель",
        "нижнее бельё",
        "нижнее белье",
        "plage",
        "mannequin",
        "playa",
        "masaje",
        "modelo",
        "lencería",
        "strand",
        "unterwäsche"
    };

    private KosherFilter() {}

    public static boolean isBlockedQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return false;
        }
        List<String> queryTokens = tokens(normalize(query));
        if (queryTokens.isEmpty()) {
            return false;
        }
        List<Set<String>> variants = new ArrayList<>();
        for (String token : queryTokens) {
            variants.add(tokenVariants(token));
        }
        for (String word : BLOCKED_WORDS) {
            List<String> entryTokens = tokens(normalize(word));
            if (entryTokens.isEmpty() || entryTokens.size() > queryTokens.size()) {
                continue;
            }
            for (int start = 0; start + entryTokens.size() <= queryTokens.size(); start++) {
                boolean ok = true;
                for (int i = 0; i < entryTokens.size(); i++) {
                    String entry = entryTokens.get(i);
                    Set<String> candidates = variants.get(start + i);
                    if (!candidates.contains(entry)
                            && !candidates.contains(entry + "s")
                            && !candidates.contains(entry + "es")) {
                        ok = false;
                        break;
                    }
                }
                if (ok) {
                    return true;
                }
            }
        }
        return false;
    }

    private static List<String> tokens(String normalized) {
        List<String> result = new ArrayList<>();
        for (String t : normalized.split(" ")) {
            if (!t.isEmpty()) {
                result.add(t);
            }
        }
        return result;
    }

    private static Set<String> tokenVariants(String token) {
        Set<String> variants = new HashSet<>();
        variants.add(token);
        String[] prefixes = {"\u05d5\u05d4", "\u05d5\u05dc", "\u05de\u05d4", "\u05e9\u05d4",
                "\u05d4", "\u05d5", "\u05dc", "\u05d1", "\u05de", "\u05e9", "\u05db"};
        for (String p : prefixes) {
            if (token.length() > p.length() + 2 && token.startsWith(p)) {
                variants.add(token.substring(p.length()));
            }
        }
        if (token.endsWith("s") && token.length() > 3) {
            variants.add(token.substring(0, token.length() - 1));
        }
        return variants;
    }

    static String normalize(String input) {
        String s = input.toLowerCase();
        s = s.replaceAll("[\u0591-\u05C7\u064B-\u0652\u0640]", "");
        s = s.replace('\u0629', '\u0647').replace('\u0649', '\u064a')
                .replace('\u0625', '\u0627').replace('\u0623', '\u0627').replace('\u0622', '\u0627')
                .replace('\u0624', '\u0648').replace('\u0626', '\u064a');
        s = s.replace('\u05da', '\u05db').replace('\u05dd', '\u05de').replace('\u05df', '\u05e0')
                .replace('\u05e3', '\u05e4').replace('\u05e5', '\u05e6');
        s = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{Mn}+", "");
        s = s.replace('@', 'a').replace('$', 's');
        s = s.replaceAll("[^\\p{L}\\p{N}]+", " ").trim();
        s = s.replaceAll("\\s+", " ");
        StringBuilder out = new StringBuilder();
        for (String token : s.split(" ")) {
            if (out.length() > 0) {
                out.append(' ');
            }
            boolean hasLatin = false;
            for (int i = 0; i < token.length(); i++) {
                char c = token.charAt(i);
                if (c >= 'a' && c <= 'z') {
                    hasLatin = true;
                    break;
                }
            }
            if (hasLatin) {
                token = token.replace('0', 'o').replace('3', 'e').replace('4', 'a')
                        .replace('1', 'i').replace('5', 's').replace('7', 't');
            }
            out.append(token);
        }
        return out.toString();
    }
}
