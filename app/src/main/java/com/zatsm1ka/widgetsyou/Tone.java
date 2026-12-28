package com.zatsm1ka.widgetsyou;

/** Tonal steps of a color: the hue stays, the lightness is exact (CIE L*), so contrast between steps is known. */
final class Tone {
    private Tone() {}

    /** @return {L*, chroma, hue in radians} */
    static double[] lch(int rgb) {
        double r = lin((rgb >> 16) & 255), g = lin((rgb >> 8) & 255), b = lin(rgb & 255);
        double x = f((.4124 * r + .3576 * g + .1805 * b) / .95047);
        double y = f(.2126 * r + .7152 * g + .0722 * b);
        double z = f((.0193 * r + .1192 * g + .9505 * b) / 1.08883);
        double a = 500 * (x - y), bb = 200 * (y - z);
        return new double[]{116 * y - 16, Math.hypot(a, bb), Math.atan2(bb, a)};
    }

    /** The color with this lightness and hue and at most this chroma: the chroma goes down until it fits sRGB. */
    static int of(double light, double chroma, double hue) {
        if (light <= 0) return 0xFF000000;
        if (light >= 100) return 0xFFFFFFFF;
        double lo = 0, hi = chroma;
        int best = rgb(light, 0, hue);
        for (int i = 0; i < 12; i++) {
            double c = i == 0 ? chroma : (lo + hi) / 2;
            int v = rgb(light, c, hue);
            if (v != 0) {
                best = v;
                if (i == 0) break;
                lo = c;
            } else {
                hi = c;
            }
        }
        return best;
    }

    private static int rgb(double light, double c, double hue) {
        double y = (light + 16) / 116, x = y + c * Math.cos(hue) / 500, z = y - c * Math.sin(hue) / 200;
        double X = inv(x) * .95047, Y = inv(y), Z = inv(z) * 1.08883;
        double r = 3.2406 * X - 1.5372 * Y - .4986 * Z, g = -.9689 * X + 1.8758 * Y + .0415 * Z, b = .0557 * X - .2040 * Y + 1.0570 * Z;
        double e = .003;
        if (r < -e || g < -e || b < -e || r > 1 + e || g > 1 + e || b > 1 + e) return 0;
        return 0xFF000000 | gam(r) << 16 | gam(g) << 8 | gam(b);
    }

    private static double lin(int v) {
        double s = v / 255.0;
        return s <= .04045 ? s / 12.92 : Math.pow((s + .055) / 1.055, 2.4);
    }

    private static int gam(double v) {
        v = Math.max(0, Math.min(1, v));
        return (int) Math.round(255 * (v <= .0031308 ? 12.92 * v : 1.055 * Math.pow(v, 1 / 2.4) - .055));
    }

    private static double f(double t) { return t > .008856 ? Math.cbrt(t) : 7.787 * t + 16 / 116.0; }

    private static double inv(double t) { return t > .206893 ? t * t * t : (t - 16 / 116.0) / 7.787; }
}
