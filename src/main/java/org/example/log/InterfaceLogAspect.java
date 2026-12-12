package org.example.log;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class InterfaceLogAspect {
  private static final Logger LOG = LoggerFactory.getLogger(InterfaceLogAspect.class);
  private final Set<Method> warnedMethods = ConcurrentHashMap.newKeySet();

  @Around("@annotation(org.example.log.InterfaceLog) || @within(org.example.log.InterfaceLog)")
  public Object adviceAround(ProceedingJoinPoint joinPoint) throws Throwable {
    long startTime = System.currentTimeMillis();
    Object returnValue;
    try {
      returnValue = joinPoint.proceed(joinPoint.getArgs());
    } catch (Throwable e) {
      logSafely(joinPoint, startTime, e);
      throw e;
    }
    logSafely(joinPoint, startTime, null);
    return returnValue;
  }

  // Deliberate exception to the rule against swallowing exceptions: the caller must get the
  // business result or the business exception, never a logging error. A failure here is
  // reported at WARN and not rethrown.
  private void logSafely(JoinPoint joinPoint, long startTime, Throwable e) {
    try {
      logExecution(joinPoint, startTime, e);
    } catch (Exception loggingFailure) {
      LOG.warn("Could not log {}", joinPoint.getSignature(), loggingFailure);
    }
  }

  private void logExecution(JoinPoint joinPoint, long startTime, Throwable e)
      throws ReflectiveOperationException {
    InterfaceLog interfaceLog = mergeAnnotations(joinPoint);
    log(joinPoint.getTarget().getClass().getCanonicalName(), getLevel(joinPoint, e),
        getException(interfaceLog, joinPoint, e), "{}{} | {} | {}ms | {} | {}",
        interfaceLog.prefix(), joinPoint.getSignature().getName(), e == null,
        System.currentTimeMillis() - startTime, printParameters(joinPoint, interfaceLog),
        printException(interfaceLog, joinPoint, e));
  }

  private String printException(InterfaceLog interfaceLog, JoinPoint joinPoint, Throwable e) {
    return e != null ? String.format("%s(%s)", e.getClass().getCanonicalName(), e.getMessage())
        : "";
  }

  private void log(String className, Level level, Throwable cause, String template, String prefix,
      String method, boolean success, Long time, String parameters, String exception) {
    String result = success ? "OK" : "FAIL";
    LoggerFactory.getLogger(className).atLevel(level).setCause(cause).log(template, prefix, method,
        result, time, parameters, exception);
  }

  private Level getLevel(JoinPoint joinPoint, Throwable e) {
    return e != null && !isExpectedException(joinPoint, e) ? Level.WARN : Level.INFO;
  }

  private boolean isExpectedException(JoinPoint joinPoint, Throwable e) {
    Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
    for (Class<?> exception : method.getExceptionTypes()) {
      if (exception.isAssignableFrom(e.getClass())) {
        return true;
      }
    }
    return false;
  }

  private Throwable getException(InterfaceLog interfaceLog, JoinPoint joinPoint, Throwable e) {
    return e != null && interfaceLog.stackTrace() && !isExpectedException(joinPoint, e) ? e : null;
  }

  private String printParameters(JoinPoint joinPoint, InterfaceLog interfaceLog)
      throws ReflectiveOperationException {
    Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
    if (hasExclude(interfaceLog) && !hasParameterNames(method)) {
      // Without names, exclude cannot match, so no parameter value is printed for this method.
      if (warnedMethods.add(method)) {
        LOG.warn("{} has no parameter names, so exclude cannot apply; parameters are not logged."
            + " Compile with -parameters.", method);
      }
      return "[names not available]";
    }
    String[] parameterNames = getParameterNames((MethodSignature) joinPoint.getSignature());
    Object[] parameters = joinPoint.getArgs();
    StringBuilder parameterString = new StringBuilder("[");
    for (int i = 0; i < parameters.length; i++) {
      if (!ArrayUtils.contains(interfaceLog.exclude(), parameterNames[i])) {
        parameterString.append(String.format("%s: %s, ", parameterNames[i], parameters[i]));
      }
    }
    return parameterString.append("]").toString();
  }

  // The default exclude is the blank entry {""}, so a blank entry means "no exclude".
  static boolean hasExclude(InterfaceLog interfaceLog) {
    return Arrays.stream(interfaceLog.exclude()).anyMatch(StringUtils::isNotBlank);
  }

  static boolean hasParameterNames(Method method) {
    for (Parameter parameter : method.getParameters()) {
      if (!parameter.isNamePresent()) {
        return false;
      }
    }
    return true;
  }

  private String[] getParameterNames(MethodSignature signature) {
    // signature.getParameterNames does not work on proxies
    // https://stackoverflow.com/questions/25226441/java-aop-joinpoint-does-not-get-parameter-names
    // return signature.getParameterNames();
    List<String> parameterNames = new ArrayList<>();
    for (Parameter parameter : signature.getMethod().getParameters()) {
      parameterNames.add(parameter.getName());
    }
    return parameterNames.toArray(new String[0]);
  }

  private InterfaceLog mergeAnnotations(JoinPoint joinPoint) {
    // the pointcut matches a method annotation, a class annotation or both
    InterfaceLog methodAnnotation = AnnotationUtils.findAnnotation(
        ((MethodSignature) joinPoint.getSignature()).getMethod(), InterfaceLog.class);
    InterfaceLog classAnnotation =
        AnnotationUtils.findAnnotation(joinPoint.getTarget().getClass(), InterfaceLog.class);
    if (methodAnnotation == null) {
      return classAnnotation;
    }
    if (classAnnotation == null) {
      return methodAnnotation;
    }
    return new InterfaceLogMapper(classAnnotation, methodAnnotation);
  }
}
