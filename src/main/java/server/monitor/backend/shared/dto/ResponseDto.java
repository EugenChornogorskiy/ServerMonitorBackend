package server.monitor.backend.shared.dto;

import server.monitor.backend.shared.enums.SuccessCode;

import java.time.LocalDateTime;

public record ResponseDto<T>(SuccessCode successCode, String message, LocalDateTime timestamp, T data) {
    public ResponseDto(SuccessCode successCode, String message,T data){
        this(successCode,message,LocalDateTime.now(),data);
    }
}
