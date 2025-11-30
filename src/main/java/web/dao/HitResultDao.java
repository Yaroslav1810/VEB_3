package web.dao;

import web.entity.HitResult;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class HitResultDao {

    @PersistenceContext(unitName = "lab3")
    private EntityManager em;

    public void save(HitResult result){
        em.persist(result);
    }

    public List<HitResult> getList(String session){
        return em.createQuery(
                "SELECT h FROM HitResult h WHERE h.sessionId = :sid ORDER BY h.id DESC",
                HitResult.class
        ).setParameter("sid", session).getResultList();
    }

    public void clear(String session){
        em.createQuery("DELETE FROM HitResult h WHERE h.sessionId = :sid")
                .setParameter("sid", session)
                .executeUpdate();
    }
}
