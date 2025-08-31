package tn.esprit.tic.event.auth;

import tn.esprit.tic.event.dao.entity.User;
import tn.esprit.tic.event.service.EmailService;
import tn.esprit.tic.event.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("event/")
@RequiredArgsConstructor
public class AuthenticationController {
    @Autowired
    private  AuthenticationService service;
    @Autowired
    private UserService userService;
    @Autowired
    private EmailService emailService;

    @PostMapping("register")
    public ResponseEntity<AuthenticationResponse> register(
            @RequestBody RegisterRequest request
    ) {
        try{
            return ResponseEntity.ok(service.register(request));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }

    }
    @PostMapping("authenticate")
    public ResponseEntity<AuthenticationResponse> authenticate(
            @RequestBody AuthenticationRequest request
    ) {
        return ResponseEntity.ok(service.authenticate(request));
    }

    @PostMapping("refresh-token")
    public void refreshToken(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {
        service.refreshToken(request, response);
    }

    @GetMapping("verifyMail/{email}")
    public ResponseEntity<Boolean> verifyemail(@PathVariable("email")String email){
        try {
            userService.getUserByEmail(email);
            return new ResponseEntity<>(true,HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(false, HttpStatus.OK);
        }
    }

    @GetMapping("sendResetMail/{email}")
    public ResponseEntity<?> sendResetMail(@PathVariable("email") String email) {
        try {
            User user = userService.getUserByEmail(email);
            String subject = "Password Recovery - Web App";
            String htmlContent = generatePasswordRecoveryEmailContent(user.getEmail(), user.getPassword());

            emailService.sendHtmlMessage(user.getEmail(), subject, htmlContent);

            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    private String generatePasswordRecoveryEmailContent(String email, String password) {
        return """
        <html>
        <head>
            <style>
                body {
                    font-family: Arial, sans-serif;
                    background-color: #f4f4f4;
                    margin: 0;
                    padding: 0;
                }
                .email-container {
                    max-width: 600px;
                    margin: 20px auto;
                    background-color: #ffffff;
                    padding: 20px;
                    border-radius: 8px;
                    box-shadow: 0 0 20px rgba(0, 0, 0, 0.1);
                }
                h2 {
                    color: #4CAF50;
                }
                p {
                    color: #555555;
                }
                .password-box {
                    background-color: #f8f9fa;
                    padding: 10px;
                    font-size: 18px;
                    font-weight: bold;
                    text-align: center;
                    border: 1px dashed #ddd;
                    margin: 15px 0;
                    border-radius: 5px;
                }
                .footer {
                    margin-top: 20px;
                    font-size: 12px;
                    text-align: center;
                    color: #777;
                }
            </style>
        </head>
        <body>
            <div class="email-container">
                <h2>Password Recovery - Web App</h2>
                <p>Hello,</p>
                <p>You have requested to recover your password for your account associated with <b>%s</b>.</p>
                <p>Your current password is:</p>
                <div class="password-box">%s</div>
                <p>If you did not request this email, please ignore it or contact support immediately.</p>
                <div class="footer">
                    <p>&copy; 2025 Web App. All rights reserved.</p>
                </div>
            </div>
        </body>
        </html>
        """.formatted(email, password);
    }


}
