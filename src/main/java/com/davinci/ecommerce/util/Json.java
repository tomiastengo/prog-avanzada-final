package com.davinci.ecommerce.util;

import java.lang.reflect.*;
import java.util.*;

/**
 * Serializador/deserializador JSON minimalista, sin dependencias externas.
 * Usa reflexión y el campo metadata {@code @class} para conservar el tipo
 * concreto de las jerarquías (Usuario, Producto, ProcesadorPago, etc.).
 * Omite campos {@code transient} y {@code static} para evitar ciclos.
 */
public final class Json {
    private static final String CLASE = "@class";

    private Json() {}

    public static String toJson(Object valor) {
        StringBuilder sb = new StringBuilder();
        escribir(valor, Object.class, sb);
        return sb.toString();
    }

    public static Object fromJson(String json) {
        return new Lector(json).leerValor();
    }

    public static <T> T fromJson(String json, Class<T> tipo) {
        return tipo.cast(convertir(fromJson(json), tipo));
    }

    public static <T> List<T> fromJsonLista(String json, Class<T> tipo) {
        Object parseado = fromJson(json);
        if (parseado == null) return new ArrayList<>();
        if (!(parseado instanceof List<?> lista)) {
            throw new IllegalArgumentException("Se esperaba un arreglo JSON");
        }
        List<T> resultado = new ArrayList<>();
        for (Object item : lista) resultado.add(tipo.cast(convertir(item, tipo)));
        return resultado;
    }

    // ---------------------- ESCRITURA ----------------------

    private static void escribir(Object valor, Type declarado, StringBuilder sb) {
        if (valor == null) { sb.append("null"); return; }
        if (valor instanceof String s) { cadena(s, sb); return; }
        if (valor instanceof Enum<?> e) { cadena(e.name(), sb); return; }
        if (valor instanceof Character c) { cadena(c.toString(), sb); return; }
        if (valor instanceof Number || valor instanceof Boolean) { sb.append(valor); return; }

        if (valor instanceof Collection<?> coleccion) {
            Type elemento = argumento(declarado, 0);
            sb.append('[');
            boolean primero = true;
            for (Object item : coleccion) {
                if (!primero) sb.append(',');
                primero = false;
                escribir(item, elemento == null ? Object.class : elemento, sb);
            }
            sb.append(']');
            return;
        }

        if (valor instanceof Map<?, ?> mapa) {
            Type tipoValor = argumento(declarado, 1);
            sb.append('{');
            boolean primero = true;
            for (Map.Entry<?, ?> entrada : mapa.entrySet()) {
                if (!primero) sb.append(',');
                primero = false;
                cadena(String.valueOf(entrada.getKey()), sb);
                sb.append(':');
                escribir(entrada.getValue(), tipoValor == null ? Object.class : tipoValor, sb);
            }
            sb.append('}');
            return;
        }

        Class<?> clase = valor.getClass();
        Class<?> raw = rawClass(declarado);
        sb.append('{');
        boolean primero = true;
        if (raw == null || raw != clase) {
            sb.append('"').append(CLASE).append("\":");
            cadena(clase.getName(), sb);
            primero = false;
        }
        for (Class<?> actual = clase; actual != null && actual != Object.class; actual = actual.getSuperclass()) {
            for (Field campo : actual.getDeclaredFields()) {
                if (campo.isSynthetic() || Modifier.isStatic(campo.getModifiers())
                        || Modifier.isTransient(campo.getModifiers())) continue;
                if (!primero) sb.append(',');
                primero = false;
                cadena(campo.getName(), sb);
                sb.append(':');
                try {
                    campo.setAccessible(true);
                    escribir(campo.get(valor), campo.getGenericType(), sb);
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException("No se pudo serializar " + campo.getName(), e);
                }
            }
        }
        sb.append('}');
    }

    private static void cadena(String texto, StringBuilder sb) {
        sb.append('"');
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        sb.append('"');
    }

    // ---------------------- LECTURA ----------------------

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object convertir(Object valor, Type tipo) {
        if (valor == null) return null;
        Class<?> destino = rawClass(tipo);
        if (destino == null) destino = Object.class;

        if (destino.isEnum() && valor instanceof String s) {
            return Enum.valueOf((Class<? extends Enum>) destino, s);
        }
        if (valor instanceof String s) {
            if (destino == Character.class || destino == char.class) return s.charAt(0);
            return s;
        }
        if (valor instanceof Number n) {
            if (destino == int.class || destino == Integer.class) return n.intValue();
            if (destino == long.class || destino == Long.class) return n.longValue();
            if (destino == double.class || destino == Double.class) return n.doubleValue();
            if (destino == float.class || destino == Float.class) return n.floatValue();
            if (destino == short.class || destino == Short.class) return n.shortValue();
            if (destino == byte.class || destino == Byte.class) return n.byteValue();
            return n;
        }
        if (valor instanceof Boolean b && (destino == boolean.class || destino == Boolean.class)) return b;
        if (valor instanceof Character c && (destino == char.class || destino == Character.class)) return c;

        if (valor instanceof List<?> lista) {
            Type elemento = argumento(tipo, 0);
            Collection<Object> coleccion;
            if (destino == Set.class || destino == HashSet.class || destino == LinkedHashSet.class
                    || destino == SortedSet.class || destino == TreeSet.class) {
                coleccion = destino == SortedSet.class || destino == TreeSet.class
                        ? new TreeSet<>() : new LinkedHashSet<>();
            } else {
                coleccion = new ArrayList<>();
            }
            for (Object item : lista) {
                coleccion.add(convertir(item, elemento == null ? Object.class : elemento));
            }
            return coleccion;
        }

        if (valor instanceof Map<?, ?> mapa) {
            if (destino == Object.class || Map.class.isAssignableFrom(destino)) {
                Type clave = argumento(tipo, 0);
                Type tipoValor = argumento(tipo, 1);
                Map<Object, Object> resultado = new LinkedHashMap<>();
                for (Map.Entry<?, ?> entrada : mapa.entrySet()) {
                    resultado.put(
                        convertir(entrada.getKey(), clave == null ? Object.class : clave),
                        convertir(entrada.getValue(), tipoValor == null ? Object.class : tipoValor));
                }
                resultado.remove(CLASE);
                return resultado;
            }
            return materializar(mapa, destino);
        }

        if (destino.isInstance(valor)) return valor;
        return valor;
    }

    private static Object materializar(Map<?, ?> mapa, Class<?> clase) {
        Object nombre = mapa.get(CLASE);
        if (nombre instanceof String nombreClase) {
            try {
                clase = Class.forName(nombreClase);
            } catch (ClassNotFoundException e) {
                throw new IllegalStateException("Clase persistida desconocida: " + nombreClase, e);
            }
        }
        if (clase.isInterface() || Modifier.isAbstract(clase.getModifiers())) {
            throw new IllegalStateException("No se puede instanciar " + clase.getName()
                    + "; falta el campo @class");
        }
        try {
            Constructor<?> constructor = clase.getDeclaredConstructor();
            constructor.setAccessible(true);
            Object objeto = constructor.newInstance();
            for (Class<?> actual = clase; actual != null && actual != Object.class; actual = actual.getSuperclass()) {
                for (Field campo : actual.getDeclaredFields()) {
                    if (campo.isSynthetic() || Modifier.isStatic(campo.getModifiers())
                            || Modifier.isTransient(campo.getModifiers())) continue;
                    if (!mapa.containsKey(campo.getName())) continue;
                    campo.setAccessible(true);
                    campo.set(objeto, convertir(mapa.get(campo.getName()), campo.getGenericType()));
                }
            }
            return objeto;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("No se pudo reconstruir " + clase.getName(), e);
        }
    }

    // ---------------------- AUXILIARES DE TIPO ----------------------

    private static Type argumento(Type tipo, int indice) {
        if (tipo instanceof ParameterizedType parametrizado) {
            Type[] args = parametrizado.getActualTypeArguments();
            return indice < args.length ? args[indice] : null;
        }
        return null;
    }

    private static Class<?> rawClass(Type tipo) {
        if (tipo instanceof Class<?> c) return c;
        if (tipo instanceof ParameterizedType p) return rawClass(p.getRawType());
        if (tipo instanceof WildcardType w) {
            Type[] limites = w.getUpperBounds();
            return limites.length == 0 ? Object.class : rawClass(limites[0]);
        }
        if (tipo instanceof TypeVariable<?> v) {
            Type[] limites = v.getBounds();
            return limites.length == 0 ? Object.class : rawClass(limites[0]);
        }
        if (tipo instanceof GenericArrayType) return Object[].class;
        return Object.class;
    }

    // ---------------------- PARSER ----------------------

    private static final class Lector {
        private final String texto;
        private int pos;

        Lector(String texto) { this.texto = texto; }

        Object leerValor() {
            saltarEspacios();
            if (pos >= texto.length()) return null;
            char c = texto.charAt(pos);
            return switch (c) {
                case '{' -> leerObjeto();
                case '[' -> leerArreglo();
                case '"' -> leerCadena();
                case 't' -> { avanzar("true"); yield Boolean.TRUE; }
                case 'f' -> { avanzar("false"); yield Boolean.FALSE; }
                case 'n' -> { avanzar("null"); yield null; }
                default -> leerNumero();
            };
        }

        private Map<String, Object> leerObjeto() {
            pos++;
            Map<String, Object> mapa = new LinkedHashMap<>();
            saltarEspacios();
            if (pos < texto.length() && texto.charAt(pos) == '}') { pos++; return mapa; }
            while (pos < texto.length()) {
                saltarEspacios();
                String clave = leerCadena();
                saltarEspacios();
                esperar(':');
                Object valor = leerValor();
                mapa.put(clave, valor);
                saltarEspacios();
                if (pos < texto.length() && texto.charAt(pos) == ',') { pos++; continue; }
                esperar('}');
                return mapa;
            }
            throw error("Objeto JSON sin cerrar");
        }

        private List<Object> leerArreglo() {
            pos++;
            List<Object> lista = new ArrayList<>();
            saltarEspacios();
            if (pos < texto.length() && texto.charAt(pos) == ']') { pos++; return lista; }
            while (pos < texto.length()) {
                lista.add(leerValor());
                saltarEspacios();
                if (pos < texto.length() && texto.charAt(pos) == ',') { pos++; continue; }
                esperar(']');
                return lista;
            }
            throw error("Arreglo JSON sin cerrar");
        }

        private String leerCadena() {
            esperar('"');
            StringBuilder sb = new StringBuilder();
            while (pos < texto.length()) {
                char c = texto.charAt(pos++);
                if (c == '"') return sb.toString();
                if (c != '\\') { sb.append(c); continue; }
                if (pos >= texto.length()) throw error("Escape incompleto");
                char escape = texto.charAt(pos++);
                switch (escape) {
                    case '"', '\\', '/' -> sb.append(escape);
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'u' -> {
                        if (pos + 4 > texto.length()) throw error("Unicode incompleto");
                        sb.append((char) Integer.parseInt(texto.substring(pos, pos + 4), 16));
                        pos += 4;
                    }
                    default -> throw error("Escape inválido: " + escape);
                }
            }
            throw error("Cadena JSON sin cerrar");
        }

        private Object leerNumero() {
            int inicio = pos;
            while (pos < texto.length()) {
                char c = texto.charAt(pos);
                if (Character.isDigit(c) || c == '-' || c == '+' || c == '.' || c == 'e' || c == 'E') pos++;
                else break;
            }
            if (inicio == pos) throw error("Valor JSON inválido");
            String numero = texto.substring(inicio, pos);
            try {
                if (numero.contains(".") || numero.contains("e") || numero.contains("E")) {
                    return Double.valueOf(numero);
                }
                long valor = Long.parseLong(numero);
                if (valor >= Integer.MIN_VALUE && valor <= Integer.MAX_VALUE) return (int) valor;
                return valor;
            } catch (NumberFormatException e) {
                throw error("Número inválido: " + numero);
            }
        }

        private void avanzar(String literal) {
            if (!texto.startsWith(literal, pos)) throw error("Se esperaba " + literal);
            pos += literal.length();
        }

        private void esperar(char c) {
            saltarEspacios();
            if (pos >= texto.length() || texto.charAt(pos) != c) throw error("Se esperaba '" + c + "'");
            pos++;
        }

        private void saltarEspacios() {
            while (pos < texto.length() && Character.isWhitespace(texto.charAt(pos))) pos++;
        }

        private IllegalArgumentException error(String mensaje) {
            return new IllegalArgumentException(mensaje + " en la posición " + pos);
        }
    }
}
