package demo_authorization.authorization.Service;

import demo_authorization.authorization.Dto.LoginRequestDto;
import demo_authorization.authorization.Dto.RegisterRequestDto;
import demo_authorization.authorization.Dto.RegisterResponseDto;
import demo_authorization.authorization.Repository.AuthRepository;
import demo_authorization.authorization.model.Auth;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private AuthRepository authRepository;

    @Autowired
    private PasswordEncoder passwordEncoder ;

    // for new User Registration
    public ResponseEntity<RegisterResponseDto> register(RegisterRequestDto registerRequestDto) {
        Optional<Auth> ExistingUser = authRepository.findByMobileNo(registerRequestDto.getMobileNo());
        if (ExistingUser.isPresent()) {
            Auth auth = ExistingUser.get();
            return new ResponseEntity<>(new RegisterResponseDto(auth.getUsername(), auth.getMobileNo(), auth.getPassword(), auth.getRole(), "User Is Already Present With This Mobile Number") , HttpStatus.CONFLICT);
        }
        Auth auth = new Auth();
        auth.setMobileNo(registerRequestDto.getMobileNo());
//        auth.setPassword(registerRequestDto.getPassword());
        auth.setPassword(passwordEncoder.encode(registerRequestDto.getPassword()));
        auth.setRole(registerRequestDto.getRole());
        auth.setUsername(registerRequestDto.getUsername());
        authRepository.save(auth);

        return new ResponseEntity<>(new RegisterResponseDto(registerRequestDto.getUsername() , registerRequestDto.getMobileNo() , registerRequestDto.getPassword(), auth.getRole(), "SuccessFully Register") , HttpStatus.OK);
    }

    //  for login
    public ResponseEntity<RegisterResponseDto> login(LoginRequestDto loginRequestDto) {
        try{

            // first check user mobile Number is present or not
            Optional<Auth> ExistingUser = authRepository.findByMobileNo(loginRequestDto.getMobileNo());
            if(ExistingUser.isEmpty()){
                return new ResponseEntity<>(new RegisterResponseDto(null, null,null,null,"User Is Not Present With This Mobile Number") , HttpStatus.CONFLICT);
            }
            Auth auth = ExistingUser.get();
            if(!passwordEncoder.matches(loginRequestDto.getPassword(), auth.getPassword())){
                return new ResponseEntity<>(new RegisterResponseDto(null, null, null, null ,"Invalid Password") , HttpStatus.OK);
            }
            return new ResponseEntity<>(new RegisterResponseDto(auth.getUsername(), auth.getMobileNo() , auth.getPassword(), auth.getRole(), "Successfully Login") , HttpStatus.OK);

        }catch (Exception e) {
            return new ResponseEntity<>(new RegisterResponseDto(null, null,null,null,"Something went wrong" + e.getMessage()) , HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
