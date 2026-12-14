package io.github.almeideca.notacerta.regras;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class DigitoVerificadorTest {

    @Test
    void calculaDigitoDaChaveDeAcesso() {
        assertThat(DigitoVerificador.chaveAcesso("3526121122233300018155001000001234112345678")).isEqualTo(4);
    }

    @ParameterizedTest
    @ValueSource(strings = {"11222333000181", "11444777000161"})
    void aceitaCnpjValido(String cnpj) {
        assertThat(DigitoVerificador.cnpjValido(cnpj)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"11222333000182", "00000000000000", "1122233300018", "abc"})
    void recusaCnpjInvalido(String cnpj) {
        assertThat(DigitoVerificador.cnpjValido(cnpj)).isFalse();
    }

    @Test
    void validaCpf() {
        assertThat(DigitoVerificador.cpfValido("52998224725")).isTrue();
        assertThat(DigitoVerificador.cpfValido("52998224724")).isFalse();
        assertThat(DigitoVerificador.cpfValido("11111111111")).isFalse();
    }
}
