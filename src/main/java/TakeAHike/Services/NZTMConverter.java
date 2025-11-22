package TakeAHike.Services;

/**
 * This class converts the Latitude and Longitude into a usable format
 */
public class NZTMConverter {

    public static double[] nztm2000ToLatLon(double x, double y) {
        double a = 6378137.0;
        double f = 1 / 298.257222101;
        double k0 = 0.9996;
        double lon0 = Math.toRadians(173);
        double falseEasting = 1600000.0;
        double falseNorthing = 10000000.0;

        double e2 = 2*f - f*f;
        double ePrime2 = e2 / (1 - e2);

        x -= falseEasting;
        y -= falseNorthing;

        double m = y / k0;
        double mu = m / (a * (1 - e2/4 - 3*Math.pow(e2,2)/64 - 5*Math.pow(e2,3)/256));

        double e1 = (1 - Math.sqrt(1 - e2)) / (1 + Math.sqrt(1 - e2));
        double j1 = 3*e1/2 - 27*Math.pow(e1,3)/32;
        double j2 = 21*Math.pow(e1,2)/16 - 55*Math.pow(e1,4)/32;
        double j3 = 151*Math.pow(e1,3)/96;
        double j4 = 1097*Math.pow(e1,4)/512;

        double fp = mu + j1*Math.sin(2*mu) + j2*Math.sin(4*mu) + j3*Math.sin(6*mu) + j4*Math.sin(8*mu);

        double sinFp = Math.sin(fp);
        double cosFp = Math.cos(fp);
        double tanFp = Math.tan(fp);

        double c1 = ePrime2 * cosFp*cosFp;
        double t1 = tanFp*tanFp;
        double r1 = a * (1 - e2) / Math.pow(1 - e2*sinFp*sinFp, 1.5);
        double n1 = a / Math.sqrt(1 - e2*sinFp*sinFp);
        double d = x / (n1*k0);

        // Latitude
        double lat = fp - (n1*tanFp/r1) * (d*d/2 - (5 + 3*t1 + 10*c1 - 4*c1*c1 - 9*ePrime2)*Math.pow(d,4)/24
                + (61 + 90*t1 + 298*c1 + 45*Math.pow(t1,2) - 252*ePrime2 - 3*c1*c1)*Math.pow(d,6)/720);
        lat = Math.toDegrees(lat);

        // Longitude
        double lon = lon0 + (d - (1 + 2*t1 + c1)*Math.pow(d,3)/6
                + (5 - 2*c1 + 28*t1 - 3*c1*c1 + 8*ePrime2 + 24*Math.pow(t1,2))*Math.pow(d,5)/120) / cosFp;
        lon = Math.toDegrees(lon);

        return new double[]{lat, lon};
    }

}
