package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.AfterThrowing;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class ExceptionHandlingAspect {

    @AfterThrowing(
        pointcut = "execution(* tn.esprit.autoloc.service..*(..))",
        throwing = "exception"
    )
    public void gererException(JoinPoint joinPoint, Throwable exception) {
        log.error("Exception dans la méthode {} : {}",
                joinPoint.getSignature().getName(),
                exception.getMessage(), exception);
    }
}
