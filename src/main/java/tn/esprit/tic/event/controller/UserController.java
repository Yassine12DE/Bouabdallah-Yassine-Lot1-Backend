package tn.esprit.tic.event.controller;

import tn.esprit.tic.event.auth.AuthenticationService;
import tn.esprit.tic.event.auth.RegisterRequest;
import tn.esprit.tic.event.dao.entity.User;
import tn.esprit.tic.event.service.EmailService;
import tn.esprit.tic.event.service.ImageStorageService;
import tn.esprit.tic.event.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/users/")
public class UserController {

    @Autowired
    private UserService service;
    @Autowired
    private AuthenticationService authenticationService;
    @Autowired
    private EmailService emailService;
    @Autowired
    private ImageStorageService imageStorageService;

    @GetMapping()
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = service.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("archived/{archived}")
    public ResponseEntity<List<User>> getAllUsersByArchived(@PathVariable("archived") Boolean archived) {
        List<User> users = service.getUsersByArchived(archived);
        return ResponseEntity.ok(users);
    }

    @PatchMapping("archive/{userId}/{archived}")
    public ResponseEntity<?> setArchive(@PathVariable("userId") Integer userId , @PathVariable("archived") Boolean archived) throws Exception {
        return ResponseEntity.ok(service.setArchive(userId,archived));
    }

    @PostMapping
    public ResponseEntity<?> addUser(@RequestBody RegisterRequest request) {
        try {
            authenticationService.register(request);
            return ResponseEntity.ok().build();

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    @PatchMapping
    public ResponseEntity<User> updateUser(@RequestBody User user) throws Exception {
        return ResponseEntity.ok(service.updateUser(user));
    }

    @GetMapping("{id}")
    public ResponseEntity<User> getUserById(@PathVariable Integer id) throws Exception, Exception {
        User user = service.getUserById(id);
        return ResponseEntity.ok(user);
    }

    // method to get a user by email
    @GetMapping("email/{email}")
    public ResponseEntity<User> getDemandeByemail(@PathVariable("email") String email) {
        try {
            return new ResponseEntity<>(service.getUserByEmail(email), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }


    @DeleteMapping("{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Integer id) {
        try {
            service.deleteUser(id);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }



    @GetMapping("checkPassRecText/{email}/{recText}")
    public ResponseEntity<?> checkRecText(@PathVariable("email") String email, @PathVariable("recText") String recText) {
        try {
            User user = service.getUserByEmail(email);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }


    }

    @PatchMapping("resetPass/{email}/{newPass}")
    public ResponseEntity<?>resetPass(@PathVariable("email") String email, @PathVariable("newPass")String newPass){
        try{
            User user = service.getUserByEmail(email);
            user.setPassword(newPass);
            service.updateUser(user);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }


    @PostMapping("/image/{idUser}")
    public ResponseEntity<String> uploadFile(@RequestParam("image") MultipartFile file,
                                             @PathVariable("idUser") Integer idUser) {
        try {
            // Store the image and get the file name
            String fileName = imageStorageService.storeImage(file);

            // Update the user's image attribute
            User user = this.service.getUserById(idUser);
            user.setImage(fileName);
            this.service.updateUser(user);

            return ResponseEntity.ok("Image uploaded successfully!");
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error copying file!");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }
    }
    @GetMapping("/images/{fileName}")
    public ResponseEntity<Resource> getImage(@PathVariable String fileName) {
        try {
            // Resolve the image path
            Path imagePath = imageStorageService.getUploadPath().resolve(fileName);


            // Create a UrlResource from the path
            Resource resource = new UrlResource(imagePath.toUri());

            // Check if the resource exists and is readable
            if (resource.exists() && resource.isReadable()) {
                // Determine the content type of the image
                String contentType = Files.probeContentType(imagePath);

                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_TYPE, contentType) // Set the correct content type
                        .body(resource);
            } else {
                System.err.println("File not found or not readable: " + imagePath);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }


}
