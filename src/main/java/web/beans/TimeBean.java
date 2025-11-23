package web.beans;



import javax.annotation.ManagedBean;
import javax.faces.bean.ApplicationScoped;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@ManagedBean("timeBean")
@ApplicationScoped
public class TimeBean implements Serializable {
    public String now(){
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
}
