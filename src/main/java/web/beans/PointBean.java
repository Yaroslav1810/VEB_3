package web.beans;

import org.primefaces.PrimeFaces;
import web.entity.HitResult;
import web.service.HitService;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonDeserializer;

@ManagedBean(name = "pointBean")
@ViewScoped
public class PointBean implements Serializable {

    private Double x;
    private BigDecimal y;
    private BigDecimal r;

    private static final int SCALE = 20;

    @ManagedProperty("#{resultsBean}")
    private ResultsBean resultsBean;

    @ManagedProperty("#{hitService}")
    private HitService hitService;

    public void setResultsBean(ResultsBean resultsBean) {
        this.resultsBean = resultsBean;
    }

    public void setHitService(HitService hitService) {
        this.hitService = hitService;
    }

    public Double getX() {
        return x;
    }

    public BigDecimal getY() { return y; }
    public BigDecimal getR() { return r; }
    public ResultsBean getResultsBean() { return resultsBean; }

    public void setX(Double x) { this.x = x; }
    public void setY(BigDecimal y) { this.y = y; }
    public void setR(BigDecimal r) { this.r = r; }

    public void setXAction(double x) {
        this.x = x;
    }

    public void setXAction() {
    }

    public void submit() {
        if (x == null || y == null || r == null) return;

        boolean hit = checkHit(x, y, r);

        HitResult result = hitService.addHit(
                x, y, r, hit, resultsBean.getSessionId()
        );

        resultsBean.addResult(result);
    }

    public void clickSubmit() {
        submit();
        PrimeFaces.current().executeScript("refreshPlot();");
    }

    public boolean checkHit(Double x, BigDecimal y, BigDecimal r) {
        if (x == null || y == null || r == null) return false;
        if (r.compareTo(BigDecimal.ZERO) <= 0) return false;

        BigDecimal xn = BigDecimal.valueOf(x).divide(r, SCALE, RoundingMode.HALF_UP);
        BigDecimal yn = y.divide(r, SCALE, RoundingMode.HALF_UP);

        if (xn.compareTo(new BigDecimal("-0.5")) < 0) return false;
        if (xn.compareTo(BigDecimal.ONE) > 0) return false;
        if (yn.compareTo(new BigDecimal("-1")) < 0) return false;
        if (yn.compareTo(BigDecimal.ONE) > 0) return false;

        BigDecimal top = topNormBD(xn);
        BigDecimal bottom = bottomNormBD(xn);

        return yn.compareTo(bottom) >= 0 && yn.compareTo(top) <= 0;
    }

    private BigDecimal topNormBD(BigDecimal xn) {
        if (xn.compareTo(new BigDecimal("-0.5")) >= 0 &&
                xn.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ONE;
        }

        if (xn.compareTo(BigDecimal.ZERO) >= 0 &&
                xn.compareTo(BigDecimal.ONE) <= 0) {
            return BigDecimal.ONE.subtract(xn);
        }

        return new BigDecimal("-1E100");
    }

    private BigDecimal bottomNormBD(BigDecimal xn) {
        if (xn.compareTo(new BigDecimal("-0.5")) >= 0 &&
                xn.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        if (xn.compareTo(new BigDecimal("0.5")) >= 0 &&
                xn.compareTo(BigDecimal.ONE) <= 0) {
            return BigDecimal.ZERO;
        }

        if (xn.compareTo(BigDecimal.ZERO) >= 0 &&
                xn.compareTo(new BigDecimal("0.5")) <= 0) {

            BigDecimal radicand =
                    new BigDecimal("0.25").subtract(xn.multiply(xn));

            return sqrtBD(radicand, SCALE).negate();
        }

        return new BigDecimal("1E100");
    }

    private BigDecimal sqrtBD(BigDecimal v, int scale) {
        if (v.signum() < 0) throw new ArithmeticException("sqrt from negative");
        if (v.signum() == 0) return BigDecimal.ZERO;

        BigDecimal x = new BigDecimal(Math.sqrt(v.doubleValue()));
        BigDecimal half = BigDecimal.valueOf(0.5);

        for (int i = 0; i < 30; i++) {
            x = half.multiply(x.add(v.divide(x, scale, RoundingMode.HALF_UP)));
        }
        return x;
    }

    public void sendHistory() {

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class,
                        (JsonSerializer<LocalDateTime>) (src, typeOfSrc, context) ->
                                new JsonPrimitive(src.toString()))
                .registerTypeAdapter(LocalDateTime.class,
                        (JsonDeserializer<LocalDateTime>) (json, typeOfT, context) ->
                                LocalDateTime.parse(json.getAsString()))
                .serializeNulls()
                .setPrettyPrinting()
                .create();

        String json = gson.toJson(resultsBean.getResults());
        PrimeFaces.current().ajax().addCallbackParam("historyJson", json);
    }
}
