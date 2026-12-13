package com.ecom.AiMicroservice.exception;

import com.ecom.AiMicroservice.dao.ChatResponseDAO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ChatResponseDAO> handleValidationException(
            MethodArgumentNotValidException ex) {

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("Invalid request");

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ChatResponseDAO(message));
    }

//    @ExceptionHandler(Exception.class)
//    public ResponseEntity<ChatResponseDAO> handleGenericException(
//            Exception ex) {
//
//        return ResponseEntity
//                .status(HttpStatus.INTERNAL_SERVER_ERROR)
//                .body(
//                        new ChatResponseDAO(
//                                "Unable to process AI request"
//                        )
//                );
//    }
@ExceptionHandler(Exception.class)
public ResponseEntity<ChatResponseDAO> handleGenericException(
        Exception ex) {

    ex.printStackTrace();

    return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(
                    new ChatResponseDAO(
                            ex.getMessage()
                    )
            );
}
}