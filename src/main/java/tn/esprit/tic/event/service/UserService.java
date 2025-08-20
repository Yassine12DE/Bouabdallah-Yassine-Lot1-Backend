package tn.esprit.tic.event.service;

import tn.esprit.tic.event.dao.entity.User;
import tn.esprit.tic.event.dao.entity.enums.Role;
import tn.esprit.tic.event.dao.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository UserRepository;

    private  @Autowired PasswordEncoder passwordEncoder;


    public List<User> getAllUsers() {
        return UserRepository.findAll();
    }


    public User getUserById(Integer id) throws Exception {
        Optional<User> UserOptional = UserRepository.findById(id);
        if (UserOptional.isPresent()) {
            return UserOptional.get();
        } else {
            throw new Exception("User with ID " + id + " not found");
        }
    }

    public User getUserByEmail(String email) throws Exception {
        Optional<User> UserOptional = UserRepository.findByEmail(email);
        if (UserOptional.isPresent()) {
            return UserOptional.get();
        } else {
            throw new Exception("User with email " + email + " not found");
        }
    }

    public List<User> getUsersByArchived(Boolean archived) {
        return UserRepository.findByArchived(archived);
    }

    public User updateUser(User user) throws Exception {
        User user1 =  getUserById(user.getId()); // Check if user exists before updating
        // Check if the password not empty and the encoded password not equals to the old one
        if(!user.getPassword().isEmpty()&&!user.getPassword().equals(user1.getPassword())){
            if(!user1.getPassword().equals(passwordEncoder.encode(user.getPassword()))){
                user.setPassword(passwordEncoder.encode(user.getPassword()));
            }
        }

        return UserRepository.save(user);
    }

    public void deleteUser(Integer id) throws Exception {
        getUserById(id); // Check if user exists before deleting
        UserRepository.deleteById(id);
    }


    public  User setArchive(Integer id,Boolean archived) throws Exception {
        User user = this.getUserById(id);
        user.setArchived(archived);
        return this.updateUser(user);
    }

    public List<User> getUsersByRole(Role role) {
        return UserRepository.findByRole(role);
    }

    public boolean existsByEmail(String email) {
        return UserRepository.existsByEmail(email);
    }
}