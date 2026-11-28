package br.uern.megafilmes.negocio;

/** Violacao de uma regra de negocio (resulta em HTTP 400). */
public class RegraNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
