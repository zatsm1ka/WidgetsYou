package com.zatsm1ka.widgetsyou;

/** The colors of one look. All widgets take their colors from here only. */
final class Pal {
    boolean dark;
    int card, card2, primary, onPrimary, primaryC, onPrimaryC, second, onSecond, third, onThird, text, text2;

    /**
     * @param accent main color; its hue also tints the cards
     * @param cards  color of the cards, 0 for automatic
     * @param extra  third color (dates, notes), 0 for automatic
     */
    static Pal of(int accent, int cards, int extra, boolean dark) {
        Pal p = new Pal();
        p.dark = dark;
        double[] a = Tone.lch(accent);
        boolean grey = a[1] < 6;
        double h = a[2], c = grey ? a[1] : Math.max(a[1], 32);
        double[] e = extra != 0 ? Tone.lch(extra) : new double[]{0, grey ? 4 : 34, h + Math.PI / 3};
        double tint = grey ? a[1] : 9;

        p.primary = Tone.of(dark ? 80 : 40, dark ? Math.min(c, 52) : c, h);
        p.onPrimary = Tone.of(dark ? 20 : 100, c, h);
        p.primaryC = Tone.of(dark ? 32 : 88, Math.min(c, 44), h);
        p.onPrimaryC = Tone.of(dark ? 91 : 12, c, h);
        p.second = Tone.of(dark ? 36 : 89, grey ? tint : 14, h);
        p.onSecond = Tone.of(dark ? 91 : 14, grey ? tint : 14, h);
        p.third = Tone.of(dark ? 32 : 89, Math.min(e[1], 40), e[2]);
        p.onThird = Tone.of(dark ? 91 : 16, e[1], e[2]);
        p.card = Tone.of(dark ? 21 : 98.5, dark ? tint : tint / 2, h);
        p.card2 = Tone.of(dark ? 29 : 93, tint, h);
        p.text = Tone.of(dark ? 92 : 10, tint / 2, h);
        p.text2 = Tone.of(dark ? 74 : 42, tint, h);
        if (cards != 0) p.cards(cards);
        return p;
    }

    /**
     * For a widget without its card: white text over any wallpaper (a shadow under it keeps it readable),
     * glassy white chips, a light main color with dark text on it.
     */
    Pal bare() {
        Pal b = new Pal();
        double[] a = Tone.lch(primary);
        b.dark = true;
        b.card = 0;
        b.card2 = 0x38FFFFFF;
        b.second = 0x38FFFFFF;
        b.onSecond = 0xFFFFFFFF;
        b.text = 0xFFFFFFFF;
        b.text2 = 0xE6FFFFFF;
        b.primary = Tone.of(Math.max(a[0], 84), Math.min(a[1], 46), a[2]);
        b.onPrimary = Tone.of(16, Math.min(a[1], 40), a[2]);
        b.primaryC = primaryC;
        b.onPrimaryC = onPrimaryC;
        b.third = third;
        b.onThird = onThird;
        return b;
    }

    /** A card color picked by hand is used as it is; everything lying on it moves to a readable step. */
    void cards(int color) {
        double[] l = Tone.lch(color);
        boolean darkCard = l[0] < 50;
        card = color | 0xFF000000;
        // On a middle tone the steps go away from the text, otherwise it would melt into them.
        int up = darkCard ? (l[0] > 26 ? -1 : 1) : l[0] < 78 ? 1 : -1;
        card2 = Tone.of(l[0] + up * (darkCard ? 13 : 8), l[1], l[2]);
        second = Tone.of(l[0] + up * (darkCard ? 20 : 13), l[1], l[2]);
        text = darkCard ? Tone.of(l[0] > 30 ? 100 : 95, 4, l[2]) : Tone.of(l[0] < 65 ? 2 : 10, 4, l[2]);
        text2 = Tone.of(darkCard ? Math.max(78, Math.min(96, l[0] + 52)) : Math.max(6, Math.min(38, l[0] - 50)), 8, l[2]);
        onSecond = text;
        double[] a = Tone.lch(primary);
        if (Math.abs(a[0] - l[0]) < 38) {
            primary = Tone.of(darkCard ? Math.min(92, l[0] + 45) : Math.max(15, l[0] - 45), a[1], a[2]);
            onPrimary = Tone.lch(primary)[0] > 50 ? Tone.of(6, a[1], a[2]) : 0xFFFFFFFF;
        }
    }
}
