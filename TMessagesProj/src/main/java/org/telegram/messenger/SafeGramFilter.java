package org.telegram.messenger;

import android.text.TextUtils;
import java.text.Normalizer;
import java.util.Locale;

/** On-device strict text filter used by SafeGram. It never uploads message text. */
public final class SafeGramFilter {
    private SafeGramFilter() {}

    // Deliberately conservative root matching catches inflections and many obfuscations.
    private static final String[] BLOCKED_ROOTS = {
        "хуй", "хуе", "хуя", "хуи", "пизд", "еба", "ебл", "ебу", "ёб", "бля", "бляд",
        "сука", "суч", "мудак", "мудил", "гандон", "залуп", "манда", "шлюх", "пидор",
        "педик", "нахуй", "похуй", "дохуя", "заеб", "уеб", "выеб", "наеб", "долбоеб",
        "f u c k", "fuck", "shit", "bitch", "cunt", "motherfucker", "asshole"
    };

    public static boolean shouldHide(CharSequence value) {
        if (TextUtils.isEmpty(value)) return false;
        String s = Normalizer.normalize(value.toString().toLowerCase(Locale.ROOT), Normalizer.Form.NFKD);
        s = s.replaceAll("[\\p{M}]", "");
        s = s.replace('ё', 'е').replace('0', 'о').replace('3', 'з').replace('4', 'ч')
             .replace('@', 'а').replace('$', 'с').replace('1', 'и').replace('!', 'и');
        // Remove punctuation/spacing to catch forms such as х.у.й and п и з д а.
        StringBuilder compact = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isLetterOrDigit(c)) compact.append(c);
        }
        String normalized = compact.toString();
        for (String root : BLOCKED_ROOTS) {
            String r = root.replace(" ", "");
            if (normalized.contains(r)) return true;
        }
        return false;
    }

    public static boolean shouldHide(MessageObject message) {
        return message != null && shouldHide(message.messageText);
    }
}
