package br.com.igor.servicofinanceiro.excecao;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import tools.jackson.databind.exc.InvalidFormatException;

import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

// trata os erros de TODOS os controllers num lugar só, sempre no formato { "erro": "...", "campos": {...} }
@RestControllerAdvice
public class TratadorDeErros {

    // JSON quebrado (vírgula faltando, texto onde era número, tipo que não existe...)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> tratarJsonInvalido(HttpMessageNotReadableException ex) {
        // caso especial: valor que não existe num enum (ex.: "tipo": "CHEQUE").
        // O Jackson conta qual campo errou e para qual tipo; aí listamos os valores aceitos.
        if (ex.getCause() instanceof InvalidFormatException erro && !erro.getPath().isEmpty()) {
            String campo = erro.getPath().getLast().getPropertyName();
            if (erro.getTargetType().isEnum()) {
                return ResponseEntity.badRequest().body(Map.of("erro",
                        valorInvalido(campo, erro.getTargetType())));   // 400
            }
            // data no formato errado (ex.: "31/12/2026"): o JSON usa o padrão internacional ano-mês-dia
            if (erro.getTargetType() == LocalDate.class) {
                return ResponseEntity.badRequest().body(Map.of("erro",
                        "Data inválida em \"" + campo + "\": use o formato AAAA-MM-DD (ex.: 2026-12-31)."));   // 400
            }
            if (erro.getTargetType() == YearMonth.class) {
                return ResponseEntity.badRequest().body(Map.of("erro",
                        "Mês inválido em \"" + campo + "\": use o formato AAAA-MM (ex.: 2026-12)."));   // 400
            }
        }
        return ResponseEntity.badRequest().body(Map.of("erro", "Corpo da requisição inválido: confira o JSON."));   // 400
    }

    // valor errado na URL: id que não é número (GET /contas/abc) ou ?tipo=XYZ
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> tratarParametroInvalido(MethodArgumentTypeMismatchException ex) {
        Class<?> tipo = ex.getRequiredType();
        String mensagem;
        if (tipo != null && tipo.isEnum()) {
            mensagem = valorInvalido(ex.getName(), tipo);
        } else if (tipo == YearMonth.class) {
            mensagem = "Mês inválido em \"" + ex.getName() + "\": use o formato AAAA-MM (ex.: 2026-12).";
        } else {
            mensagem = "Valor inválido para \"" + ex.getName() + "\".";
        }
        return ResponseEntity.badRequest().body(Map.of("erro", mensagem));   // 400
    }

    // "Valor inválido para "tipo". Aceitos: DESPESA, RECEITA."
    private String valorInvalido(String campo, Class<?> tipoEnum) {
        String aceitos = Arrays.stream(tipoEnum.getEnumConstants())
                .map(Object::toString)
                .collect(Collectors.joining(", "));
        return "Valor inválido para \"" + campo + "\". Aceitos: " + aceitos + ".";
    }

    // dados que quebraram alguma regra do @Valid (@NotBlank, @Email, @Size...)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> tratarCamposInvalidos(MethodArgumentNotValidException ex) {
        Map<String, String> campos = new LinkedHashMap<>();
        for (FieldError erro : ex.getBindingResult().getFieldErrors()) {
            campos.putIfAbsent(erro.getField(), mensagemDoCampo(erro));
        }

        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("erro", "Dados inválidos.");
        corpo.put("campos", campos);
        return ResponseEntity.badRequest().body(corpo);   // 400
    }

    // Filtros da URL (?mes=abc, ?tipo=XYZ) que não deu para converter: a mensagem padrão do Spring vem
    // em inglês e cheia de detalhes técnicos ("Failed to convert property value..."), então trocamos.
    private String mensagemDoCampo(FieldError erro) {
        if (!erro.isBindingFailure()) {
            return erro.getDefaultMessage();   // mensagens nossas, do @NotBlank, @Size...
        }
        Class<?> tipo = erro.contains(TypeMismatchException.class)
                ? erro.unwrap(TypeMismatchException.class).getRequiredType()
                : null;
        if (tipo != null && tipo.isEnum()) {
            return valorInvalido(erro.getField(), tipo);
        }
        if (tipo == YearMonth.class) {
            return "Mês inválido: use o formato AAAA-MM (ex.: 2026-12).";
        }
        return "Valor inválido.";
    }

    // e-mail ou senha errados no login
    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<Map<String, Object>> tratarLoginInvalido(CredenciaisInvalidasException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("erro", ex.getMessage()));   // 401
    }

    // "não achei" (pega também as filhas, como UsuarioNaoEncontradoException)
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> tratarNaoEncontrado(RecursoNaoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", ex.getMessage()));   // 404
    }

    // "já existe" (pega também as filhas, como EmailJaCadastradoException)
    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<Map<String, Object>> tratarConflito(ConflitoException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("erro", ex.getMessage()));   // 409
    }

    // senha certa, mas e-mail ainda não confirmado. O "codigo" deixa o site mostrar o botão "reenviar".
    @ExceptionHandler(EmailNaoConfirmadoException.class)
    public ResponseEntity<Map<String, Object>> tratarEmailNaoConfirmado(EmailNaoConfirmadoException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("erro", ex.getMessage(), "codigo", EmailNaoConfirmadoException.CODIGO));   // 403
    }

    // link de e-mail que não vale mais (usado, vencido ou inventado)
    @ExceptionHandler(LinkInvalidoException.class)
    public ResponseEntity<Map<String, Object>> tratarLinkInvalido(LinkInvalidoException ex) {
        return ResponseEntity.badRequest().body(Map.of("erro", ex.getMessage()));   // 400
    }

    // parâmetro da URL fora do permitido (ex.: ?meses=50)
    @ExceptionHandler(ParametroInvalidoException.class)
    public ResponseEntity<Map<String, Object>> tratarParametroForaDoPermitido(ParametroInvalidoException ex) {
        return ResponseEntity.badRequest().body(Map.of("erro", ex.getMessage()));   // 400
    }
}
