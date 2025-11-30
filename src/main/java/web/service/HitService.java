package web.service;

import web.dao.HitResultDao;
import web.entity.HitResult;

import javax.ejb.EJB;


import javax.faces.bean.ApplicationScoped;
import javax.faces.bean.ManagedBean;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@ManagedBean(name = "hitService")
@ApplicationScoped
public class HitService implements Serializable {

    @EJB
    private HitResultDao dao;

    public HitResult addHit(BigDecimal x, BigDecimal y, BigDecimal r, boolean hit, String session) {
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
