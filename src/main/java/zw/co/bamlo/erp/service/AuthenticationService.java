package zw.co.bamlo.erp.service;


import zw.co.bamlo.erp.entities.User;
import zw.co.bamlo.erp.payload.request.AuthenticationRequest;
import zw.co.bamlo.erp.payload.request.RegisterRequest;
import zw.co.bamlo.erp.payload.request.UserUpdateRequest;
import zw.co.bamlo.erp.payload.response.AuthenticationResponse;

public interface AuthenticationService {

    public AuthenticationResponse register(RegisterRequest request, String jwtToken);
    AuthenticationResponse authenticate(AuthenticationRequest request);

    public User getUserById(Long id);


    public User updateUser(Long userId, UserUpdateRequest userUpdateRequest);

    public void changePassword(String email, String currentPassword, String newPassword);

    public String generateOtp();

}
