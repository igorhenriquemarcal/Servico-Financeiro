package br.com.igor.servicofinanceiro.modelo;

import java.time.YearMonth;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

// O banco não tem um tipo "mês". Este conversor ensina o JPA a guardar YearMonth como texto:
// Java YearMonth.of(2026, 12)  <->  coluna "2026-12"
// Esse formato ainda ordena certo como texto ("2026-01" < "2026-12" < "2027-01").
@Converter
public class ConversorMes implements AttributeConverter<YearMonth, String> {

    @Override
    public String convertToDatabaseColumn(YearMonth mes) {
        return (mes == null) ? null : mes.toString();
    }

    @Override
    public YearMonth convertToEntityAttribute(String coluna) {
        return (coluna == null) ? null : YearMonth.parse(coluna);
    }
}
