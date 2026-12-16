package util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidacaoTest {

    @Test
    void cpfValidoAceitaCpfsValidosComESemMascara() {
        assertTrue(Validacao.cpfValido("529.982.247-25"));
        assertTrue(Validacao.cpfValido("52998224725"));
        assertTrue(Validacao.cpfValido("11144477735"));
        assertTrue(Validacao.cpfValido("123.456.789-09"));
    }

    @Test
    void cpfValidoRejeitaCpfsInvalidos() {
        assertFalse(Validacao.cpfValido("11111111111"));
        assertFalse(Validacao.cpfValido("12345678900"));
        assertFalse(Validacao.cpfValido("123"));
        assertFalse(Validacao.cpfValido(""));
        assertFalse(Validacao.cpfValido(null));
        assertFalse(Validacao.cpfValido("529a982247-25"));
    }

    @Test
    void somenteDigitosEFormatarCpf() {
        assertEquals("52998224725", Validacao.somenteDigitos("529.982.247-25"));
        assertEquals("", Validacao.somenteDigitos(null));
        assertEquals("529.982.247-25", Validacao.formatarCpf("52998224725"));
        assertEquals("123", Validacao.formatarCpf("123"));
    }

    @Test
    void numeroFuncionarioValidoAceitaSomenteInteirosPositivosSemZerosAEsquerda() {
        assertTrue(Validacao.numeroFuncionarioValido("1"));
        assertTrue(Validacao.numeroFuncionarioValido("123456789"));

        assertFalse(Validacao.numeroFuncionarioValido("0"));
        assertFalse(Validacao.numeroFuncionarioValido("-5"));
        assertFalse(Validacao.numeroFuncionarioValido("+7"));
        assertFalse(Validacao.numeroFuncionarioValido("007"));
        assertFalse(Validacao.numeroFuncionarioValido("1234567890"));
        assertFalse(Validacao.numeroFuncionarioValido("abc"));
        assertFalse(Validacao.numeroFuncionarioValido(""));
        assertFalse(Validacao.numeroFuncionarioValido(" 1"));
        assertFalse(Validacao.numeroFuncionarioValido(null));
    }

    @Test
    void excedeVerificaLimiteDeTamanho() {
        assertFalse(Validacao.excede(null, 5));
        assertFalse(Validacao.excede("12345", 5));
        assertTrue(Validacao.excede("123456", 5));
    }
}
