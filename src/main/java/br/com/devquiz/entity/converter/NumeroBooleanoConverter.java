package br.com.devquiz.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Converte Boolean (Java) para NUMBER(1) (Oracle), conforme as colunas FL_* do DDL.
 * Aplicado automaticamente a todos os atributos Boolean das entidades.
 */
@Converter(autoApply = true)
public class NumeroBooleanoConverter implements AttributeConverter<Boolean, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Boolean atributo) {
        if (atributo == null) {
            return null;
        }
        return atributo ? 1 : 0;
    }

    @Override
    public Boolean convertToEntityAttribute(Integer coluna) {
        if (coluna == null) {
            return null;
        }
        return coluna != 0;
    }
}
