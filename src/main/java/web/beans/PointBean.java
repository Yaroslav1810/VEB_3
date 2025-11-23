package web.beans;


import org.primefaces.PrimeFaces;
import web.entity.HitResult;
import web.service.HitService;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;


import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.json.bind.Jsonb;
import javax.json.bind.JsonbBuilder;


@ManagedBean(name = "pointBean")
@ViewScoped
public class PointBean implements Serializable {

    private Double x;
    private Double y;
    private Double r;

    @ManagedProperty(value = "#{resultsBean}")
    private ResultsBean resultsBean;

    @ManagedProperty(value = "#{hitService}")
    private HitService hitService;


    public void setResultsBean(ResultsBean resultsBean) {
        this.resultsBean = resultsBean;
    }

    public void setHitService(HitService hitService) {
        this.hitService = hitService;
    }


    public Double getX() { return x; }
    public Double getY() { return y; }
    public Double getR() { return r; }
    public ResultsBean getResultsBean() { return resultsBean; }


    public void setX(Double x) { this.x = x; }
    public void setY(Double y) { this.y = y; }
    public void setR(Double r) { this.r = r; }

    public void setXAction(double x) {
        this.x = x;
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


    public boolean checkHit(Double x, Double y, Double r) {
        if (x == null || y == null || r == null) return false;
        if (r <= 0) return false;

        double xn = x / r;
        double yn = y / r;

        if (xn < -0.5 || xn > 1.0) return false;
        if (yn < -1.0 || yn > 1.0) return false;

        double top = topNorm(xn);
        double bottom = bottomNorm(xn);

        return yn >= bottom && yn <= top;
    }

    private double topNorm(double xn) {
        if (xn >= -0.5 && xn <= 0.0) return 1.0;
        if (xn >= 0.0 && xn <= 1.0) return 1.0 - xn;
        return Double.NEGATIVE_INFINITY;
    }

    private double bottomNorm(double xn) {
        if (xn >= -0.5 && xn <= 0.0) return 0.0;
        if (xn >= 0.5 && xn <= 1.0) return 0.0;

        if (xn >= 0.0 && xn <= 0.5)
            return -Math.sqrt(0.25 - xn * xn);

        return Double.POSITIVE_INFINITY;
    }


    public void sendHistory() {
        Jsonb jsonb = JsonbBuilder.create();
        String json = jsonb.toJson(resultsBean.getResults());

        PrimeFaces.current().ajax().addCallbackParam("historyJson", json);
    }
}
