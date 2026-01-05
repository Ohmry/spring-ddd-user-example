package io.github.ohmry.example.data;

public class ApiResponse {
    public String code;
    public String message;
    public Object data;
    
    public ApiResponse(String code, String message, Object data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }
    
    public static ApiResponse success(Object data) {
        return new ApiResponse("0000", "success", data);
    }
}
