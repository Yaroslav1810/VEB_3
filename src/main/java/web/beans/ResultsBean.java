package web.beans;

import javax.annotation.PostConstruct;
import javax.faces.context.FacesContext;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;
import javax.faces.bean.ManagedProperty;
import web.entity.HitResult;
import web.service.HitService;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@ManagedBean(name = "resultsBean")
@SessionScoped
public class ResultsBean implements Serializable {

    private List<HitResult> results = new ArrayList<>();
    private String sessionId;

    @ManagedProperty(value = "#{hitService}")
    private HitService hitService;

    public void setHitService(HitService hitService) {
        this.hitService = hitService;
    }

    @PostConstruct
    public void init() {
        sessionId = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getSessionId(false);

        results = new ArrayList<>(hitService.getHits(sessionId));
    }

    public List<HitResult> getResults() {
        return results;
    }

    public void addResult(HitResult result) {
        results.add(0, result);
    }

    public String getSessionId() {
        return sessionId;
    }

    public void clear() {
        hitService.clear(sessionId);
        results.clear();
    }
}
