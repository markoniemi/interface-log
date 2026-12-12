package org.example.log;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface InterfaceLog {
  String[] exclude() default "";

  /**
   * Attach the stack trace of an undeclared exception to the log line.
   *
   * <p>The value is ORed with the class-level annotation: a method can turn stack traces on
   * when its class has them off, but cannot turn them off when its class has them on.
   */
  boolean stackTrace() default false;

  String prefix() default "";
}
