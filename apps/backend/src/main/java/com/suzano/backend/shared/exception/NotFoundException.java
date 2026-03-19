package com.suzano.backend.shared.exception;

/**
 * Excecao lancada quando um recurso nao e encontrado no banco de dados.
 * <p>
 * Tratada pelo GlobalExceptionHandler para retornar HTTP 404.
 */
public class NotFoundException extends RuntimeException {

    /**
     * Cria excecao com mensagem customizada.
     *
     * @param message mensagem descrevendo o recurso nao encontrado
     */
    public NotFoundException(String message) {
        super(message);
    }

    /**
     * Cria excecao para entidade com ID especifico.
     *
     * @param entityName nome da entidade (ex: "Incidente")
     * @param id         identificador do recurso
     * @return excecao com mensagem padronizada
     */
    public static NotFoundException forEntity(String entityName, Object id) {
        return new NotFoundException(entityName + " nao encontrado: " + id);
    }
}
