
package com.example.preciosluz;

import java.util.List;

public class PrecioLuzResponse {

    private Indicator indicator;

    public Indicator getIndicator() {
        return indicator;
    }

    public static class Indicator {
        private List<Valor> values;

        public List<Valor> getValues() {
            return values;
        }
    }

    public static class Valor {
        private String datetime;
        private double value;
        private int geo_id;

        public String getDatetime() {
            return datetime;
        }

        public double getValue() {
            return value;
        }

        public int getGeo_id() {
            return geo_id;
        }
    }
}
