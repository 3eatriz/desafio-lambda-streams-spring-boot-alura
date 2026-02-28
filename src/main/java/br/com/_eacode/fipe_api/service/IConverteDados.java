package br.com._eacode.fipe_api.service;

import java.util.List;

public interface IConverteDados {
    <T> T converterDados(String json, Class<T> classe);

    <T> List<T> obterLista(String json, Class<T> classe);
}
