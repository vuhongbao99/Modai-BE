package football.information.modai.aspect;

import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Date;


@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    @Around("execution(* football.information.modai.controller..*(..))")
    public Object logRequestDetails(ProceedingJoinPoint joinPoint) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        assert attributes != null;
        HttpServletRequest request = attributes.getRequest();

        // Log the current date
        logger.info("Requesting--------------------------------------------------------");
        logger.info("Request Date: {}", new Date());

        // Log the request URL
        logger.info("Requested URL: {}", request.getRequestURL().toString());

        // Log the request method (POST, GET, etc.)
        logger.info("HTTP Method: {}", request.getMethod());

        // Log the input parameters (if any)
        Object[] args = joinPoint.getArgs();
        if (args.length > 0) {
            logger.info("Input Parameters: {}", args);
        }

        Object result;

        try {
            // Proceed with the method execution
            result = joinPoint.proceed();
        } catch (Exception e) {
            logger.error("Exception in method: {}", e.getMessage());
            throw e;
        }

        // Optionally log the returned result
        logger.info("Method result: {}", result);
        logger.info("Requested--------------------------------------------------------");
        return result;
    }
}
