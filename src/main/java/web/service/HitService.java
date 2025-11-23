package web.service;

import web.dao.HitResultDao;
import web.entity.HitResult;

import javax.faces.bean.ApplicationScoped;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import java.io.Serializable;
import java.util.List;

@ManagedBean(name = "hitService")
@ApplicationScoped
public class HitService implements Serializable {

    @ManagedProperty(value = "#{hitResultDao}")
    private HitResultDao dao;

    public void setDao(HitResultDao dao) {
        this.dao = dao;
    }

    public HitResult addHit(double x, double y, double r, boolean hit, String session) {
        HitResult result = new HitResult(x, y, r, hit, session);
        dao.save(result);
        return result;
    }

    public List<HitResult> getHits(String session) {
        return dao.getList(session);
    }

    public void clear(String session) {
        dao.clear(session);
    }
}
