package net.edigest.journalapp.controller;

import net.edigest.journalapp.entity.User;
import net.edigest.journalapp.repository.UserRepository;
import net.edigest.journalapp.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;

    //    @GetMapping
//    public ResponseEntity<?> getAll(){
//        List<User> list = userService.getAll();
//        if(!list.isEmpty()) {
//            return new ResponseEntity<>(list, HttpStatus.OK);
//        }
//        return new ResponseEntity<>(list,HttpStatus.NO_CONTENT);
//    }



//    @GetMapping("id/{myId}")
//    public ResponseEntity<?> getById(@PathVariable ObjectId myId){
//        Optional<User> obj = userService.findById(myId);
//        if(obj.isPresent()) {
//            return new ResponseEntity<>(obj,HttpStatus.OK);
//        }
//        return new ResponseEntity<>(obj,HttpStatus.NOT_FOUND);
//    }

    @DeleteMapping
    public ResponseEntity<?> deleteByUserName(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        userRepository.deleteByUserName(authentication.getName());
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/{userName}")
    public ResponseEntity<?> updateUser(@RequestBody User user){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        User old = userService.findByUserName(userName);
        old.setUserName(user.getUserName());
        userService.saveEntry(old);
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}
