package demo_authorization.authorization.Dto;

import demo_authorization.authorization.Enum.Roles;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequestDto {
    private String username;
    private String mobileNo;
    private String password;
    private Roles role;
}
