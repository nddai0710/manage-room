package daijava.controller.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.io.Serializable;

@Getter @Setter @Builder
public class ApiResponse implements Serializable {
    private int status;
    private String message;
    private transient Object data;  // transient = không serialize field này khi ghi vào file/stream
}
