package net.edigest.journalapp.controller;

import net.edigest.journalapp.entity.User;
import net.edigest.journalapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PublicController {

    @Autowired
    private UserService userService;

    @GetMapping("/healthcheck")
    public String healthcheck(){
        return "Bindiya";
    }

    @PostMapping
    public ResponseEntity<?> createEntry(@RequestBody User user){
        try{
            // use saveNewUser to ensure password is encoded and roles are set
            userService.saveEntry(user);
            return new ResponseEntity<>(user, HttpStatus.OK);
        }catch(Exception e){
            return new ResponseEntity<>(user,HttpStatus.BAD_REQUEST);
        }
    }
}
