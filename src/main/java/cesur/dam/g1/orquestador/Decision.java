package cesur.dam.g1.orquestador;

import java.util.Map;

/**
 * Decisión del orquestador sobre qué herramienta ejecutar y con qué parámetros.
 *
 * @param tool nombre de la herramienta seleccionada por el modelo
 * @param parametros parámetros necesarios para ejecutar la herramienta
 */
public record Decision(String tool, Map<String, String> parametros) {
}
