package org.example.log;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;

class ParameterNamesTest {
  @Test
  void jdkMethodHasNoParameterNames() throws NoSuchMethodException {
    Method parseInt = Integer.class.getMethod("parseInt", String.class);
    assertThat(InterfaceLogAspect.hasParameterNames(parseInt)).isFalse();
  }

  @Test
  void compiledWithParametersHasNames() throws NoSuchMethodException {
    Method local = ParameterNamesTest.class.getDeclaredMethod("sample", String.class);
    assertThat(InterfaceLogAspect.hasParameterNames(local)).isTrue();
  }

  @Test
  void blankDefaultExcludeIsNoExclude() throws NoSuchMethodException {
    InterfaceLog plain = ParameterNamesTest.class.getDeclaredMethod("plain")
        .getAnnotation(InterfaceLog.class);
    assertThat(InterfaceLogAspect.hasExclude(plain)).isFalse();
  }

  @Test
  void namedExcludeIsExclude() throws NoSuchMethodException {
    InterfaceLog named = ParameterNamesTest.class.getDeclaredMethod("named")
        .getAnnotation(InterfaceLog.class);
    assertThat(InterfaceLogAspect.hasExclude(named)).isTrue();
  }

  @SuppressWarnings("unused")
  private void sample(String password) {}

  @InterfaceLog
  @SuppressWarnings("unused")
  private void plain() {}

  @InterfaceLog(exclude = "password")
  @SuppressWarnings("unused")
  private void named() {}
}
