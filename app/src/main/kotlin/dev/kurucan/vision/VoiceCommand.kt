package dev.kurucan.vision

import java.text.Normalizer
import java.util.Locale

data class VoiceCommand(val kind: Kind, val argument: String = "") {
    enum class Kind { OPEN, HOME, SETTINGS, ENVIRONMENTS, GATHER, RECENTER, BACK, CINEMA, VOLUME_UP, VOLUME_DOWN, NEXT, PREVIOUS, HELP, UNKNOWN }
    companion object {
        fun normalize(value: String): String =
            Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
                .replace(Regex("\\p{M}+"), "")
                .replace(Regex("[^\\p{L}\\p{N} ]"), " ")
                .replace(Regex("\\s+"), " ").trim()
        fun parse(value: String): VoiceCommand {
            val text = normalize(value).removePrefix("cosmodex ").trim()
            val kind = when (text) {
                "inicio", "menu", "aplicativos", "abrir menu" -> Kind.HOME
                "ajustes", "configuracoes", "abrir configuracoes" -> Kind.SETTINGS
                "ambientes", "abrir ambientes" -> Kind.ENVIRONMENTS
                "reunir", "reunir janelas", "organizar janelas" -> Kind.GATHER
                "centralizar", "recentralizar" -> Kind.RECENTER
                "voltar" -> Kind.BACK
                "modo cinema", "cinema" -> Kind.CINEMA
                "aumentar volume", "volume mais" -> Kind.VOLUME_UP
                "diminuir volume", "volume menos" -> Kind.VOLUME_DOWN
                "proxima pagina", "avancar pagina" -> Kind.NEXT
                "pagina anterior", "voltar pagina" -> Kind.PREVIOUS
                "ajuda", "comandos" -> Kind.HELP
                else -> Kind.UNKNOWN
            }
            if (kind != Kind.UNKNOWN) return VoiceCommand(kind)
            val prefix = listOf("abrir ", "abra ").firstOrNull { text.startsWith(it) }
            if (prefix != null) {
                val arg = text.removePrefix(prefix).trim()
                if (arg.isNotBlank()) return VoiceCommand(Kind.OPEN, arg)
            }
            return VoiceCommand(Kind.UNKNOWN)
        }
    }
}
