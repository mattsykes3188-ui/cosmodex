package dev.kurucan.vision

import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceCommandTest {
    @Test fun parsesPortugueseAccents() {
        assertEquals(VoiceCommand.Kind.NEXT, VoiceCommand.parse("Cosmodex, próxima página!").kind)
        assertEquals(VoiceCommand.Kind.SETTINGS, VoiceCommand.parse("Configurações").kind)
    }
    @Test fun openAppUsesExplicitPrefix() {
        assertEquals(VoiceCommand(VoiceCommand.Kind.OPEN, "chat gpt"), VoiceCommand.parse("Abra Chat GPT"))
        assertEquals(VoiceCommand.Kind.UNKNOWN, VoiceCommand.parse("Chrome").kind)
    }
    @Test fun rejectsUnrecognizedCommands() {
        assertEquals(VoiceCommand.Kind.UNKNOWN, VoiceCommand.parse("fechar tudo").kind)
        assertEquals(VoiceCommand.Kind.UNKNOWN, VoiceCommand.parse("abrir").kind)
    }
}
