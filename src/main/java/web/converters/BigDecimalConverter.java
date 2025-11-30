package web.converters;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;
import java.math.BigDecimal;

@FacesConverter("bigDecimal")
public class BigDecimalConverter implements Converter<BigDecimal> {

    @Override
    public BigDecimal getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.trim().isEmpty()) return null;
        String norm = value.replace(",", ".");

        try {
            return new BigDecimal(norm);
        } catch (NumberFormatException e) {
            throw new javax.faces.convert.ConverterException(
                    new javax.faces.application.FacesMessage(
                            javax.faces.application.FacesMessage.SEVERITY_ERROR,
                            "Некорректное число",
                            "Введите число с точкой или запятой"
                    )
            );
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, BigDecimal value) {
        if (value == null) return "";
        return value.stripTrailingZeros().toPlainString();
    }
}
